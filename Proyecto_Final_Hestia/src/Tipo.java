// Tipo.java — Tipos del lenguaje Hestia para el análisis semántico.
// Cada método del Visitor retornará uno de estos valores: es el
// atributo sintetizado de cada nodo de expresión.

public enum Tipo {
    ENTERO,
    FLOTANTE,
    HORA,
    CADENA,
    BOOLEANO,
    LISTA,
    NULO,
    DISPOSITIVO,
    DESCONOCIDO,   // comodín: parámetros sin tipo y retorno de llamadas a método
    ERROR;         // expresión ya marcada como inválida: evita errores en cascada

    /** ENTERO y FLOTANTE son los únicos tipos con los que se puede hacer aritmética. */
    public boolean esNumerico() {
        return this == ENTERO || this == FLOTANTE;
    }

    /**
     * ¿Se puede guardar un valor de tipo 'valor' en algo de tipo 'destino'?
     * - ERROR y DESCONOCIDO son compatibles con todo (no generan falsos errores).
     * - Mismo tipo: válido.
     * - ENTERO cabe en FLOTANTE (Java lo convierte solo). Al revés no.
     */
    public static boolean asignable(Tipo destino, Tipo valor) {
        if (destino == ERROR || valor == ERROR) return true;
        if (destino == DESCONOCIDO || valor == DESCONOCIDO) return true;
        if (destino == valor) return true;
        return destino == FLOTANTE && valor == ENTERO;
    }

    /**
     * Tipo que queda registrado para una variable declarada con 'var'.
     * Una variable inicializada con 'nulo' no tiene un tipo útil, así que
     * queda como DESCONOCIDO y acepta cualquier valor después.
     */
    public static Tipo inferirParaVar(Tipo deLaExpresion) {
        return deLaExpresion == NULO ? DESCONOCIDO : deLaExpresion;
    }
}
