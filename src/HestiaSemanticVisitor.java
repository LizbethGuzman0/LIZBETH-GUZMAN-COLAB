import org.antlr.v4.runtime.ParserRuleContext;
import org.antlr.v4.runtime.Token;
import org.antlr.v4.runtime.tree.ParseTree;
import org.antlr.v4.runtime.tree.ParseTreeProperty;
import org.antlr.v4.runtime.tree.TerminalNode;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/*
 * HestiaSemanticVisitor — Analizador semántico de Hestia.
 *
 * Recorre el árbol sintáctico que ya construyó el parser. Cada método
 * visitX es la ACCIÓN SEMÁNTICA de la producción X (equivalente a la
 * acción entre llaves de un esquema de traducción dirigida por la
 * sintaxis), y lo que retorna es el ATRIBUTO SINTETIZADO del nodo:
 * el Tipo de la expresión. La tabla de símbolos con ámbitos hace de
 * contexto heredado (lo que se "pasa hacia abajo").
 *
 * Funciona en DOS PASADAS:
 *   1) Registra dispositivos y funciones en el ámbito global, para que
 *      una regla pueda llamar a una función declarada más abajo.
 *   2) Recorre todo y verifica.
 *
 * Verificaciones:
 *   1. Variable, dispositivo o función no declarados.
 *   2. Redeclaración en el mismo ámbito (la local SÍ oculta a la global).
 *   3. Tipos compatibles en operadores.
 *   4. Condiciones de 'si', 'mientras' y 'cuando' deben ser BOOLEANO.
 *   5. Llamada a función: existe y tiene el número correcto de argumentos.
 *   6. Acción válida para el tipo de dispositivo (según CatalogoDispositivos).
 *   7. 'para x en expr': expr debe ser una LISTA.
 *   8. 'retornar' solo dentro de una función.
 *
 * Los errores NO detienen el análisis: se acumulan y se reportan todos.
 */
public class HestiaSemanticVisitor extends HestiaParserBaseVisitor<Tipo> {

    private static final class ErrorSemantico {
        final int linea;
        final int columna;
        final String mensaje;

        ErrorSemantico(int linea, int columna, String mensaje) {
            this.linea = linea;
            this.columna = columna;
            this.mensaje = mensaje;
        }

        @Override
        public String toString() {
            return String.format("Línea %d, Columna %d: %s", linea, columna, mensaje);
        }
    }

    private final TablaSimbolos tabla = new TablaSimbolos();
    private final List<ErrorSemantico> errores = new ArrayList<>();
    private boolean enFuncion = false;
    private final java.util.Map<String, Integer> reglas = new java.util.HashMap<>();
    private final java.util.Map<String, Integer> modos = new java.util.HashMap<>();

    /** Reglas y modos tienen su propio espacio de nombres: no pueden repetirse entre sí. */
    private void registrarUnico(java.util.Map<String, Integer> usados, String clase, Token nombre) {
        Integer previa = usados.get(nombre.getText());
        if (previa != null) {
            error(nombre, ("regla".equals(clase) ? "La regla" : "El modo") + " '" + nombre.getText() + "' ya fue "
                    + ("regla".equals(clase) ? "declarada" : "declarado") + " (línea " + previa + ").");
        } else {
            usados.put(nombre.getText(), nombre.getLine());
        }
    }

    // Árbol ANOTADO: el Tipo de cada nodo de expresión. El generador Java lo lee
    // para elegir, por ejemplo, '==' o '.equals', o un operador nativo o un ayudante.
    private final ParseTreeProperty<Tipo> tipos = new ParseTreeProperty<>();

    public ParseTreeProperty<Tipo> getTipos() { return tipos; }

    @Override
    public Tipo visit(ParseTree tree) {
        Tipo t = super.visit(tree);
        if (tree instanceof HestiaParser.ExpresionContext && t != null) tipos.put(tree, t);
        return t;
    }

