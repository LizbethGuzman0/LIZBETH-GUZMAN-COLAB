# Decisiones de diseño — Hestia

## Lenguaje

- **Nivel superior declarativo.** Solo hay declaraciones (`dispositivo`, `var`, `regla`, `modo`, `funcion`). Nada se ejecuta en el nivel superior: el comportamiento vive dentro de reglas, modos y funciones.
- **Dos estilos de bloque.** `regla`, `modo`, `funcion`, `mientras` y `para` usan llaves; el condicional usa `si … entonces … sino … fin`. Es la decisión que más errores de usuario puede causar, por eso tiene pruebas específicas.
- **Terminadores.** `var`, la asignación y `retornar` terminan con `;`. Las acciones de dispositivo usadas como sentencia no.
- **Sensores como palabras reservadas** (`hora`, `temperatura`, `estado`): el usuario no puede redefinirlos y cada uno tiene su propia alternativa en la gramática.

## Análisis léxico

- Las palabras reservadas se declaran antes que `IDENTIFIER`, los operadores de dos caracteres antes que los de uno y `FLOAT` antes que `INT` (ANTLR aplica longest match y, en empates, gana la regla declarada primero).
- `IDENT_INVALIDO` y `DESCONOCIDO` son tokens propios para reportar `123abc` o `$` como una unidad con línea y columna, sin que el lexer aborte.
- `TIME` valida el rango de la hora (`00:00`–`23:59`) directamente en la expresión regular.

## Análisis sintáctico

- Gramática de analizador separada del lexer (`tokenVocab`), con la precedencia de operadores definida por el **orden de las alternativas** de `expresion`.
- Cada alternativa de `expresion` está etiquetada (`# multDiv`, `# llamadaMetodo`…): ANTLR genera un método por etiqueta en el Visitor.
- El escucha de errores por defecto se reemplaza por uno propio para unificar el formato y acumular los errores.

## Análisis semántico

- **Visitor en lugar de acciones embebidas en la gramática.** Mantiene la gramática independiente del lenguaje de implementación, permite dos pasadas y reutiliza el árbol para generar código. Equivale a un esquema de traducción dirigida por la sintaxis (atributo sintetizado = valor de retorno, atributo heredado = contexto compartido).
- **Dos pasadas.** La primera registra dispositivos, funciones, reglas y modos; la segunda verifica en el orden del archivo. Así una función se puede usar antes de definirla.
- **Pila de ámbitos.** El nombre local oculta al externo; redeclarar en el mismo ámbito es error.
- **Tipos inferidos.** Las variables no declaran tipo. `DESCONOCIDO` (parámetros, retorno de llamadas) es compatible con todo y se comprueba en ejecución; `ERROR` evita errores en cascada.
- **Catálogo de dispositivos** con las acciones válidas por tipo.

## Generación de código

- **Traducción directa a Java**, sin código intermedio. El resultado es un único `.java` autocontenido (incluye la biblioteca de ejecución), que se corre con `java Archivo.java`.
- Operadores nativos cuando el tipo es conocido; ayudantes dinámicos (`Hestia.add`, `Hestia.cmp`…) cuando es `DESCONOCIDO`. Parámetros y retornos son `Object`.
- Variables locales renombradas de forma única y palabras reservadas de Java protegidas con `_`.
- Las sentencias posteriores a un `retornar` en el mismo bloque se omiten (Java las rechaza como código inalcanzable).
- El modo se elige con un argumento explícito, no con un menú interactivo, para que la ejecución sea reproducible y automatizable.

## Errores

- Todas las fases usan `ReporteErrores`: `[FASE] Línea X, Columna Y: mensaje`. Los errores se acumulan y se imprimen al final de la fase; si hay errores no se pasa a la siguiente fase ni se genera Java.

## Pruebas

- `tests/test_runner.sh` ejecuta todos los programas: los válidos se traducen, compilan con `-Xlint:all` sin advertencias y se ejecutan con cada modo; los inválidos deben reportar errores, no generar Java y, los semánticos, reportar exactamente la cantidad esperada.
