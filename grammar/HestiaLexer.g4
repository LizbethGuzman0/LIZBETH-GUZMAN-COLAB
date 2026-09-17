lexer grammar HestiaLexer;

//Palabras reservadas
DISPOSITIVO : 'dispositivo' ;
TIPO        : 'tipo' ;
UBICACION   : 'ubicacion' ;
REGLA       : 'regla' ;
MODO        : 'modo' ;

FUNCION     : 'funcion' ;
RETORNAR    : 'retornar' ;

SI          : 'si' ;
ENTONCES    : 'entonces' ;
SINO        : 'sino' ;
FIN         : 'fin' ;
CUANDO      : 'cuando' ;

MIENTRAS    : 'mientras' ;
PARA        : 'para' ;
EN          : 'en' ;

VAR         : 'var' ;
VERDADERO   : 'verdadero' ;
FALSO       : 'falso' ;
NULO        : 'nulo' ;

// Sensores del sistema
// Estas palabras representan lecturas del entorno físico
// Son reservadas porque Hestia las expone automáticamente
// el usuario no puede declarar variables con estos nombres
HORA        : 'hora' ;
TEMPERATURA : 'temperatura' ;
ESTADO      : 'estado' ;

// Operadores
// Los de 2 caracteres van antes que los de 1 para que el
// longest match elija el token correcto. Ejemplo: >= debe
// ganarle a > cuando la entrada es >=
IGUAL       : '==' ;
DISTINTO    : '!=' ;
MENOR_IGUAL : '<=' ;
MAYOR_IGUAL : '>=' ;
Y_LOGICO    : '&&' ;
O_LOGICO    : '||' ;
ASIGNAR     : '=' ;
MENOR       : '<' ;
MAYOR       : '>' ;
NEGACION    : '!' ;
SUMA        : '+' ;
RESTA       : '-' ;
MULT        : '*' ;

DIV         : '/' ;
MODULO      : '%' ;

// Delimitadores
PAREN_ABR   : '(' ;
PAREN_CER   : ')' ;
LLAVE_ABR   : '{' ;
LLAVE_CER   : '}' ;
CORCHE_ABR  : '[' ;
CORCHE_CER  : ']' ;
COMA        : ',' ;
PUNTO_COMA  : ';' ;
DOS_PUNTOS  : ':' ;
DOT         : '.' ;

// Token especial "Time" que significa la hora del día en formato de 24 hrs
// Reconoce horas en formato HH:MM de 00:00 a 23:59.
// Debe ir antes que int y dos_puntos para que el longest
// match elija time cuando se ve "22:00" completo
// en lugar de int "22" + dos_puntos + int "00".

TIME : ('0' [0-9] | '1' [0-9] | '2' [0-3]) ':' [0-5] [0-9] ;

// Float va antes que int
FLOAT : [0-9]+ '.' [0-9]+ ;
INT   : [0-9]+ ;

// Cadenas de texto que permiten secuencias de escape
// Hestia prohíbe saltos de línea sin escapar dentro de la cadena.
STRING : '"' ( ~["\r\n\\] | '\\' . )* '"' ;

// Indentificadores inválidos
// Captura secuencias como "123abc" antes de que int capture solo "123".
// El longest match elige esta regla porque
// "123abc" (6 chars) > "123" (3 chars), y la marcamos como error.
IDENT_INVALIDO : [0-9]+ [a-zA-ZáéíóúÁÉÍÓÚñÑ_] [a-zA-ZáéíóúÁÉÍÓÚñÑ_0-9]* ;

// Identificadores válidos
// Soporta letras con tilde y ñ para nombres en español
// Debe ir después de las palabras reservadas.
IDENTIFIER : [a-zA-ZáéíóúÁÉÍÓÚñÑ_] [a-zA-ZáéíóúÁÉÍÓÚñÑ_0-9]* ;

// Comentarios y espacios en blanco
COMENTARIO_LINEA  : '//' ~[\r\n]*   -> skip ;
COMENTARIO_BLOQUE : '/*' .*? '*/'   -> skip ;
ESPACIOS          : [ \t\r\n]+      -> skip ;

// Captura de símbolos desconocidos
// Red de seguridad: cualquier carácter no reconocido por las reglas anteriores llega aquí
// Así el lexer no aborta ante símbolos como $, #, @, y puede seguir reportando errores.
DESCONOCIDO : . ;