    /** Todos los errores encontrados, ordenados por línea y columna. */
    public List<String> getErrores() {
        List<ErrorSemantico> ordenados = new ArrayList<>(errores);
        ordenados.sort(Comparator.comparingInt((ErrorSemantico e) -> e.linea)
                .thenComparingInt(e -> e.columna));
        List<String> texto = new ArrayList<>();
        for (ErrorSemantico e : ordenados) texto.add(e.toString());
        return texto;
    }

    // ------------------------------------------------------------------
    // Utilidades
    // ------------------------------------------------------------------

    private void error(Token t, String mensaje) {
        // ANTLR cuenta columnas desde 0; el proyecto las muestra desde 1.
        errores.add(new ErrorSemantico(t.getLine(), t.getCharPositionInLine() + 1, mensaje));
    }

    private void error(ParserRuleContext ctx, String mensaje) {
        error(ctx.getStart(), mensaje);
    }

    private void declarar(Simbolo s, Token donde) {
        if (!tabla.declarar(s)) {
            Simbolo previo = tabla.buscarEnAmbitoActual(s.nombre);
            error(donde, "'" + s.nombre + "' ya fue declarado en este ámbito (línea "
                    + previo.linea + ").");
        }
    }

    private static boolean indeterminado(Tipo t) {
        return t == Tipo.ERROR || t == Tipo.DESCONOCIDO;
    }

    private void exigirBooleano(Tipo t, ParserRuleContext expresion, String construccion) {
        if (t == Tipo.BOOLEANO || indeterminado(t)) return;
        error(expresion, "La condición de '" + construccion
                + "' debe ser BOOLEANO, pero es " + t + ".");
    }

    private void visitarSentencias(List<HestiaParser.SentenciaContext> sentencias) {
        for (HestiaParser.SentenciaContext s : sentencias) visit(s);
    }

    private void visitarArgumentos(HestiaParser.ArgumentosContext args) {
        if (args == null) return;
        for (HestiaParser.ExpresionContext e : args.expresion()) visit(e);
    }

    private static int contarArgumentos(HestiaParser.ArgumentosContext args) {
        return args == null ? 0 : args.expresion().size();
    }

    // ------------------------------------------------------------------
    // Programa y declaraciones de nivel superior
    // ------------------------------------------------------------------

    @Override
    public Tipo visitPrograma(HestiaParser.ProgramaContext ctx) {
        // Pasada 1: dispositivos y funciones, para poder usarlos antes de su declaración.
        for (HestiaParser.DeclaracionContext d : ctx.declaracion()) {
            if (d.dispositivoDecl() != null) {
                TerminalNode nombre = d.dispositivoDecl().IDENTIFIER(0);
                TerminalNode tipoDisp = d.dispositivoDecl().IDENTIFIER(1);
                Simbolo disp = new Simbolo(nombre.getText(), Simbolo.Categoria.DISPOSITIVO,
                        Tipo.DISPOSITIVO, nombre.getSymbol().getLine());
                disp.tipoDispositivo = tipoDisp.getText();
                declarar(disp, nombre.getSymbol());
                if (!CatalogoDispositivos.esTipoConocido(tipoDisp.getText())) {
                    error(tipoDisp.getSymbol(), "Tipo de dispositivo '" + tipoDisp.getText()
                            + "' desconocido. Tipos válidos: " + CatalogoDispositivos.tipos() + ".");
                }
            } else if (d.reglaDecl() != null) {
                registrarUnico(reglas, "regla", d.reglaDecl().IDENTIFIER().getSymbol());
            } else if (d.modoDecl() != null) {
                registrarUnico(modos, "modo", d.modoDecl().IDENTIFIER().getSymbol());
            } else if (d.funcionDecl() != null) {
                HestiaParser.FuncionDeclContext f = d.funcionDecl();
                TerminalNode nombre = f.IDENTIFIER();
                int numParametros = f.parametros() == null ? 0 : f.parametros().IDENTIFIER().size();
                declarar(new Simbolo(nombre.getText(), Simbolo.Categoria.FUNCION,
                        Tipo.DESCONOCIDO, nombre.getSymbol().getLine(), numParametros),
                        nombre.getSymbol());
            }
        }
        // Pasada 2: verificación completa, en el orden del archivo.
        for (HestiaParser.DeclaracionContext d : ctx.declaracion()) visit(d);
        return null;
    }

