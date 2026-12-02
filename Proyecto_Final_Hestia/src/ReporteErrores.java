import java.util.ArrayList;
import java.util.List;

/**
 * Módulo unificado de reporte de errores. Todas las fases del compilador
 * (LEXER, PARSER, SEMANTIC) registran aquí sus errores con el nombre de la fase,
 * y el reporte se imprime con un mismo formato:
 *
 *     [FASE] Línea X, Columna Y: descripción
 */
public class ReporteErrores {

    /** Un error registrado: la fase que lo detectó y su mensaje (ya con línea y columna). */
    public static final class ErrorCompilador {
        public final String fase;
        public final String mensaje;

        ErrorCompilador(String fase, String mensaje) {
            this.fase = fase;
            this.mensaje = mensaje;
        }

        @Override
        public String toString() {
            return "[" + fase + "] " + mensaje;
        }
    }

    private final List<ErrorCompilador> errores = new ArrayList<>();

    public void reportar(String fase, String mensaje) {
        errores.add(new ErrorCompilador(fase, mensaje));
    }

    public void reportarTodos(String fase, List<String> mensajes) {
        for (String m : mensajes) {
            reportar(fase, m);
        }
    }

    /** Imprime los errores de una fase, en el orden en que se registraron. */
    public void imprimir(String fase) {
        for (ErrorCompilador e : errores) {
            if (e.fase.equals(fase)) {
                System.out.println(e);
            }
        }
    }

    public boolean hayErrores() {
        return !errores.isEmpty();
    }

    public int total() {
        return errores.size();
    }

    /** Línea final del reporte: "Compilación fallida con N error(es)." */
    public void imprimirResumen() {
        if (hayErrores()) {
            System.out.println();
            System.out.println("Compilación fallida con " + total()
                    + (total() == 1 ? " error." : " errores."));
        }
    }
}
