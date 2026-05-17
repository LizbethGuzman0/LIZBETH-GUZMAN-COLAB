# Hestia — Analizador Léxico

Hestia es un lenguaje de dominio específico (DSL) orientado a la automatización del hogar inteligente. Este repositorio contiene el analizador léxico del lenguaje, implementado con **ANTLR 4** en Java.

---

## Información del Curso

- **Materia:** Programación de Sistemas de Base 1
- **Institución:** Universidad Autónoma de Tamaulipas — Facultad de Ingeniería Tampico
- **Semestre:** 2026-1
- **Grupo:** "K" (8.º semestre)
- **Profesor:** Muñoz Quintero Dante Adolfo

## Integrantes del Equipo

Equipo: **IntelliHouse**

| Nombre                        |
|-------------------------------|
| Guzmán García Lizbeth Neri    |
| Hernández Juárez José Ángel   |
| Vega González Victor Itiel    |
| Zamora Camacho Adal Mauricio  |

---

## Descripción del Lenguaje

Hestia (pronunciado "Jestia", como la diosa griega del hogar) está pensado para describir tres escenarios típicos de una casa inteligente:

1. **Declaración de dispositivos** físicos del hogar (luces, termostatos, sensores).
2. **Definición de reglas automáticas** que reaccionan al entorno (hora del día, temperatura, estado de sensores).
3. **Construcción de modos manuales** que el usuario activa explícitamente (modo cine, modo noche).

Los archivos fuente usan la extensión `.hestia`. La sintaxis está en español y combina la familiaridad de lenguajes tipo C/Kotlin con vocabulario del dominio del hogar (`dispositivo`, `regla`, `cuando`, `hora`, `temperatura`).

### Ejemplo mínimo

```hestia
dispositivo luz_sala tipo: luz ubicacion: "Sala"

regla modo_noche {
    cuando hora >= 22:00
    si temperatura > 20 entonces
        luz_sala.atenuar(20)
    fin
}
```

---

## Tokens Reconocidos

| Categoría | Ejemplos | Descripción |
|---|---|---|
| **KEYWORD** | `dispositivo`, `regla`, `modo`, `si`, `entonces`, `fin`, `cuando`, `var`, `hora`, `temperatura` | Palabras reservadas del lenguaje. |
| **IDENTIFIER** | `luz_sala`, `termostato`, `modo_noche`, `temperatura_máxima` | Nombres definidos por el usuario. Acepta tildes y ñ. |
| **NUMBER_INT** | `0`, `22`, `100` | Entero decimal sin parte fraccionaria. |
| **NUMBER_FLOAT** | `3.14`, `18.5`, `0.001` | Flotante con parte entera y fraccionaria obligatorias. |
| **TIME** | `07:00`, `22:30`, `23:59` | Literal de hora en formato HH:MM (rango 00:00 a 23:59). |
| **STRING** | `"Sala"`, `"Pasillo central"` | Cadena entre comillas dobles con soporte de escapes. |
| **OPERATOR** | `+ - * / % == != < > <= >= && \|\| ! =` | Aritméticos, relacionales, lógicos y asignación. |
| **DELIMITER** | `( ) { } [ ] , ; :` | Símbolos de agrupación y separación. |
| **DOT** | `.` | Acceso a la acción de un dispositivo: `luz.encender()`. |
| **COMMENT** | `// línea`, `/* bloque */` | Comentarios; descartados por el lexer. |

El lexer también detecta dos tipos de error:

- **Símbolo desconocido** (`$`, `#`, `@`, `?`) — reportado como `Unknown symbol 'x' detected`.
- **Identificador inválido** (`123abc`, `2doDispositivo`) — reportado como `Invalid identifier 'id'`.

---

## Estructura del Repositorio

```
analizador-lexico-hestia/
├── README.md
├── .gitignore
├── LICENSE
├── src/
│   ├── Main.java              ← lee archivo, ejecuta lexer, imprime resultados
│   └── HestiaLexer.java       ← generado por ANTLR a partir de HestiaLexer.g4
├── grammar/
│   └── HestiaLexer.g4         ← fuente de la gramática léxica
├── tests/
│   ├── valid/
│   │   ├── valid_program.hestia
│   │   ├── programa2_termostato.hestia
│   │   └── programa3_seguridad.hestia
│   └── invalid/
│       ├── error_program.hestia
│       └── combinado.hestia
├── docs/
│   ├── entregable_final.pdf
│   └── diagrama_automata.png 
└── capturas/
    ├── captura01_valido.png
    ├── captura02_errores.png
    └── captura03_combinado.png
```

---

## Cómo Ejecutar

### Requisitos

- **JDK 17** (o superior)
- **ANTLR 4.13.x** (archivo `antlr-4.13.2-complete.jar`)
- **Runtime de ANTLR** (`antlr4-runtime.jar`, normalmente en `/usr/share/java/` en Linux)

### Pasos

**1) Generar el lexer a partir de la gramática:**

```bash
# Desde la raíz del repositorio
java -jar /ruta/a/antlr-4.13.2-complete.jar -Dlanguage=Java -o src grammar/HestiaLexer.g4
```

Esto crea `src/HestiaLexer.java`, `src/HestiaLexer.tokens` y `src/HestiaLexer.interp`.

**2) Compilar el driver y el lexer:**

```bash
javac -cp "src:/usr/share/java/antlr4-runtime.jar" -encoding UTF-8 -d out src/*.java
```