    @Override
    public Tipo visitDispositivoDecl(HestiaParser.DispositivoDeclContext ctx) {
        return null; // ya registrado en la pasada 1
    }

    @Override
    public Tipo visitReglaDecl(HestiaParser.ReglaDeclContext ctx) {
        tabla.abrirAmbito();
        exigirBooleano(visit(ctx.expresion()), ctx.expresion(), "cuando");
        visitarSentencias(ctx.sentencia());
        tabla.cerrarAmbito();
        return null;
    }

    @Override
    public Tipo visitModoDecl(HestiaParser.ModoDeclContext ctx) {
        tabla.abrirAmbito();
        visitarSentencias(ctx.sentencia());
        tabla.cerrarAmbito();
        return null;
    }

    @Override
    public Tipo visitFuncionDecl(HestiaParser.FuncionDeclContext ctx) {
        tabla.abrirAmbito();
        if (ctx.parametros() != null) {
            for (TerminalNode p : ctx.parametros().IDENTIFIER()) {
                declarar(new Simbolo(p.getText(), Simbolo.Categoria.PARAMETRO,
                        Tipo.DESCONOCIDO, p.getSymbol().getLine()), p.getSymbol());
            }
        }
        boolean antes = enFuncion;
        enFuncion = true;
        visitarSentencias(ctx.sentencia());
        enFuncion = antes;
        tabla.cerrarAmbito();
        return null;
    }

    // ------------------------------------------------------------------
    // Sentencias
    // ------------------------------------------------------------------

    @Override
    public Tipo visitVarDecl(HestiaParser.VarDeclContext ctx) {
        // Primero la expresión: así 'var x = x + 1;' no ve a la 'x' que se está declarando.
        Tipo valor = visit(ctx.expresion());
        TerminalNode nombre = ctx.IDENTIFIER();
        declarar(new Simbolo(nombre.getText(), Simbolo.Categoria.VARIABLE,
                Tipo.inferirParaVar(valor), nombre.getSymbol().getLine()), nombre.getSymbol());
        return null;
    }

    @Override
    public Tipo visitAsignacion(HestiaParser.AsignacionContext ctx) {
        Tipo valor = visit(ctx.expresion());
        Token t = ctx.IDENTIFIER().getSymbol();
        Simbolo s = tabla.buscar(t.getText());
        if (s == null) {
            error(t, "Variable '" + t.getText() + "' no declarada.");
        } else if (s.categoria == Simbolo.Categoria.DISPOSITIVO
                || s.categoria == Simbolo.Categoria.FUNCION) {
            error(t, "'" + s.nombre + "' es un " + (s.categoria == Simbolo.Categoria.FUNCION
                    ? "función" : "dispositivo") + " y no se le puede asignar un valor.");
        } else if (!Tipo.asignable(s.tipo, valor)) {
            error(t, "No se puede asignar un valor de tipo " + valor + " a '" + s.nombre
                    + "' (tipo " + s.tipo + ").");
        }
        return null;
    }

    @Override
    public Tipo visitSiStmt(HestiaParser.SiStmtContext ctx) {
        exigirBooleano(visit(ctx.expresion()), ctx.expresion(), "si");
        // La rama 'entonces' y la rama 'sino' tienen cada una su propio ámbito.
        for (ParseTree hijo : ctx.children) {
            if (hijo instanceof TerminalNode) {
                int tipoToken = ((TerminalNode) hijo).getSymbol().getType();
                if (tipoToken == HestiaParser.ENTONCES) {
                    tabla.abrirAmbito();
                } else if (tipoToken == HestiaParser.SINO) {
                    tabla.cerrarAmbito();
                    tabla.abrirAmbito();
                } else if (tipoToken == HestiaParser.FIN) {
                    tabla.cerrarAmbito();
                }
            } else if (hijo instanceof HestiaParser.SentenciaContext) {
                visit(hijo);
            }
        }
        return null;
    }

