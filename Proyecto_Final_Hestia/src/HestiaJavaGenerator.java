import org.antlr.v4.runtime.Token;
import org.antlr.v4.runtime.tree.ParseTree;
import org.antlr.v4.runtime.tree.ParseTreeProperty;
import org.antlr.v4.runtime.tree.TerminalNode;

import java.text.Normalizer;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/*
 * HestiaJavaGenerator — Traductor de Hestia a código Java final.
 *
 * Es un segundo Visitor sobre el mismo árbol sintáctico. En términos de SDT:
 *   - cada método visitX es la acción de traducción de la producción X;
 *   - el atributo sintetizado de una expresión es un String con su código Java;
 *   - el Tipo de cada nodo (atributo calculado por el analizador semántico)
 *     llega por el árbol anotado (ParseTreeProperty<Tipo>);
 *   - los ámbitos de nombres son el atributo heredado.
 *
 * Estrategia de tipos: donde el tipo se conoce, se emiten operadores nativos de
 * Java (a + b); donde es DESCONOCIDO (parámetros, retorno de funciones, objetos
 * de un 'para'), se emite una llamada a un ayudante dinámico (Hestia.add(a, b)).
 *
 * Solo debe invocarse si el análisis semántico no encontró errores.
 */
public class HestiaJavaGenerator extends HestiaParserBaseVisitor<String> {

    private static final Set<String> RESERVADAS = new HashSet<String>(Arrays.asList(
            // palabras reservadas de Java
            "abstract", "assert", "boolean", "break", "byte", "case", "catch", "char", "class",
            "const", "continue", "default", "do", "double", "else", "enum", "extends", "final",
            "finally", "float", "for", "goto", "if", "implements", "import", "instanceof", "int",
            "interface", "long", "native", "new", "package", "private", "protected", "public",
            "return", "short", "static", "strictfp", "super", "switch", "synchronized", "this",
            "throw", "throws", "transient", "try", "void", "volatile", "while", "true", "false",
            "null", "var", "yield", "record", "_",
            // nombres que usa el código generado: no pueden ser variables de Hestia
            "String", "System", "Object", "Integer", "Double", "Boolean", "Math", "Exception",
            "RuntimeException", "LocalTime", "List", "ArrayList", "Arrays", "Map", "HashMap",
            "Set", "LinkedHashSet", "Objects", "Hestia", "Dispositivo", "Sensores", "HestiaError",
            "RuntimeHestia", "MODOS", "args"));

    private static final class Var {
        final String java;
        final Tipo tipo;
        Var(String java, Tipo tipo) { this.java = java; this.tipo = tipo; }
    }

    private static final class Fn {
        final String java;
        Fn(String java) { this.java = java; }
    }

    private final ParseTreeProperty<Tipo> tipos;
    private final String clase;

    private final Deque<Map<String, Var>> ambitos = new ArrayDeque<Map<String, Var>>();
    private final Map<String, Fn> funciones = new HashMap<String, Fn>();
    private final Set<String> globales = new HashSet<String>();
    private final Set<String> metodos = new HashSet<String>(Arrays.asList("main", "inicializar", "ejecutarModo"));
    private Set<String> locales = new HashSet<String>();

    private StringBuilder sb = new StringBuilder();
    private int ind = 0;

    public HestiaJavaGenerator(ParseTreeProperty<Tipo> tipos, String clase) {
        this.tipos = tipos;
        this.clase = clase;
    }

