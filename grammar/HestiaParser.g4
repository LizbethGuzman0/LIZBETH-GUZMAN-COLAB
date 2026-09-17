// ============================================================
// HestiaParser.g4 — Analizador sintáctico de Hestia
// Universidad Autónoma de Tamaulipas — Facultad de Ingeniería Tampico
// Equipo IntelliHouse — Programación de Sistemas de Base 1 (2026-1)
//
// Reutiliza el catálogo de tokens de HestiaLexer.g4 mediante tokenVocab.
// Requiere que HestiaLexer.g4 ya tenga agregados FUNCION y RETORNAR
// (ver PARCHE_HestiaLexer.txt).
// ============================================================

parser grammar HestiaParser;

options { tokenVocab = HestiaLexer; }


// ============================================================
// AXIOMA (S) — punto de entrada de todo el análisis
// ============================================================

programa
    : declaracion* EOF
    ;


// ============================================================
// DECLARACIONES DE NIVEL SUPERIOR
// Solo aquí puede aparecer: dispositivos, variables globales,
// reglas, modos y funciones. Nada "se ejecuta" a este nivel.
// ============================================================

declaracion
    : dispositivoDecl
    | varDecl
    | reglaDecl
    | modoDecl
    | funcionDecl
    ;

dispositivoDecl
    : DISPOSITIVO IDENTIFIER TIPO ':' IDENTIFIER (UBICACION ':' STRING)?
    ;

reglaDecl
    : REGLA IDENTIFIER '{' CUANDO expresion sentencia* '}'
    ;

modoDecl
    : MODO IDENTIFIER '{' sentencia* '}'
    ;

funcionDecl
    : FUNCION IDENTIFIER '(' parametros? ')' '{' sentencia* '}'
    ;

parametros
    : IDENTIFIER (',' IDENTIFIER)*
    ;


// ============================================================
// SENTENCIAS — lo que puede aparecer DENTRO de un bloque
// { ... } de regla, modo o funcion. Es la regla más importante:
// permite anidamiento real (si dentro de mientras dentro de
// funcion, etc.) porque se referencia a sí misma indirectamente
// a través de siStmt/mientrasStmt/paraStmt.
// ============================================================

sentencia
    : varDecl
    | asignacion
    | siStmt
    | mientrasStmt
    | paraStmt
    | retornarStmt
    | expresionStmt
    ;

// var SIEMPRE termina en ';' — es una decisión de diseño consistente
// con todos los programas de ejemplo escritos hasta ahora.
varDecl
    : VAR IDENTIFIER '=' expresion ';'
    ;

// Asignación a una variable ya existente. También termina en ';'.
asignacion
    : IDENTIFIER '=' expresion ';'
    ;

// si...entonces...sino...fin — SIN llaves, con la palabra FIN,
// tal como en todos los ejemplos (distinto de regla/modo/funcion,
// que sí usan llaves). Es la decisión de diseño que ya identificamos
// como la fuente más probable de errores de usuario.
siStmt
    : SI expresion ENTONCES sentencia* (SINO sentencia*)? FIN
    ;

mientrasStmt
    : MIENTRAS expresion '{' sentencia* '}'
    ;

// "para X en Y { ... }" — sin la palabra CADA (ver nota de diseño).
paraStmt
    : PARA IDENTIFIER EN expresion '{' sentencia* '}'
    ;

// retornar es opcional-con-valor: "retornar;" o "retornar expresion;"
retornarStmt
    : RETORNAR expresion? ';'
    ;

// Una llamada usada como sentencia independiente — SIN ';',
// tal como "luz_sala.encender()" en todos los ejemplos.
// Cualquier expresion es sintácticamente válida aquí; que tenga
// sentido usarla "suelta" es una verificación semántica, no sintáctica.
expresionStmt
    : expresion
    ;


// ============================================================
// EXPRESIONES — con precedencia real (ver documento
// "Precedencia_Operadores_Hestia" para el porqué de cada orden).
// ANTLR resuelve la recursión izquierda automáticamente; el ORDEN
// de las alternativas define qué ata más fuerte.
// ============================================================

expresion
    // --- Agrupación y unarios: máxima precedencia ---
    : '(' expresion ')'                                        # parentesis
    | '!' expresion                                             # negacionLogica
    | '-' expresion                                             # negacionAritmetica

    // --- Aritméticos ---
    | expresion op=('*'|'/'|'%') expresion                      # multDiv
    | expresion op=('+'|'-') expresion                          # sumaResta

    // --- Relacionales ---
    | expresion op=('<'|'>'|'<='|'>=') expresion                # comparacionRelacional
    | expresion op=('=='|'!=') expresion                        # comparacionIgualdad

    // --- Lógicos ---
    | expresion '&&' expresion                                  # logicoY
    | expresion '||' expresion                                  # logicoO

    // --- Estructuras propias del dominio ---
    | '[' (expresion (',' expresion)*)? ']'                     # listaExpr
    | IDENTIFIER '.' IDENTIFIER '(' argumentos? ')'              # llamadaMetodo
    | IDENTIFIER '(' argumentos? ')'                             # llamadaFuncion

    // --- Primarios / hojas del árbol ---
    | IDENTIFIER                                                 # identificadorExpr
    | INT                                                         # enteroExpr
    | FLOAT                                                       # flotanteExpr
    | TIME                                                        # horaExpr
    | STRING                                                      # cadenaExpr
    | VERDADERO                                                   # verdaderoExpr
    | FALSO                                                       # falsoExpr
    | NULO                                                        # nuloExpr

    // --- Sensores del sistema: son KEYWORDS, no IDENTIFIER,
    //     por eso necesitan su propia alternativa ---
    | HORA                                                        # horaSensorExpr
    | TEMPERATURA                                                 # temperaturaSensorExpr
    | ESTADO                                                      # estadoSensorExpr
    ;

argumentos
    : expresion (',' expresion)*
    ;