**3) Ejecutar el lexer sobre un programa de prueba:**

```bash
java -cp "out:/usr/share/java/antlr4-runtime.jar" \
     -Dfile.encoding=UTF-8 \
     Main tests/valid/valid_program.hestia
```

### Ejecución desde IntelliJ IDEA

Si trabajas en IntelliJ, basta con:

1. Marcar la carpeta `src/` como **Sources Root** (clic derecho → Mark Directory as → Sources Root).
2. Agregar `antlr4-runtime.jar` a las dependencias del módulo (File → Project Structure → Libraries → +).
3. Click derecho sobre `Main.java` → Run, pasando como argumento la ruta al archivo `.hestia`.

---

### Tip para ejecución sencilla
### Windows
1. Ve a powershell y ejecuta el siguiente comando:
   ***Get-ChildItem -Path C:\ -Filter "antlr*.jar" -Recurse -ErrorAction SilentlyContinue***
Esto nos dará la ruta exacta del jar de ANTLR.
2. Una vez que la encuentres, para no tener que escribirla entera cada vez, puedes guardarla en una variable temporal de la sesión
con el siguiente comando: **ANTLR="ruta_del_jar"**
3. Una vez hecho lo anterior, ahora sí puedes ejecutar cada programa: 

**Compilar:**
javac -cp "src:$ANTLR" -encoding UTF-8 -d out src/HestiaLexer.java src/Main.java

**Ejecutar válido:**
java -cp "out:$ANTLR" -Dfile.encoding=UTF-8 Main tests/valid/valid_program.hestia

**Ejecutar con errores:**
java -cp "out:$ANTLR" -Dfile.encoding=UTF-8 Main tests/invalid/error_program.hestia

**Ejecutar combinado:**
java -cp "out:$ANTLR" -Dfile.encoding=UTF-8 Main tests/invalid/combinado.hestia

### Mac
1. Ve a terminal y ejecuta el siguiente comando:
   ***find ~/ -name "antlr*.jar" 2>/dev/null***
   Esto nos dará la ruta exacta del jar de ANTLR.
2. Una vez que la encuentres, para no tener que escribirla entera cada vez, puedes guardarla en una variable temporal de la sesión
   con el siguiente comando: **ANTLR="ruta_del_jar"**
3. Una vez hecho lo anterior, ahora sí puedes ejecutar cada programa:

**Compilar:**
javac -cp "src:$ANTLR" -encoding UTF-8 -d out src/HestiaLexer.java src/Main.java

**Ejecutar válido:**
java -cp "out:$ANTLR" -Dfile.encoding=UTF-8 Main tests/valid/valid_program.hestia

**Ejecutar con errores:**
java -cp "out:$ANTLR" -Dfile.encoding=UTF-8 Main tests/invalid/error_program.hestia

**Ejecutar combinado:**
java -cp "out:$ANTLR" -Dfile.encoding=UTF-8 Main tests/invalid/combinado.hestia
---

## Ejemplos de Uso

### Entrada:`tests/valid/valid_program.hestia`

```hestia
dispositivo luz_sala tipo: luz ubicacion: "Sala principal"

var hora_inicio = 22:00;

regla modo_noche {
    cuando hora >= hora_inicio
    si temperatura > 20 entonces
        luz_sala.atenuar(20)
    fin
}
```

### Salida esperada

```
Token List:
1:  (KEYWORD, "dispositivo")
2:  (IDENTIFIER, "luz_sala")
3:  (KEYWORD, "tipo")
4:  (DELIMITER, ":")
5:  (IDENTIFIER, "luz")
6:  (KEYWORD, "ubicacion")
7:  (DELIMITER, ":")
8:  (STRING, ""Sala principal"")
9:  (KEYWORD, "var")
10: (IDENTIFIER, "hora_inicio")
11: (OPERATOR, "=")
12: (TIME, "22:00")
13: (DELIMITER, ";")
14: (KEYWORD, "regla")
15: (IDENTIFIER, "modo_noche")
...
```

### Entrada con errores — `tests/invalid/error_program.hestia`

```hestia
var $precio = 150.0;
var 123abc = 5;
var resultado = x # 2;
```

### Salida esperada

```
Token List:
1: (KEYWORD, "var")
2: (IDENTIFIER, "precio")
3: (OPERATOR, "=")
4: (NUMBER_FLOAT, "150.0")
...

Error List:
Line 1, Column 5: Unknown symbol '$' detected.
Line 2, Column 5: Invalid identifier '123abc'.
Line 3, Column 19: Unknown symbol '#' detected.
```

---

## Trabajo Futuro

El alcance actual es únicamente el analizador léxico. Las siguientes extensiones están planeadas para semestres posteriores:

- **Analizador sintáctico (parser)** sobre la misma gramática ANTLR, construyendo el AST de cada programa.
- **Analizador semántico** que verifique el uso de dispositivos declarados, la coherencia de tipos en acciones, y que las palabras del sistema (`hora`, `temperatura`) no se redefinan.
- **Motor de ejecución** que conecte el lenguaje con dispositivos reales vía MQTT, Zigbee o Matter.
- **Soporte para más literales:** fechas (`2026-06-15`), duraciones (`5min`, `2h`), porcentajes (`50%`).

---

## Licencia

Este proyecto se distribuye bajo la licencia MIT. Ver `LICENSE` para los términos completos.