    /** Nombre de clase Java válido a partir del nombre del archivo .hestia. */
    public static String nombreDeClase(String archivo) {
        String base = archivo;
        int punto = base.lastIndexOf('.');
        if (punto > 0) base = base.substring(0, punto);
        base = Normalizer.normalize(base, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        base = base.replaceAll("[^A-Za-z0-9_]", "_");
        if (base.isEmpty() || Character.isDigit(base.charAt(0))) base = "P" + base;
        base = Character.toUpperCase(base.charAt(0)) + base.substring(1);
        if (RESERVADAS.contains(base)) base = base + "_Programa";
        return base;
    }

    // ------------------------------------------------------------------
    // Programa completo
    // ------------------------------------------------------------------

    public String generar(HestiaParser.ProgramaContext prog) {
        ambitos.clear();
        ambitos.push(new HashMap<String, Var>());

        List<String[]> reglas = new ArrayList<String[]>(); // {nombre Hestia, método Java}
        List<String[]> modos = new ArrayList<String[]>();
        StringBuilder campos = new StringBuilder();
        StringBuilder init = new StringBuilder();
        StringBuilder cuerpo = new StringBuilder();

        // Pasada 1: nombres globales, para poder usarlos antes de su declaración.
        for (HestiaParser.DeclaracionContext d : prog.declaracion()) {
            if (d.dispositivoDecl() != null) {
                String n = d.dispositivoDecl().IDENTIFIER(0).getText();
                String j = mangle(n);
                globales.add(j);
                ambitos.peek().put(n, new Var(j, Tipo.DISPOSITIVO));
            } else if (d.varDecl() != null) {
                globales.add(mangle(d.varDecl().IDENTIFIER().getText()));
            } else if (d.funcionDecl() != null) {
                String n = d.funcionDecl().IDENTIFIER().getText();
                funciones.put(n, new Fn(metodoUnico(mangle(n))));
            }
        }

        // Pasada 2: generación, en el orden del archivo.
        for (HestiaParser.DeclaracionContext d : prog.declaracion()) {
            if (d.dispositivoDecl() != null) {
                HestiaParser.DispositivoDeclContext dd = d.dispositivoDecl();
                String ubic = dd.STRING() == null ? "null" : literalCadena(dd.STRING().getText());
                campos.append("    static final Dispositivo ").append(mangle(dd.IDENTIFIER(0).getText()))
                        .append(" = new Dispositivo(").append(literal(dd.IDENTIFIER(0).getText()))
                        .append(", ").append(literal(dd.IDENTIFIER(1).getText()))
                        .append(", ").append(ubic).append(");\n");
            } else if (d.varDecl() != null) {
                HestiaParser.VarDeclContext v = d.varDecl();
                String expr = visit(v.expresion());
                Tipo t = Tipo.inferirParaVar(tipoDe(v.expresion()));
                String n = v.IDENTIFIER().getText();
                String j = mangle(n);
                ambitos.peek().put(n, new Var(j, t));
                campos.append("    static ").append(javaTipo(t)).append(" ").append(j).append(";\n");
                init.append("        ").append(j).append(" = ").append(expr).append(";\n");
            } else if (d.funcionDecl() != null) {
                sb = cuerpo;
                ind = 1;
                generarFuncion(d.funcionDecl());
            } else if (d.reglaDecl() != null) {
                String n = d.reglaDecl().IDENTIFIER().getText();
                String m = metodoUnico("regla_" + n);
                reglas.add(new String[] { n, m });
                sb = cuerpo;
                ind = 1;
                generarRegla(d.reglaDecl(), m);
            } else if (d.modoDecl() != null) {
                String n = d.modoDecl().IDENTIFIER().getText();
                String m = metodoUnico("modo_" + n);
                modos.add(new String[] { n, m });
                sb = cuerpo;
                ind = 1;
                generarModo(d.modoDecl(), m);
            }
        }

        StringBuilder out = new StringBuilder();
        out.append("// Generado automáticamente por el compilador de Hestia. No editar a mano.\n");
        out.append("// Uso: java ").append(clase).append(".java [modo] [--hora=HH:MM] [--temperatura=N] [--estado=true|false]\n");
        out.append("import java.time.LocalTime;\n");
        out.append("import java.util.ArrayList;\n");
        out.append("import java.util.Arrays;\n");
        out.append("import java.util.HashMap;\n");
        out.append("import java.util.LinkedHashSet;\n");
        out.append("import java.util.List;\n");
        out.append("import java.util.Map;\n");
        out.append("import java.util.Objects;\n");
        out.append("import java.util.Set;\n\n");
        out.append("public class ").append(clase).append(" {\n\n");
        out.append("    // ---- Dispositivos y variables globales ----\n").append(campos).append("\n");
        out.append("    static void inicializar() {\n").append(init).append("    }\n\n");
        out.append("    // ---- Funciones, reglas y modos ----\n").append(cuerpo);
        out.append(generarMain(reglas, modos));
        out.append("\n").append(RuntimeHestia.codigo(catalogoJava()));
        out.append("}\n");
        return out.toString();
    }

    private String generarMain(List<String[]> reglas, List<String[]> modos) {
        StringBuilder m = new StringBuilder();
        m.append("    // ---- Punto de entrada ----\n");
        m.append("    static final String[] MODOS = {");
        for (int i = 0; i < modos.size(); i++) {
            if (i > 0) m.append(", ");
            m.append(literal(modos.get(i)[0]));
        }
        m.append("};\n\n");
        m.append("    static void ejecutarModo(String nombre) {\n");
        m.append("        switch (nombre) {\n");
        for (String[] modo : modos) {
            m.append("            case ").append(literal(modo[0])).append(": ").append(modo[1]).append("(); break;\n");
        }
        m.append("            default:\n");
        m.append("                throw new HestiaError(\"El modo '\" + nombre + \"' no existe. Modos disponibles: \"\n");
        m.append("                        + (MODOS.length == 0 ? \"(ninguno)\" : String.join(\", \", MODOS)));\n");
        m.append("        }\n");
        m.append("    }\n\n");
        m.append("    public static void main(String[] args) throws Exception {\n");
        m.append("        System.setOut(new java.io.PrintStream(System.out, true, \"UTF-8\"));\n");
        m.append("        try {\n");
        m.append("            String modo = Hestia.procesarArgumentos(args);\n");
        m.append("            inicializar();\n");
        m.append("            System.out.println(\"== Reglas ==\");\n");
        if (reglas.isEmpty()) {
            m.append("            System.out.println(\"  (el programa no define reglas)\");\n");
        }
        for (String[] r : reglas) {
            m.append("            ").append(r[1]).append("();\n");
        }
        m.append("            if (modo == null) {\n");
        m.append("                System.out.println(\"== Modos disponibles ==\");\n");
        m.append("                System.out.println(\"  \" + (MODOS.length == 0 ? \"(ninguno)\" : String.join(\", \", MODOS)));\n");
        m.append("                System.out.println(\"  Para activar uno: java ").append(clase).append(".java <modo>\");\n");
        m.append("            } else {\n");
        m.append("                System.out.println(\"== Modo \" + modo + \" ==\");\n");
        m.append("                ejecutarModo(modo);\n");
        m.append("            }\n");
        m.append("        } catch (RuntimeException e) {\n");
        m.append("            System.err.println(\"Error de ejecución: \" + e.getMessage());\n");
        m.append("            System.exit(1);\n");
        m.append("        }\n");
        m.append("    }\n");
        return m.toString();
    }

    private String catalogoJava() {
        StringBuilder c = new StringBuilder();
        for (String t : CatalogoDispositivos.tipos()) {
            c.append("            tipo(").append(literal(t));
            for (String a : CatalogoDispositivos.acciones(t)) c.append(", ").append(literal(a));
            c.append(");\n");
        }
        return c.toString();
    }

    // ------------------------------------------------------------------
    // Funciones, reglas y modos
    // ------------------------------------------------------------------

    private void generarFuncion(HestiaParser.FuncionDeclContext ctx) {
        locales = new HashSet<String>();
        abrir();
        StringBuilder params = new StringBuilder();
        if (ctx.parametros() != null) {
            for (TerminalNode p : ctx.parametros().IDENTIFIER()) {
                Var v = declararLocal(p.getText(), Tipo.DESCONOCIDO);
                if (params.length() > 0) params.append(", ");
                params.append("Object ").append(v.java);
            }
        }
        String nombre = funciones.get(ctx.IDENTIFIER().getText()).java;
        linea("static Object " + nombre + "(" + params + ") {");
        ind++;
        emitir(ctx.sentencia());
        if (!siempreRetorna(ctx.sentencia())) linea("return null;");
        ind--;
        linea("}");
        sb.append("\n");
        cerrar();
    }

    private void generarRegla(HestiaParser.ReglaDeclContext ctx, String metodo) {
        locales = new HashSet<String>();
        abrir();
        linea("static void " + metodo + "() {");
        ind++;
        linea("if (Hestia.regla(" + literal(ctx.IDENTIFIER().getText()) + ", " + condicion(ctx.expresion()) + ")) {");
        ind++;
        emitir(ctx.sentencia());
        ind--;
        linea("}");
        ind--;
        linea("}");
        sb.append("\n");
        cerrar();
    }

    private void generarModo(HestiaParser.ModoDeclContext ctx, String metodo) {
        locales = new HashSet<String>();
        abrir();
        linea("static void " + metodo + "() {");
        ind++;
        emitir(ctx.sentencia());
        ind--;
        linea("}");
        sb.append("\n");
        cerrar();
    }

    /** ¿Toda ruta de esta lista de sentencias termina en 'retornar'? (evita código inalcanzable en Java) */
    private static boolean siempreRetorna(List<HestiaParser.SentenciaContext> ss) {
        ss = recortar(ss);
        if (ss.isEmpty()) return false;
        HestiaParser.SentenciaContext ultima = ss.get(ss.size() - 1);
        if (ultima.retornarStmt() != null) return true;
        if (ultima.siStmt() != null && ultima.siStmt().SINO() != null) {
            List<List<HestiaParser.SentenciaContext>> r = ramas(ultima.siStmt());
            return siempreRetorna(r.get(0)) && siempreRetorna(r.get(1));
        }
        return false;
    }

    /** Lo que sigue a un 'retornar' en el mismo bloque es inalcanzable: Java no lo compilaría, así que no se traduce. */
    private static List<HestiaParser.SentenciaContext> recortar(List<HestiaParser.SentenciaContext> ss) {
        for (int i = 0; i < ss.size(); i++) {
            if (ss.get(i).retornarStmt() != null) return ss.subList(0, i + 1);
        }
        return ss;
    }

    private void emitir(List<HestiaParser.SentenciaContext> sentencias) {
        for (HestiaParser.SentenciaContext s : recortar(sentencias)) visit(s);
    }

    private static List<List<HestiaParser.SentenciaContext>> ramas(HestiaParser.SiStmtContext ctx) {
        List<HestiaParser.SentenciaContext> si = new ArrayList<HestiaParser.SentenciaContext>();
        List<HestiaParser.SentenciaContext> sino = new ArrayList<HestiaParser.SentenciaContext>();
        boolean enSino = false;
        for (ParseTree h : ctx.children) {
            if (h instanceof TerminalNode && ((TerminalNode) h).getSymbol().getType() == HestiaParser.SINO) {
                enSino = true;
            } else if (h instanceof HestiaParser.SentenciaContext) {
                (enSino ? sino : si).add((HestiaParser.SentenciaContext) h);
            }
        }
        List<List<HestiaParser.SentenciaContext>> r = new ArrayList<List<HestiaParser.SentenciaContext>>();
        r.add(si);
        r.add(sino);
        return r;
    }

    // ------------------------------------------------------------------
    // Sentencias (emiten líneas; no retornan valor)
    // ------------------------------------------------------------------

    @Override
    public String visitVarDecl(HestiaParser.VarDeclContext ctx) {
        String expr = visit(ctx.expresion()); // antes de declarar: 'var x = x' no ve la nueva x
        Tipo t = Tipo.inferirParaVar(tipoDe(ctx.expresion()));
        Var v = declararLocal(ctx.IDENTIFIER().getText(), t);
        linea(javaTipo(t) + " " + v.java + " = " + expr + ";");
        return null;
    }

    @Override
    public String visitAsignacion(HestiaParser.AsignacionContext ctx) {
        String expr = visit(ctx.expresion());
        Var v = buscar(ctx.IDENTIFIER().getText());
        linea(v.java + " = " + convertir(expr, tipoDe(ctx.expresion()), v.tipo) + ";");
        return null;
    }

    @Override
    public String visitSiStmt(HestiaParser.SiStmtContext ctx) {
        List<List<HestiaParser.SentenciaContext>> r = ramas(ctx);
        linea("if (" + condicion(ctx.expresion()) + ") {");
        bloque(r.get(0));
        if (ctx.SINO() != null) {
            linea("} else {");
            bloque(r.get(1));
        }
        linea("}");
        return null;
    }

    @Override
    public String visitMientrasStmt(HestiaParser.MientrasStmtContext ctx) {
        linea("while (" + condicion(ctx.expresion()) + ") {");
        bloque(ctx.sentencia());
        linea("}");
        return null;
    }

    @Override
    public String visitParaStmt(HestiaParser.ParaStmtContext ctx) {
        String col = visit(ctx.expresion());
        if (tipoDe(ctx.expresion()) != Tipo.LISTA) col = "Hestia.aLista(" + col + ")";
        abrir();
        Var v = declararLocal(ctx.IDENTIFIER().getText(), Tipo.DESCONOCIDO);
        linea("for (Object " + v.java + " : " + col + ") {");
        ind++;
        emitir(ctx.sentencia());
        ind--;
        linea("}");
        cerrar();
        return null;
    }

    @Override
    public String visitRetornarStmt(HestiaParser.RetornarStmtContext ctx) {
        linea(ctx.expresion() == null ? "return null;" : "return " + visit(ctx.expresion()) + ";");
        return null;
    }

    @Override
    public String visitExpresionStmt(HestiaParser.ExpresionStmtContext ctx) {
        String e = visit(ctx.expresion());
        boolean esLlamada = ctx.expresion() instanceof HestiaParser.LlamadaMetodoContext
                || ctx.expresion() instanceof HestiaParser.LlamadaFuncionContext;
        linea(esLlamada ? e + ";" : "Hestia.ignorar(" + e + ");");
        return null;
    }

    private void bloque(List<HestiaParser.SentenciaContext> sentencias) {
        abrir();
        ind++;
        emitir(sentencias);
        ind--;
        cerrar();
    }

    // ------------------------------------------------------------------
    // Expresiones (retornan el código Java de la expresión)
    // ------------------------------------------------------------------

    @Override
    public String visitParentesis(HestiaParser.ParentesisContext ctx) {
        return visit(ctx.expresion()); // los operadores ya parentizan su resultado
    }

    @Override
    public String visitNegacionLogica(HestiaParser.NegacionLogicaContext ctx) {
        return "(!" + operandoBool(ctx.expresion()) + ")";
    }

    @Override
    public String visitNegacionAritmetica(HestiaParser.NegacionAritmeticaContext ctx) {
        String e = visit(ctx.expresion());
        return tipoDe(ctx.expresion()).esNumerico() ? "(-" + e + ")" : "Hestia.neg(" + e + ")";
    }

    @Override
    public String visitMultDiv(HestiaParser.MultDivContext ctx) {
        return aritmetica(ctx.op, ctx.expresion(0), ctx.expresion(1));
    }

    @Override
    public String visitSumaResta(HestiaParser.SumaRestaContext ctx) {
        return aritmetica(ctx.op, ctx.expresion(0), ctx.expresion(1));
    }

    private String aritmetica(Token op, HestiaParser.ExpresionContext a, HestiaParser.ExpresionContext b) {
        String l = visit(a);
        String r = visit(b);
        Tipo ta = tipoDe(a);
        Tipo tb = tipoDe(b);
        String o = op.getText();
        if (ta.esNumerico() && tb.esNumerico()) return "(" + l + " " + o + " " + r + ")";
        if (ta == Tipo.CADENA && tb == Tipo.CADENA && o.equals("+")) return "(" + l + " + " + r + ")";
        String f;
        switch (o) {
            case "+": f = "add"; break;
            case "-": f = "sub"; break;
            case "*": f = "mul"; break;
            case "/": f = "div"; break;
            default:  f = "mod"; break;
        }
        return "Hestia." + f + "(" + l + ", " + r + ")";
    }

    @Override
    public String visitComparacionRelacional(HestiaParser.ComparacionRelacionalContext ctx) {
        String l = visit(ctx.expresion(0));
        String r = visit(ctx.expresion(1));
        Tipo ta = tipoDe(ctx.expresion(0));
        Tipo tb = tipoDe(ctx.expresion(1));
        String o = ctx.op.getText();
        if (ta.esNumerico() && tb.esNumerico()) return "(" + l + " " + o + " " + r + ")";
        if (ta == Tipo.HORA && tb == Tipo.HORA) return "(" + l + ".compareTo(" + r + ") " + o + " 0)";
        return "(Hestia.cmp(" + l + ", " + r + ") " + o + " 0)";
    }

    @Override
    public String visitComparacionIgualdad(HestiaParser.ComparacionIgualdadContext ctx) {
        String l = visit(ctx.expresion(0));
        String r = visit(ctx.expresion(1));
        Tipo ta = tipoDe(ctx.expresion(0));
        Tipo tb = tipoDe(ctx.expresion(1));
        boolean distinto = ctx.op.getText().equals("!=");
        if ((ta.esNumerico() && tb.esNumerico()) || (ta == Tipo.BOOLEANO && tb == Tipo.BOOLEANO)) {
            return "(" + l + (distinto ? " != " : " == ") + r + ")";
        }
        String igual;
        if (ta == tb && (ta == Tipo.CADENA || ta == Tipo.HORA || ta == Tipo.LISTA || ta == Tipo.DISPOSITIVO)) {
            igual = "Objects.equals(" + l + ", " + r + ")";
        } else {
            igual = "Hestia.eq(" + l + ", " + r + ")";
        }
        return distinto ? "(!" + igual + ")" : igual;
    }

    @Override
    public String visitLogicoY(HestiaParser.LogicoYContext ctx) {
        return "(" + operandoBool(ctx.expresion(0)) + " && " + operandoBool(ctx.expresion(1)) + ")";
    }

    @Override
    public String visitLogicoO(HestiaParser.LogicoOContext ctx) {
        return "(" + operandoBool(ctx.expresion(0)) + " || " + operandoBool(ctx.expresion(1)) + ")";
    }

    @Override
    public String visitListaExpr(HestiaParser.ListaExprContext ctx) {
        StringBuilder s = new StringBuilder("Hestia.lista(");
        for (int i = 0; i < ctx.expresion().size(); i++) {
            if (i > 0) s.append(", ");
            s.append(visit(ctx.expresion(i)));
        }
        return s.append(")").toString();
    }

    @Override
    public String visitLlamadaMetodo(HestiaParser.LlamadaMetodoContext ctx) {
        Var obj = buscar(ctx.IDENTIFIER(0).getText());
        String receptor = obj.tipo == Tipo.DISPOSITIVO ? obj.java : "Hestia.disp(" + obj.java + ")";
        String args = argumentos(ctx.argumentos());
        return receptor + ".ejecutar(" + literal(ctx.IDENTIFIER(1).getText())
                + (args.isEmpty() ? "" : ", " + args) + ")";
    }

    @Override
    public String visitLlamadaFuncion(HestiaParser.LlamadaFuncionContext ctx) {
        return funciones.get(ctx.IDENTIFIER().getText()).java + "(" + argumentos(ctx.argumentos()) + ")";
    }

    private String argumentos(HestiaParser.ArgumentosContext args) {
        if (args == null) return "";
        StringBuilder s = new StringBuilder();
        for (int i = 0; i < args.expresion().size(); i++) {
            if (i > 0) s.append(", ");
            s.append(visit(args.expresion(i)));
        }
        return s.toString();
    }

    @Override
    public String visitIdentificadorExpr(HestiaParser.IdentificadorExprContext ctx) {
        Var v = buscar(ctx.IDENTIFIER().getText());
        // Una función usada como valor no tiene equivalente directo: queda como null.
        return v == null ? "null" : v.java;
    }

    @Override public String visitEnteroExpr(HestiaParser.EnteroExprContext ctx)       { return ctx.getText(); }
    @Override public String visitFlotanteExpr(HestiaParser.FlotanteExprContext ctx)   { return ctx.getText(); }
    @Override public String visitCadenaExpr(HestiaParser.CadenaExprContext ctx)       { return literalCadena(ctx.getText()); }
    @Override public String visitVerdaderoExpr(HestiaParser.VerdaderoExprContext ctx) { return "true"; }
    @Override public String visitFalsoExpr(HestiaParser.FalsoExprContext ctx)         { return "false"; }
    @Override public String visitNuloExpr(HestiaParser.NuloExprContext ctx)           { return "null"; }

    @Override
    public String visitHoraExpr(HestiaParser.HoraExprContext ctx) {
        String[] p = ctx.getText().split(":");
        return "LocalTime.of(" + Integer.parseInt(p[0]) + ", " + Integer.parseInt(p[1]) + ")";
    }

    @Override public String visitHoraSensorExpr(HestiaParser.HoraSensorExprContext ctx)               { return "Sensores.hora()"; }
    @Override public String visitTemperaturaSensorExpr(HestiaParser.TemperaturaSensorExprContext ctx) { return "Sensores.temperatura()"; }
    @Override public String visitEstadoSensorExpr(HestiaParser.EstadoSensorExprContext ctx)           { return "Sensores.estado()"; }

    // ------------------------------------------------------------------
    // Utilidades
    // ------------------------------------------------------------------

    private Tipo tipoDe(ParseTree e) {
        Tipo t = tipos.get(e);
        return t == null ? Tipo.DESCONOCIDO : t;
    }

    /** Operando booleano dentro de && || !: si no es BOOLEANO seguro, se verifica en ejecución. */
    private String operandoBool(HestiaParser.ExpresionContext e) {
        String g = visit(e);
        return tipoDe(e) == Tipo.BOOLEANO ? g : "Hestia.bool(" + g + ")";
    }

    /** Condición completa de if/while/cuando (se le quitan los paréntesis exteriores). */
    private String condicion(HestiaParser.ExpresionContext e) {
        String g = visit(e);
        return tipoDe(e) == Tipo.BOOLEANO ? quitarExteriores(g) : "Hestia.bool(" + g + ")";
    }

    private static String quitarExteriores(String s) {
        if (s.length() < 2 || s.charAt(0) != '(' || s.charAt(s.length() - 1) != ')') return s;
        int prof = 0;
        boolean enCadena = false;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (enCadena) {
                if (c == '\\') i++;
                else if (c == '"') enCadena = false;
            } else if (c == '"') {
                enCadena = true;
            } else if (c == '(') {
                prof++;
            } else if (c == ')') {
                prof--;
                if (prof == 0 && i < s.length() - 1) return s; // el primer '(' se cierra antes del final
            }
        }
        return s.substring(1, s.length() - 1);
    }

