import org.antlr.v4.runtime.*;
import org.antlr.v4.gui.Trees;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

/*
Lee un archivo .hestia, ejecuta el lexer generado por ANTLR,
clasifica cada token en su categoría léxica y produce la
salida con lista numerada de tokens válidos. Al final aparece
lista de errores con línea y columna.

Si el análisis léxico no encontró errores, además ejecuta el
analizador sintáctico (HestiaParser) sobre el mismo archivo y
reporta si la estructura del programa es válida o no.
 */
public class Main {
    // Categorías por conjunto de tipos de token.
    // Separar la clasificación aquí hace que agregar nuevos tokens en el futuro solo requiera tocar estos Sets

    private static final Set<Integer> KEYWORDS = Set.of(
            HestiaLexer.DISPOSITIVO, HestiaLexer.TIPO,
            HestiaLexer.UBICACION,   HestiaLexer.REGLA,
            HestiaLexer.MODO,        HestiaLexer.SI,
            HestiaLexer.ENTONCES,    HestiaLexer.SINO,
            HestiaLexer.FIN,         HestiaLexer.CUANDO,
            HestiaLexer.MIENTRAS,    HestiaLexer.PARA,
            HestiaLexer.EN,          HestiaLexer.VAR,
            HestiaLexer.VERDADERO,   HestiaLexer.FALSO,
            HestiaLexer.NULO,        HestiaLexer.HORA,
            HestiaLexer.TEMPERATURA, HestiaLexer.ESTADO,
            HestiaLexer.FUNCION,     HestiaLexer.RETORNAR   // <-- faltaban
    );

    private static final Set<Integer> OPERATORS = Set.of(
            HestiaLexer.IGUAL,       HestiaLexer.DISTINTO,
            HestiaLexer.MENOR_IGUAL, HestiaLexer.MAYOR_IGUAL,
            HestiaLexer.Y_LOGICO,    HestiaLexer.O_LOGICO,
            HestiaLexer.ASIGNAR,     HestiaLexer.MENOR,
            HestiaLexer.MAYOR,       HestiaLexer.NEGACION,
            HestiaLexer.SUMA,        HestiaLexer.RESTA,
            HestiaLexer.MULT,        HestiaLexer.DIV,
            HestiaLexer.MODULO
    );

    private static final Set<Integer> DELIMITERS = Set.of(
            HestiaLexer.PAREN_ABR,  HestiaLexer.PAREN_CER,
            HestiaLexer.LLAVE_ABR,  HestiaLexer.LLAVE_CER,
            HestiaLexer.CORCHE_ABR, HestiaLexer.CORCHE_CER,
            HestiaLexer.COMA,       HestiaLexer.PUNTO_COMA,
            HestiaLexer.DOS_PUNTOS, HestiaLexer.DOT
    );

