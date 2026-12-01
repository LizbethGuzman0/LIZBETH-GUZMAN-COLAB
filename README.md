# Hestia — Compilador Completo

Compilador de **Hestia**, un lenguaje de dominio específico para la automatización del hogar inteligente.
Incluye lexer, parser, análisis semántico y generación de código Java, implementado con **ANTLR 4.13.2**.
Los programas Hestia tienen extensión `.hestia`.

## Información del Curso

- **Materia:** Programación de Sistemas de Base 2
- **Institución:** Universidad Autónoma de Tamaulipas — Facultad de Ingeniería Tampico
- **Semestre:** 2026-2 (8vo. semestre, Grupo K)
- **Docente:** Muñoz Quintero Dante Adolfo
- **Equipo:** IntelliHouse

## Integrantes

| Nombre | Matrícula | Rol |
|---|---|---|
| Guzmán García Lizbeth Neri | 2223330160 | Lexer |
| Hernández Juárez José Ángel | 2203340189 | Generación de Código y Pruebas |
| Vega González Víctor Itiel | 2213390078 | Parser y AST |
| Zamora Camacho Adal Mauricio | 2213332218 | Análisis Semántico |

## Descripción del Lenguaje

Un programa Hestia declara dispositivos, reglas automáticas y modos manuales, y puede definir variables y funciones.

```
dispositivo luz_sala tipo: luz ubicacion: "Sala"
dispositivo ventilador tipo: clima ubicacion: "Recámara"

var limite = 28;

funcion enfriar(grados) {
    si grados > limite entonces
        retornar grados - limite;
    sino
        retornar 0;
    fin
}

regla clima_calido {
    cuando temperatura > 25.5
    ventilador.ajustar_velocidad(enfriar(30))
}

modo cine {
    luz_sala.atenuar(20)
}
```

## Fases del Compilador

1. **Lexer** (2026-1) — Tokenización 
2. **Parser** (2026-3) — Análisis sintáctico y árbol sintáctico 
3. **Análisis Semántico** (2026-3) — Tabla de símbolos, ámbitos y tipos 
4. **Generación de código** (2026-3) — Traducción a un archivo `.java` 

## Cómo Ejecutar

### Requisitos

- Java 11 o superior (JDK)
- `antlr-4.13.2-complete.jar` ([descarga](https://www.antlr.org/download.html))

### Compilar y ejecutar

```bash
# Clonar el repositorio
git clone https://github.com/TSMJosem/Sistemas_De_Base_2.git
cd Sistemas_De_Base_2/Proyecto_Final_Hestia

# (Solo si cambias la gramática) regenerar lexer y parser
java -jar $ANTLR -visitor -o src grammar/HestiaLexer.g4 grammar/HestiaParser.g4

# Compilar el compilador
mkdir -p out && javac -cp $ANTLR -encoding UTF-8 -d out src/*.java

# Analizar un programa y traducirlo a Java
java -cp out:$ANTLR Main examples/rutina_noche.hestia --java

# Ejecutar el Java generado (con un modo, o sin argumentos para listarlos)
java generado/Rutina_noche.java dormir
java generado/Rutina_noche.java --hora=23:30 --temperatura=26
```

Banderas de `Main`: `--java` (genera `generado/<Programa>.java`) y `--tree` (muestra el árbol sintáctico).
Banderas del programa generado: `<modo>`, `--hora=HH:MM`, `--temperatura=N`, `--estado=true|false`.

### Suite de pruebas

```bash
ANTLR=/ruta/antlr-4.13.2-complete.jar tests/test_runner.sh
```

## Estructura del Proyecto

```
Proyecto_Final_Hestia/
├── src/         # Código fuente del compilador (Lexer/Parser generados + Visitors)
├── grammar/     # HestiaLexer.g4 y HestiaParser.g4
├── tests/       # valid/, invalid/ y test_runner.sh
├── examples/    # Programas de ejemplo de Hestia
└── docs/        # entregable_final.pdf, diagramas y decisiones de diseño
```

| Archivo | Responsabilidad |
|---|---|
| `Main.java` | Punto de entrada: orquesta el pipeline |
| `HestiaSemanticVisitor.java` | Análisis semántico (acciones semánticas) |
| `TablaSimbolos.java`, `Simbolo.java`, `Tipo.java` | Tabla de símbolos con ámbitos y sistema de tipos |
| `CatalogoDispositivos.java` | Acciones válidas por tipo de dispositivo |
| `HestiaJavaGenerator.java`, `RuntimeHestia.java` | Generación de código Java y su biblioteca de ejecución |
| `ReporteErrores.java` | Reporte unificado de errores de todas las fases |

## Tokens Reconocidos

- **Palabras reservadas (22):** dispositivo, tipo, ubicacion, regla, cuando, modo, funcion, retornar, si, entonces, sino, fin, mientras, para, en, var, verdadero, falso, nulo, hora, temperatura, estado
- **Operadores:** `+ - * / %`, `== != < > <= >=`, `&& || !`, `=`
- **Delimitadores:** `( ) { } [ ] , ; : .`
- **Literales:** enteros, flotantes, horas (`HH:MM`), cadenas e identificadores

## Reportes de Error

Todas las fases reportan fase, línea y columna:

```
[LEXER] Línea 7, Columna 5: Símbolo desconocido '$' detectado.
[PARSER] Línea 9, Columna 5: missing ';' at 'luz_sala'
[SEMANTIC] Línea 4, Columna 17: Variable 'fantasma' no declarada.
```

## Documentación Completa

Ver [`docs/entregable_final.pdf`](docs/entregable_final.pdf) para la especificación detallada, la arquitectura y la demostración funcional,
y [`docs/design_decisions.md`](docs/design_decisions.md) para las decisiones de diseño.
