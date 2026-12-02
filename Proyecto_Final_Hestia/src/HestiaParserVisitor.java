// Generated from HestiaParser.g4 by ANTLR 4.13.2
import org.antlr.v4.runtime.tree.ParseTreeVisitor;

/**
 * This interface defines a complete generic visitor for a parse tree produced
 * by {@link HestiaParser}.
 *
 * @param <T> The return type of the visit operation. Use {@link Void} for
 * operations with no return type.
 */
public interface HestiaParserVisitor<T> extends ParseTreeVisitor<T> {
	/**
	 * Visit a parse tree produced by {@link HestiaParser#programa}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitPrograma(HestiaParser.ProgramaContext ctx);
	/**
	 * Visit a parse tree produced by {@link HestiaParser#declaracion}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitDeclaracion(HestiaParser.DeclaracionContext ctx);
	/**
	 * Visit a parse tree produced by {@link HestiaParser#dispositivoDecl}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitDispositivoDecl(HestiaParser.DispositivoDeclContext ctx);
	/**
	 * Visit a parse tree produced by {@link HestiaParser#reglaDecl}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitReglaDecl(HestiaParser.ReglaDeclContext ctx);
	/**
	 * Visit a parse tree produced by {@link HestiaParser#modoDecl}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitModoDecl(HestiaParser.ModoDeclContext ctx);
	/**
	 * Visit a parse tree produced by {@link HestiaParser#funcionDecl}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitFuncionDecl(HestiaParser.FuncionDeclContext ctx);
	/**
	 * Visit a parse tree produced by {@link HestiaParser#parametros}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitParametros(HestiaParser.ParametrosContext ctx);
	/**
	 * Visit a parse tree produced by {@link HestiaParser#sentencia}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitSentencia(HestiaParser.SentenciaContext ctx);
	/**
	 * Visit a parse tree produced by {@link HestiaParser#varDecl}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitVarDecl(HestiaParser.VarDeclContext ctx);
	/**
	 * Visit a parse tree produced by {@link HestiaParser#asignacion}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitAsignacion(HestiaParser.AsignacionContext ctx);
	/**
	 * Visit a parse tree produced by {@link HestiaParser#siStmt}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitSiStmt(HestiaParser.SiStmtContext ctx);
	/**
	 * Visit a parse tree produced by {@link HestiaParser#mientrasStmt}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitMientrasStmt(HestiaParser.MientrasStmtContext ctx);
	/**
	 * Visit a parse tree produced by {@link HestiaParser#paraStmt}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitParaStmt(HestiaParser.ParaStmtContext ctx);
	/**
	 * Visit a parse tree produced by {@link HestiaParser#retornarStmt}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitRetornarStmt(HestiaParser.RetornarStmtContext ctx);
	/**
	 * Visit a parse tree produced by {@link HestiaParser#expresionStmt}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitExpresionStmt(HestiaParser.ExpresionStmtContext ctx);
	/**
	 * Visit a parse tree produced by the {@code llamadaMetodo}
	 * labeled alternative in {@link HestiaParser#expresion}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitLlamadaMetodo(HestiaParser.LlamadaMetodoContext ctx);
	/**
	 * Visit a parse tree produced by the {@code flotanteExpr}
	 * labeled alternative in {@link HestiaParser#expresion}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitFlotanteExpr(HestiaParser.FlotanteExprContext ctx);
	/**
	 * Visit a parse tree produced by the {@code horaExpr}
	 * labeled alternative in {@link HestiaParser#expresion}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitHoraExpr(HestiaParser.HoraExprContext ctx);
	/**
	 * Visit a parse tree produced by the {@code enteroExpr}
	 * labeled alternative in {@link HestiaParser#expresion}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitEnteroExpr(HestiaParser.EnteroExprContext ctx);
	/**
	 * Visit a parse tree produced by the {@code temperaturaSensorExpr}
	 * labeled alternative in {@link HestiaParser#expresion}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitTemperaturaSensorExpr(HestiaParser.TemperaturaSensorExprContext ctx);
	/**
	 * Visit a parse tree produced by the {@code listaExpr}
	 * labeled alternative in {@link HestiaParser#expresion}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitListaExpr(HestiaParser.ListaExprContext ctx);
	/**
	 * Visit a parse tree produced by the {@code identificadorExpr}
	 * labeled alternative in {@link HestiaParser#expresion}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitIdentificadorExpr(HestiaParser.IdentificadorExprContext ctx);
	/**
	 * Visit a parse tree produced by the {@code estadoSensorExpr}
	 * labeled alternative in {@link HestiaParser#expresion}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitEstadoSensorExpr(HestiaParser.EstadoSensorExprContext ctx);
	/**
	 * Visit a parse tree produced by the {@code cadenaExpr}
	 * labeled alternative in {@link HestiaParser#expresion}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCadenaExpr(HestiaParser.CadenaExprContext ctx);
	/**
	 * Visit a parse tree produced by the {@code logicoY}
	 * labeled alternative in {@link HestiaParser#expresion}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitLogicoY(HestiaParser.LogicoYContext ctx);
	/**
	 * Visit a parse tree produced by the {@code parentesis}
	 * labeled alternative in {@link HestiaParser#expresion}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitParentesis(HestiaParser.ParentesisContext ctx);
	/**
	 * Visit a parse tree produced by the {@code sumaResta}
	 * labeled alternative in {@link HestiaParser#expresion}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitSumaResta(HestiaParser.SumaRestaContext ctx);
	/**
	 * Visit a parse tree produced by the {@code llamadaFuncion}
	 * labeled alternative in {@link HestiaParser#expresion}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitLlamadaFuncion(HestiaParser.LlamadaFuncionContext ctx);
	/**
	 * Visit a parse tree produced by the {@code verdaderoExpr}
	 * labeled alternative in {@link HestiaParser#expresion}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitVerdaderoExpr(HestiaParser.VerdaderoExprContext ctx);
	/**
	 * Visit a parse tree produced by the {@code falsoExpr}
	 * labeled alternative in {@link HestiaParser#expresion}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitFalsoExpr(HestiaParser.FalsoExprContext ctx);
	/**
	 * Visit a parse tree produced by the {@code multDiv}
	 * labeled alternative in {@link HestiaParser#expresion}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitMultDiv(HestiaParser.MultDivContext ctx);
	/**
	 * Visit a parse tree produced by the {@code negacionAritmetica}
	 * labeled alternative in {@link HestiaParser#expresion}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitNegacionAritmetica(HestiaParser.NegacionAritmeticaContext ctx);
	/**
	 * Visit a parse tree produced by the {@code comparacionIgualdad}
	 * labeled alternative in {@link HestiaParser#expresion}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitComparacionIgualdad(HestiaParser.ComparacionIgualdadContext ctx);
	/**
	 * Visit a parse tree produced by the {@code horaSensorExpr}
	 * labeled alternative in {@link HestiaParser#expresion}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitHoraSensorExpr(HestiaParser.HoraSensorExprContext ctx);
	/**
	 * Visit a parse tree produced by the {@code logicoO}
	 * labeled alternative in {@link HestiaParser#expresion}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitLogicoO(HestiaParser.LogicoOContext ctx);
	/**
	 * Visit a parse tree produced by the {@code nuloExpr}
	 * labeled alternative in {@link HestiaParser#expresion}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitNuloExpr(HestiaParser.NuloExprContext ctx);
	/**
	 * Visit a parse tree produced by the {@code negacionLogica}
	 * labeled alternative in {@link HestiaParser#expresion}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitNegacionLogica(HestiaParser.NegacionLogicaContext ctx);
	/**
	 * Visit a parse tree produced by the {@code comparacionRelacional}
	 * labeled alternative in {@link HestiaParser#expresion}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitComparacionRelacional(HestiaParser.ComparacionRelacionalContext ctx);
	/**
	 * Visit a parse tree produced by {@link HestiaParser#argumentos}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitArgumentos(HestiaParser.ArgumentosContext ctx);
}