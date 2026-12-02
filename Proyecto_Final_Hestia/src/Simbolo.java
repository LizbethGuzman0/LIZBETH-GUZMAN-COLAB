// Simbolo.java — Una entrada de la tabla de símbolos.

public class Simbolo {

    public enum Categoria { VARIABLE, PARAMETRO, DISPOSITIVO, FUNCION }

    public final String nombre;
    public final Categoria categoria;
    public Tipo tipo;              // no es final: una variable DESCONOCIDA puede afinarse
    public final int linea;
    public final int numParametros; // solo tiene sentido para FUNCION (verificación 5)
    public String tipoDispositivo;  // solo para DISPOSITIVO: 'luz', 'sensor', ... (verificación 6)

    public Simbolo(String nombre, Categoria categoria, Tipo tipo, int linea, int numParametros) {
        this.nombre = nombre;
        this.categoria = categoria;
        this.tipo = tipo;
        this.linea = linea;
        this.numParametros = numParametros;
    }

    public Simbolo(String nombre, Categoria categoria, Tipo tipo, int linea) {
        this(nombre, categoria, tipo, linea, 0);
    }

    @Override
    public String toString() {
        String extra = categoria == Categoria.FUNCION ? ", " + numParametros + " parametro(s)" : "";
        return nombre + " [" + categoria + ", " + tipo + extra + ", linea " + linea + "]";
    }
}
