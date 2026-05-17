import org.antlr.v4.runtime.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;

/*
Lee un archivo .hestia, ejecuta el lexer generado por ANTLR,
clasifica cada token en su categoría léxica y produce la
salida con lista numerada de tokens válidos. Al final aparece
lista de errores con línea y columna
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
        HestiaLexer.TEMPERATURA, HestiaLexer.ESTADO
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

        String source = new String(Files.readAllBytes(Paths.get(args[0])), StandardCharsets.UTF_8);
        CharStream stream = CharStreams.fromString(source);
        HestiaLexer lexer = new HestiaLexer(stream);

        // Quitamos el listener por defecto de ANTLR para manejar los errores nosotros mismos.
        lexer.removeErrorListeners();

        List<Token> validTokens = new ArrayList<>();
        List<String> errors     = new ArrayList<>();

        Token tok;
        while ((tok = lexer.nextToken()).getType() != Token.EOF) {
            int    type = tok.getType();
            String text = tok.getText();
            int    line = tok.getLine();
            // ANTLR reporta columna en base 0; sumamos 1 para que coincida con la convención del proyecto.
            int    col  = tok.getCharPositionInLine() + 1;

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
            Token  t        = validTokens.get(i);
            String category = categoryOf(t.getType());
            String text     = t.getText();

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
            errors.forEach(System.out::println);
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
}
//Prueba para push