    public static void main(String[] args) throws IOException {
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
        if (args.length < 1) {
            System.err.println("Uso: java Main <archivo.hestia>");
            System.exit(1);
        }

        // Segundo argumento opcional: --tree muestra el árbol sintáctico
        // (texto en consola + ventana gráfica de ANTLR) cuando el análisis
        // sintáctico termina sin errores.
        boolean mostrarArbol = Arrays.asList(args).contains("--tree");
        // --java: si no hay errores, traduce el programa a un archivo .java en generado/
        boolean generarJava = Arrays.asList(args).contains("--java");

        String source = new String(Files.readAllBytes(Paths.get(args[0])), StandardCharsets.UTF_8);
        CharStream stream = CharStreams.fromString(source);
        HestiaLexer lexer = new HestiaLexer(stream);

        // Quitamos el listener por defecto de ANTLR para manejar los errores nosotros mismos.
        lexer.removeErrorListeners();

        List<Token> validTokens = new ArrayList<>();
        List<String> errors = new ArrayList<>();
        ReporteErrores reporte = new ReporteErrores();

        Token tok;
        while ((tok = lexer.nextToken()).getType() != Token.EOF) {
            int type = tok.getType();
            String text = tok.getText();
            int line = tok.getLine();
            // ANTLR reporta columna en base 0; sumamos 1 para que coincida con la convención del proyecto.
            int col  = tok.getCharPositionInLine() + 1;

            if (type == HestiaLexer.DESCONOCIDO) {
                errors.add(String.format(
                        "Línea %d, Columna %d: Símbolo desconocido '%s' detectado.",
                        line, col, text));

            } else if (type == HestiaLexer.IDENT_INVALIDO) {
                errors.add(String.format(
                        "Línea %d, Columna %d: Identificador inválido '%s'.",
                        line, col, text));

            } else {
                validTokens.add(tok);
            }
        }

        // Imprimir lista numerada de tokens válidos
        for (int i = 0; i < validTokens.size(); i++) {
            Token  t = validTokens.get(i);
            String category = categoryOf(t.getType());
            String text = t.getText();

            // Para STRING quitamos las comillas externas
            if (t.getType() == HestiaLexer.STRING && text.length() >= 2) {
                text = text.substring(1, text.length() - 1);
            }

            System.out.printf("%d: (%s, \"%s\")%n", i + 1, category, text);
        }

        // Imprimir errores al final (si los hay)
        if (!errors.isEmpty()) {
            System.out.println();
            System.out.println("Lista de errores:");
            reporte.reportarTodos("LEXER", errors);
            reporte.imprimir("LEXER");
            reporte.imprimirResumen();
        }

        // Sección de Análisis Sintáctico

        // Aquí usamos una segunda instancia del lexer, envuelta en un
        // CommonTokenStream, porque el parser necesita un TokenStream
        // real (no puede conectarse al ciclo manual de nextToken()
        // que ya usamos arriba para listar los tokens).

        // Solo tiene sentido construir el árbol si el léxico ya confirmó que la entrada es válida;
        // si hay errores léxicos, el flujo de tokens está roto y el parser solo produciría
        // errores en cascada sin valor diagnóstico real.

        if (errors.isEmpty()) {
            List<String> syntaxErrors = new ArrayList<>();

            CharStream parserStream = CharStreams.fromString(source);
            HestiaLexer parserLexer = new HestiaLexer(parserStream);
            parserLexer.removeErrorListeners();

            CommonTokenStream tokenStream = new CommonTokenStream(parserLexer);
            HestiaParser parser = new HestiaParser(tokenStream);
            parser.removeErrorListeners();
            parser.addErrorListener(new HestiaSyntaxErrorListener(syntaxErrors));

            // programa() es la regla axioma (S) definida en HestiaParser.g4
            HestiaParser.ProgramaContext tree = parser.programa();

            System.out.println();
            if (syntaxErrors.isEmpty()) {
                System.out.println("Análisis sintáctico completado sin errores.");

                // Sección de Análisis Semántico
                HestiaSemanticVisitor semantico = new HestiaSemanticVisitor();
                semantico.visit(tree);
                System.out.println();
                if (semantico.getErrores().isEmpty()) {
                    System.out.println("Análisis semántico completado sin errores.");
                } else {
                    System.out.println("Lista de errores semánticos:");
                    reporte.reportarTodos("SEMANTIC", semantico.getErrores());
                    reporte.imprimir("SEMANTIC");
                    reporte.imprimirResumen();
                }

                // Sección de Traducción a Java (solo si el semántico no encontró errores)
                if (generarJava && semantico.getErrores().isEmpty()) {
                    String clase = HestiaJavaGenerator.nombreDeClase(Paths.get(args[0]).getFileName().toString());
                    String java = new HestiaJavaGenerator(semantico.getTipos(), clase).generar(tree);
                    Path carpeta = Paths.get("generado");
                    Files.createDirectories(carpeta);
                    Path destino = carpeta.resolve(clase + ".java");
                    Files.write(destino, java.getBytes(StandardCharsets.UTF_8));
                    System.out.println();
                    System.out.println("Traducción completada: " + destino);
                    System.out.println("Ejecútalo con: java " + destino + " [modo]");
                } else if (generarJava) {
                    System.out.println();
                    System.out.println("No se generó código Java: corrige primero los errores semánticos.");
                }

                if (mostrarArbol) {
                    // Representación en texto (formato LISP: cada paréntesis
                    // es un nodo). Útil para copiar/pegar en documentación.
                    System.out.println();
                    System.out.println("Árbol sintáctico (texto):");
                    System.out.println(tree.toStringTree(parser));

                    // Ventana gráfica del propio ANTLR
                    Trees.inspect(tree, parser);
                }
            } else {
                System.out.println("Lista de errores sintácticos:");
                reporte.reportarTodos("PARSER", syntaxErrors);
                reporte.imprimir("PARSER");
                reporte.imprimirResumen();
            }
        }
    }

    /**
     * Devuelve la categoría léxica de un tipo de token.
     */
    private static String categoryOf(int type) {
        if (KEYWORDS.contains(type))   return "KEYWORD";
        if (OPERATORS.contains(type))  return "OPERATOR";
        if (DELIMITERS.contains(type)) return "DELIMITER";
        switch (type) {
            case HestiaLexer.IDENTIFIER: return "IDENTIFIER";
            case HestiaLexer.INT:        return "NUMBER";
            case HestiaLexer.FLOAT:      return "NUMBER";
            case HestiaLexer.TIME:       return "TIME";
            case HestiaLexer.STRING:     return "STRING";
            default:                     return "DESCONOCIDO";
        }
    }

    /**
     * Captura errores sintácticos reportados por ANTLR durante
     * parser.programa(), con el mismo formato Línea/Columna que
     * ya se usa para los errores léxicos.
     */
    private static class HestiaSyntaxErrorListener extends BaseErrorListener {
        private final List<String> errores;

        HestiaSyntaxErrorListener(List<String> errores) {
            this.errores = errores;
        }

        @Override
        public void syntaxError(Recognizer<?, ?> recognizer, Object offendingSymbol,
                                int line, int charPositionInLine,
                                String msg, RecognitionException e) {
            errores.add(String.format(
                    "Línea %d, Columna %d: %s", line, charPositionInLine + 1, msg));
        }
    }
}