    /** Si se asigna un valor de tipo desconocido a algo de tipo concreto, se convierte en ejecución. */
    private String convertir(String expr, Tipo valor, Tipo destino) {
        if (destino == Tipo.DESCONOCIDO || destino == Tipo.NULO || destino == Tipo.ERROR) return expr;
        if (valor != Tipo.DESCONOCIDO && valor != Tipo.NULO) return expr;
        switch (destino) {
            case ENTERO:      return "Hestia.aInt(" + expr + ")";
            case FLOTANTE:    return "Hestia.aDouble(" + expr + ")";
            case BOOLEANO:    return "Hestia.bool(" + expr + ")";
            case CADENA:      return "Hestia.aCadena(" + expr + ")";
            case HORA:        return "Hestia.aHora(" + expr + ")";
            case LISTA:       return "Hestia.aLista(" + expr + ")";
            case DISPOSITIVO: return "Hestia.disp(" + expr + ")";
            default:          return expr;
        }
    }

    private static String javaTipo(Tipo t) {
        switch (t) {
            case ENTERO:      return "int";
            case FLOTANTE:    return "double";
            case HORA:        return "LocalTime";
            case CADENA:      return "String";
            case BOOLEANO:    return "boolean";
            case LISTA:       return "List<Object>";
            case DISPOSITIVO: return "Dispositivo";
            default:          return "Object";
        }
    }