    @Override
    public Tipo visitMientrasStmt(HestiaParser.MientrasStmtContext ctx) {
        exigirBooleano(visit(ctx.expresion()), ctx.expresion(), "mientras");
        tabla.abrirAmbito();
        visitarSentencias(ctx.sentencia());
        tabla.cerrarAmbito();
        return null;
    }

    @Override
    public Tipo visitParaStmt(HestiaParser.ParaStmtContext ctx) {
        Tipo coleccion = visit(ctx.expresion());
        if (coleccion != Tipo.LISTA && !indeterminado(coleccion)) {
            error(ctx.expresion(), "'para' necesita recorrer una LISTA, pero la expresión es "
                    + coleccion + ".");
        }
        tabla.abrirAmbito();
        TerminalNode variable = ctx.IDENTIFIER();
        declarar(new Simbolo(variable.getText(), Simbolo.Categoria.VARIABLE,
                Tipo.DESCONOCIDO, variable.getSymbol().getLine()), variable.getSymbol());
        visitarSentencias(ctx.sentencia());
        tabla.cerrarAmbito();
        return null;
    }

    @Override
    public Tipo visitRetornarStmt(HestiaParser.RetornarStmtContext ctx) {
        if (!enFuncion) {
            error(ctx.RETORNAR().getSymbol(), "'retornar' solo puede usarse dentro de una función.");
        }
        if (ctx.expresion() != null) visit(ctx.expresion());
        return null;
    }

    @Override
    public Tipo visitExpresionStmt(HestiaParser.ExpresionStmtContext ctx) {
        visit(ctx.expresion());
        return null;
    }

    // ------------------------------------------------------------------
    // Expresiones: cada método retorna el Tipo del nodo (atributo sintetizado)
    // ------------------------------------------------------------------

    @Override
    public Tipo visitParentesis(HestiaParser.ParentesisContext ctx) {
        return visit(ctx.expresion());
    }

    @Override
    public Tipo visitNegacionLogica(HestiaParser.NegacionLogicaContext ctx) {
        Tipo t = visit(ctx.expresion());
        if (t != Tipo.BOOLEANO && !indeterminado(t)) {
            error(ctx, "El operador '!' necesita un operando BOOLEANO, pero recibió " + t + ".");
        }
        return Tipo.BOOLEANO; // el resultado siempre es BOOLEANO: no propagamos el error
    }

    @Override
    public Tipo visitNegacionAritmetica(HestiaParser.NegacionAritmeticaContext ctx) {
        Tipo t = visit(ctx.expresion());
        if (t == Tipo.ERROR) return Tipo.ERROR;
        if (t == Tipo.DESCONOCIDO || t.esNumerico()) return t;
        error(ctx, "El operador '-' necesita un operando numérico, pero recibió " + t + ".");
        return Tipo.ERROR;
    }

    @Override
    public Tipo visitMultDiv(HestiaParser.MultDivContext ctx) {
        return aritmetico(ctx.op, visit(ctx.expresion(0)), visit(ctx.expresion(1)));
    }

    @Override
    public Tipo visitSumaResta(HestiaParser.SumaRestaContext ctx) {
        Tipo a = visit(ctx.expresion(0));
        Tipo b = visit(ctx.expresion(1));
        // '+' también concatena cadenas.
        if (ctx.op.getType() == HestiaParser.SUMA) {
            if (a == Tipo.CADENA && b == Tipo.CADENA) return Tipo.CADENA;
            // Un operando sin tipo conocido puede ser cadena: se decide en ejecución.
            if ((a == Tipo.CADENA && b == Tipo.DESCONOCIDO) || (a == Tipo.DESCONOCIDO && b == Tipo.CADENA)) {
                return Tipo.DESCONOCIDO;
            }
        }
        return aritmetico(ctx.op, a, b);
    }

