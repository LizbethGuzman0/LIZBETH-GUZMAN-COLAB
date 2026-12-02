import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

/*
 * Catálogo de dispositivos de Hestia: qué acciones admite cada tipo.
 *
 * Es la ÚNICA fuente de verdad. La usan dos partes:
 *  - el analizador semántico (verificación 6: acción válida para el tipo de dispositivo);
 *  - el generador Java, que copia este catálogo dentro de la clase Dispositivo del
 *    programa generado para validar en ejecución los casos que no se pueden
 *    resolver al compilar (por ejemplo, el objeto de un 'para').
 */
public final class CatalogoDispositivos {

    private static final Map<String, Set<String>> CATALOGO = new LinkedHashMap<>();

    private static void tipo(String nombre, String... acciones) {
        CATALOGO.put(nombre, Collections.unmodifiableSet(new LinkedHashSet<>(Arrays.asList(acciones))));
    }

    static {
        tipo("luz",     "encender", "apagar", "atenuar");
        tipo("foco",    "encender", "apagar", "atenuar");
        tipo("media",   "encender", "apagar", "grabar", "pausar");
        tipo("clima",   "encender", "apagar", "ajustar", "ajustar_velocidad");
        tipo("alarma",  "activar", "desactivar");
        tipo("sensor",  "activar", "desactivar");
        tipo("energia", "encender", "apagar", "pausar");
    }

    private CatalogoDispositivos() { }

    public static boolean esTipoConocido(String tipo) {
        return CATALOGO.containsKey(tipo);
    }

    public static Set<String> acciones(String tipo) {
        Set<String> a = CATALOGO.get(tipo);
        return a == null ? Collections.<String>emptySet() : a;
    }

    public static boolean permite(String tipo, String accion) {
        return acciones(tipo).contains(accion);
    }

    public static Set<String> tipos() {
        return CATALOGO.keySet();
    }
}