    private void linea(String texto) {
        for (int i = 0; i < ind; i++) sb.append("    ");
        sb.append(texto).append("\n");
    }

    private void abrir() { ambitos.push(new HashMap<String, Var>()); }

    private void cerrar() { ambitos.pop(); }

    private Var buscar(String nombre) {
        for (Map<String, Var> a : ambitos) {
            Var v = a.get(nombre);
            if (v != null) return v;
        }
        return null;
    }

    /**
     * Java no deja que una variable local oculte a otra local de un bloque exterior,
     * pero Hestia sí. Por eso cada local recibe un nombre único dentro de su método
     * (a, a_1, a_2...) y el ámbito recuerda a cuál se refiere cada nombre de Hestia.
     */
    private Var declararLocal(String nombre, Tipo tipo) {
        String base = mangle(nombre);
        String j = base;
        int i = 1;
        while (locales.contains(j) || globales.contains(j)) j = base + "_" + (i++);
        locales.add(j);
        Var v = new Var(j, tipo);
        ambitos.peek().put(nombre, v);
        return v;
    }

    private String metodoUnico(String base) {
        String m = base;
        while (metodos.contains(m)) m = m + "_";
        metodos.add(m);
        return m;
    }

    private static String mangle(String nombre) {
        return RESERVADAS.contains(nombre) ? nombre + "_" : nombre;
    }

    /** Literal Java de una cadena cualquiera (nombres, tipos...). */
    private static String literal(String s) {
        return "\"" + s.replace("\\", "\\\\").replace("\"", "\\\"") + "\"";
    }

    /** Convierte el token STRING de Hestia (con sus comillas y escapes) en literal Java válido. */
    private static String literalCadena(String token) {
        String in = token.substring(1, token.length() - 1);
        StringBuilder r = new StringBuilder("\"");
        for (int i = 0; i < in.length(); i++) {
            char c = in.charAt(i);
            if (c == '\\' && i + 1 < in.length()) {
                char n = in.charAt(++i);
                if ("ntrbf\"'\\".indexOf(n) >= 0) r.append('\\').append(n);
                else if (n == '\n') r.append("\\n");
                else if (n == '\r') r.append("\\r");
                else r.append("\\\\").append(n); // escape que Java no conoce: se conserva tal cual
            } else {
                r.append(c);
            }
        }
        return r.append('"').toString();
    }
}
