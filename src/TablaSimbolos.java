// TablaSimbolos.java — Pila de ámbitos (una tabla hash por bloque abierto).
//
// - abrirAmbito()  : al entrar a regla, modo, funcion, mientras, para, si.
// - cerrarAmbito() : al salir del bloque.
// - declarar(...)  : error si el nombre ya existe en el ÁMBITO ACTUAL
//                    (verificación 2). Un nombre igual en un ámbito más
//                    externo NO es error: el local oculta al externo.
// - buscar(...)    : sube desde el ámbito actual hasta el global
//                    (verificación 1).

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;

public class TablaSimbolos {

    private final Deque<Map<String, Simbolo>> ambitos = new ArrayDeque<>();

    public TablaSimbolos() {
        abrirAmbito(); // ámbito global
    }

    public void abrirAmbito() {
        ambitos.push(new HashMap<>());
    }

    public void cerrarAmbito() {
        if (ambitos.size() <= 1) {
            throw new IllegalStateException("No se puede cerrar el ambito global");
        }
        ambitos.pop();
    }

    public int profundidad() {
        return ambitos.size();
    }

    /** @return true si se declaró; false si el nombre ya existía en el ámbito actual. */
    public boolean declarar(Simbolo s) {
        Map<String, Simbolo> actual = ambitos.peek();
        if (actual.containsKey(s.nombre)) return false;
        actual.put(s.nombre, s);
        return true;
    }

    /** Busca desde el ámbito más interno hacia el global. null si no existe. */
    public Simbolo buscar(String nombre) {
        for (Map<String, Simbolo> ambito : ambitos) { // ArrayDeque itera de la cima a la base
            Simbolo s = ambito.get(nombre);
            if (s != null) return s;
        }
        return null;
    }

    /** Busca solo en el ámbito actual (útil para mensajes de redeclaración). */
    public Simbolo buscarEnAmbitoActual(String nombre) {
        return ambitos.peek().get(nombre);
    }
}