    /** Aritmética: ENTERO con ENTERO da ENTERO; si interviene un FLOTANTE, FLOTANTE (coerción). */
    private Tipo aritmetico(Token op, Tipo a, Tipo b) {
        if (a == Tipo.ERROR || b == Tipo.ERROR) return Tipo.ERROR;
        boolean aOk = a.esNumerico() || a == Tipo.DESCONOCIDO;
        boolean bOk = b.esNumerico() || b == Tipo.DESCONOCIDO;
        if (!aOk || !bOk) {
            error(op, "El operador '" + op.getText() + "' no se puede aplicar a tipos "
                    + a + " y " + b + ".");
            return Tipo.ERROR;
        }
        if (a == Tipo.DESCONOCIDO || b == Tipo.DESCONOCIDO) return Tipo.DESCONOCIDO;
        return (a == Tipo.ENTERO && b == Tipo.ENTERO) ? Tipo.ENTERO : Tipo.FLOTANTE;
    }

    private static boolean ordenable(Tipo t) {
        return t.esNumerico() || t == Tipo.HORA || indeterminado(t);
    }

    @Override
    public Tipo visitComparacionRelacional(HestiaParser.ComparacionRelacionalContext ctx) {
        Tipo a = visit(ctx.expresion(0));
        Tipo b = visit(ctx.expresion(1));
        if (a != Tipo.ERROR && b != Tipo.ERROR) {
            boolean ok = ordenable(a) && ordenable(b);
            if (ok && !indeterminado(a) && !indeterminado(b)) {
                ok = (a.esNumerico() && b.esNumerico()) || (a == Tipo.HORA && b == Tipo.HORA);
            }
            if (!ok) {
                error(ctx.op, "El operador '" + ctx.op.getText() + "' no se puede aplicar a tipos "
                        + a + " y " + b + ".");
            }
        }
        return Tipo.BOOLEANO;
    }

    @Override
    public Tipo visitComparacionIgualdad(HestiaParser.ComparacionIgualdadContext ctx) {
        Tipo a = visit(ctx.expresion(0));
        Tipo b = visit(ctx.expresion(1));
        boolean libre = indeterminado(a) || indeterminado(b) || a == Tipo.NULO || b == Tipo.NULO;
        if (!libre && !(a == b || (a.esNumerico() && b.esNumerico()))) {
            error(ctx.op, "El operador '" + ctx.op.getText() + "' no se puede aplicar a tipos "
                    + a + " y " + b + ".");
        }
        return Tipo.BOOLEANO;
    }

    @Override
    public Tipo visitLogicoY(HestiaParser.LogicoYContext ctx) {
        return logico("&&", ctx, visit(ctx.expresion(0)), visit(ctx.expresion(1)));
    }

    @Override
    public Tipo visitLogicoO(HestiaParser.LogicoOContext ctx) {
        return logico("||", ctx, visit(ctx.expresion(0)), visit(ctx.expresion(1)));
    }

    private Tipo logico(String op, ParserRuleContext ctx, Tipo a, Tipo b) {
        boolean aOk = a == Tipo.BOOLEANO || indeterminado(a);
        boolean bOk = b == Tipo.BOOLEANO || indeterminado(b);
        if (!aOk || !bOk) {
            error(ctx, "El operador '" + op + "' necesita operandos BOOLEANO, pero recibió "
                    + a + " y " + b + ".");
        }
        return Tipo.BOOLEANO;
    }

    @Override
    public Tipo visitListaExpr(HestiaParser.ListaExprContext ctx) {
        for (HestiaParser.ExpresionContext e : ctx.expresion()) visit(e);
        return Tipo.LISTA;
    }

