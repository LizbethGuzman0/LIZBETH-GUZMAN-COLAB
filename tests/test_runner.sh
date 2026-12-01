#!/usr/bin/env bash
# Ejecuta TODAS las pruebas de Hestia y dice cuáles pasan.
#
#   tests/valid/*.hestia    (y examples/*.hestia) deben: pasar léxico, sintáctico y semántico, traducirse a
#                           Java, compilar SIN advertencias y ejecutarse sin error
#                           (por defecto y con cada uno de sus modos).
#   tests/invalid/*.hestia  deben: reportar errores y NO generar código Java.
#                           Los error_semantico_* además deben reportar exactamente
#                           la cantidad de errores esperada (tabla en esperados()).
#
# Uso (desde cualquier carpeta):   ANTLR=/ruta/antlr-4.13.2-complete.jar tests/test_runner.sh
# Opcional: JAVAC="..." para cambiar el compilador (por defecto: javac).

set -u
RAIZ="$(cd "$(dirname "$0")/.." && pwd)"
: "${ANTLR:?Define la variable ANTLR con la ruta al jar de ANTLR}"
JAVAC="${JAVAC:-javac}"
TMP="$(mktemp -d)"
trap 'rm -rf "$TMP"' EXIT

PASAN=0
FALLAN=0

ok()   { PASAN=$((PASAN + 1)); echo "  PASA   $1"; }
fallo() { FALLAN=$((FALLAN + 1)); echo "  FALLA  $1  -> $2"; }

# Cantidad exacta de errores semánticos que debe reportar cada prueba inválida.
esperados() {
    case "$1" in
        error_semantico_accion_dispositivo) echo 3 ;;
        error_semantico_condiciones)        echo 3 ;;
        error_semantico_llamadas)           echo 4 ;;
        error_semantico_no_declarado)       echo 3 ;;
        error_semantico_para_retornar)      echo 2 ;;
        error_semantico_redeclaracion)      echo 4 ;;
        error_semantico_regla_duplicada)    echo 2 ;;
        error_semantico_tipos)              echo 7 ;;
        *) echo "" ;;
    esac
}

echo "Compilando el proyecto..."
mkdir -p "$TMP/cls"
if ! $JAVAC -cp "$ANTLR" -encoding UTF-8 -d "$TMP/cls" "$RAIZ"/src/*.java 2>&1 | grep -v "Picked up"; then :; fi
[ -f "$TMP/cls/Main.class" ] || { echo "No compiló el proyecto."; exit 1; }

CP="$TMP/cls:$ANTLR"
cd "$TMP" || exit 1   # Main escribe en ./generado: así no ensucia el proyecto

echo
echo "== Programas VÁLIDOS (traducir, compilar y ejecutar) =="
for f in "$RAIZ"/tests/valid/*.hestia "$RAIZ"/examples/*.hestia; do
    nombre="$(basename "$f" .hestia)"
    salida="$(java -cp "$CP" -Dfile.encoding=UTF-8 Main "$f" --java 2>&1 | grep -v "Picked up")"
    if echo "$salida" | grep -q "Lista de errores"; then fallo "$nombre" "reportó errores"; continue; fi
    if ! echo "$salida" | grep -q "Análisis semántico completado sin errores"; then fallo "$nombre" "no terminó el análisis semántico"; continue; fi
    java_gen="$(echo "$salida" | sed -n 's/^Traducción completada: //p')"
    [ -n "$java_gen" ] && [ -f "$java_gen" ] || { fallo "$nombre" "no generó el .java"; continue; }

    avisos="$($JAVAC -encoding UTF-8 -Xlint:all -d "$TMP/out_$nombre" "$java_gen" 2>&1 | grep -v "Picked up")"
    [ -z "$avisos" ] || { fallo "$nombre" "el Java generado no compila limpio: $(echo "$avisos" | head -1)"; continue; }

    java -Dfile.encoding=UTF-8 "$java_gen" > "$TMP/run.txt" 2>&1 || { fallo "$nombre" "falló al ejecutar"; continue; }
    modos="$(sed -n '/== Modos disponibles ==/{n;p;}' "$TMP/run.txt" | sed 's/^ *//')"
    malo=""
    if [ -n "$modos" ] && [ "$modos" != "(ninguno)" ]; then
        IFS=',' read -r -a lista <<< "$modos"
        for m in "${lista[@]}"; do
            m="$(echo "$m" | sed 's/^ *//;s/ *$//')"
            java -Dfile.encoding=UTF-8 "$java_gen" "$m" > /dev/null 2>&1 || malo="$m"
        done
    fi
    [ -z "$malo" ] && ok "$nombre" || fallo "$nombre" "el modo '$malo' falló al ejecutar"
done

echo
echo "== Programas INVÁLIDOS (deben reportar errores y no generar Java) =="
for f in "$RAIZ"/tests/invalid/*.hestia; do
    nombre="$(basename "$f" .hestia)"
    rm -rf "$TMP/generado"
    salida="$(java -cp "$CP" -Dfile.encoding=UTF-8 Main "$f" --java 2>&1 | grep -v "Picked up")"
    if ! echo "$salida" | grep -q "Lista de errores"; then fallo "$nombre" "no reportó ningún error"; continue; fi
    if [ -d "$TMP/generado" ] && ls "$TMP"/generado/*.java > /dev/null 2>&1; then fallo "$nombre" "generó Java a pesar de los errores"; continue; fi
    if echo "$salida" | grep -q "Exception"; then fallo "$nombre" "el compilador lanzó una excepción"; continue; fi
    esperado="$(esperados "$nombre")"
    if [ -n "$esperado" ]; then
        # Cuenta las líneas de error que siguen a "Lista de errores semánticos:"
        cantidad="$(echo "$salida" | sed -n '/Lista de errores semánticos:/,$p' | grep -c '^\[SEMANTIC\] Línea [0-9]*, Columna [0-9]*:')"
        [ "$cantidad" = "$esperado" ] && ok "$nombre ($cantidad errores)" || fallo "$nombre" "esperaba $esperado errores y reportó $cantidad"
    else
        ok "$nombre"
    fi
done

echo
echo "Resultado: $PASAN pasan, $FALLAN fallan."
[ "$FALLAN" -eq 0 ]