    @Override
    public Tipo visitLlamadaMetodo(HestiaParser.LlamadaMetodoContext ctx) {
        visitarArgumentos(ctx.argumentos());
        Token objeto = ctx.IDENTIFIER(0).getSymbol();
        Simbolo s = tabla.buscar(objeto.getText());
        if (s == null) {
            error(objeto, "Dispositivo '" + objeto.getText() + "' no declarado.");
        } else if (s.categoria == Simbolo.Categoria.FUNCION
                || (s.categoria != Simbolo.Categoria.DISPOSITIVO
                    && !indeterminado(s.tipo) && s.tipo != Tipo.DISPOSITIVO)) {
            error(objeto, "'" + s.nombre + "' no es un dispositivo, no se le pueden pedir acciones.");
        } else if (s.categoria == Simbolo.Categoria.DISPOSITIVO
                && CatalogoDispositivos.esTipoConocido(s.tipoDispositivo)) {
            // Verificación 6: la acción debe existir para ese tipo de dispositivo.
            Token accion = ctx.IDENTIFIER(1).getSymbol();
            if (!CatalogoDispositivos.permite(s.tipoDispositivo, accion.getText())) {
                error(accion, "El dispositivo '" + s.nombre + "' (tipo " + s.tipoDispositivo
                        + ") no soporta la acción '" + accion.getText() + "'. Acciones válidas: "
                        + CatalogoDispositivos.acciones(s.tipoDispositivo) + ".");
            }
        }
        return Tipo.DESCONOCIDO; // no sabemos qué devuelve la acción del dispositivo
    }

    @Override
    public Tipo visitLlamadaFuncion(HestiaParser.LlamadaFuncionContext ctx) {
        visitarArgumentos(ctx.argumentos());
        Token nombre = ctx.IDENTIFIER().getSymbol();
        Simbolo s = tabla.buscar(nombre.getText());
        if (s == null) {
            error(nombre, "Función '" + nombre.getText() + "' no declarada.");
        } else if (s.categoria != Simbolo.Categoria.FUNCION) {
            error(nombre, "'" + s.nombre + "' no es una función.");
        } else {
            int recibidos = contarArgumentos(ctx.argumentos());
            if (recibidos != s.numParametros) {
                error(nombre, "La función '" + s.nombre + "' espera " + s.numParametros
                        + " argumento(s), pero recibió " + recibidos + ".");
            }
        }
        return Tipo.DESCONOCIDO; // los parámetros no tienen tipo, así que el retorno tampoco
    }

    @Override
    public Tipo visitIdentificadorExpr(HestiaParser.IdentificadorExprContext ctx) {
        Token t = ctx.IDENTIFIER().getSymbol();
        Simbolo s = tabla.buscar(t.getText());
        if (s == null) {
            error(t, "Variable '" + t.getText() + "' no declarada.");
            return Tipo.ERROR;
        }
        return s.tipo;
    }

    // Hojas: literales y sensores

    @Override public Tipo visitEnteroExpr(HestiaParser.EnteroExprContext ctx)       { return Tipo.ENTERO; }
    @Override public Tipo visitFlotanteExpr(HestiaParser.FlotanteExprContext ctx)   { return Tipo.FLOTANTE; }
    @Override public Tipo visitHoraExpr(HestiaParser.HoraExprContext ctx)           { return Tipo.HORA; }
    @Override public Tipo visitCadenaExpr(HestiaParser.CadenaExprContext ctx)       { return Tipo.CADENA; }
    @Override public Tipo visitVerdaderoExpr(HestiaParser.VerdaderoExprContext ctx) { return Tipo.BOOLEANO; }
    @Override public Tipo visitFalsoExpr(HestiaParser.FalsoExprContext ctx)         { return Tipo.BOOLEANO; }
    @Override public Tipo visitNuloExpr(HestiaParser.NuloExprContext ctx)           { return Tipo.NULO; }

    @Override public Tipo visitHoraSensorExpr(HestiaParser.HoraSensorExprContext ctx)               { return Tipo.HORA; }
    @Override public Tipo visitTemperaturaSensorExpr(HestiaParser.TemperaturaSensorExprContext ctx) { return Tipo.FLOTANTE; }
    @Override public Tipo visitEstadoSensorExpr(HestiaParser.EstadoSensorExprContext ctx)           { return Tipo.BOOLEANO; }
}
