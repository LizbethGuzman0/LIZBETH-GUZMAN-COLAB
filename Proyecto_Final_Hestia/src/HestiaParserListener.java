// Generated from HestiaParser.g4 by ANTLR 4.13.2
import org.antlr.v4.runtime.tree.ParseTreeListener;

/**
 * This interface defines a complete listener for a parse tree produced by
 * {@link HestiaParser}.
 */
public interface HestiaParserListener extends ParseTreeListener {
	/**
	 * Enter a parse tree produced by {@link HestiaParser#programa}.
	 * @param ctx the parse tree
	 */
	void enterPrograma(HestiaParser.ProgramaContext ctx);
	/**
	 * Exit a parse tree produced by {@link HestiaParser#programa}.
	 * @param ctx the parse tree
	 */
	void exitPrograma(HestiaParser.ProgramaContext ctx);
	/**
	 * Enter a parse tree produced by {@link HestiaParser#declaracion}.
	 * @param ctx the parse tree
	 */
	void enterDeclaracion(HestiaParser.DeclaracionContext ctx);
	/**
	 * Exit a parse tree produced by {@link HestiaParser#declaracion}.
	 * @param ctx the parse tree
	 */
	void exitDeclaracion(HestiaParser.DeclaracionContext ctx);
	/**
	 * Enter a parse tree produced by {@link HestiaParser#dispositivoDecl}.
	 * @param ctx the parse tree
	 */
	void enterDispositivoDecl(HestiaParser.DispositivoDeclContext ctx);
	/**
	 * Exit a parse tree produced by {@link HestiaParser#dispositivoDecl}.
	 * @param ctx the parse tree
	 */
	void exitDispositivoDecl(HestiaParser.DispositivoDeclContext ctx);
	/**
	 * Enter a parse tree produced by {@link HestiaParser#reglaDecl}.
	 * @param ctx the parse tree
	 */
	void enterReglaDecl(HestiaParser.ReglaDeclContext ctx);
	/**
	 * Exit a parse tree produced by {@link HestiaParser#reglaDecl}.
	 * @param ctx the parse tree
	 */
	void exitReglaDecl(HestiaParser.ReglaDeclContext ctx);
	/**
	 * Enter a parse tree produced by {@link HestiaParser#modoDecl}.
	 * @param ctx the parse tree
	 */
	void enterModoDecl(HestiaParser.ModoDeclContext ctx);
	/**
	 * Exit a parse tree produced by {@link HestiaParser#modoDecl}.
	 * @param ctx the parse tree
	 */
	void exitModoDecl(HestiaParser.ModoDeclContext ctx);
	/**
	 * Enter a parse tree produced by {@link HestiaParser#funcionDecl}.
	 * @param ctx the parse tree
	 */
	void enterFuncionDecl(HestiaParser.FuncionDeclContext ctx);
	/**
	 * Exit a parse tree produced by {@link HestiaParser#funcionDecl}.
	 * @param ctx the parse tree
	 */
	void exitFuncionDecl(HestiaParser.FuncionDeclContext ctx);
	/**
	 * Enter a parse tree produced by {@link HestiaParser#parametros}.
	 * @param ctx the parse tree
	 */
	void enterParametros(HestiaParser.ParametrosContext ctx);
	/**
	 * Exit a parse tree produced by {@link HestiaParser#parametros}.
	 * @param ctx the parse tree
	 */
	void exitParametros(HestiaParser.ParametrosContext ctx);
	/**
	 * Enter a parse tree produced by {@link HestiaParser#sentencia}.
	 * @param ctx the parse tree
	 */
	void enterSentencia(HestiaParser.SentenciaContext ctx);
	/**
	 * Exit a parse tree produced by {@link HestiaParser#sentencia}.
	 * @param ctx the parse tree
	 */
	void exitSentencia(HestiaParser.SentenciaContext ctx);
	/**
	 * Enter a parse tree produced by {@link HestiaParser#varDecl}.
	 * @param ctx the parse tree
	 */
	void enterVarDecl(HestiaParser.VarDeclContext ctx);
	/**
	 * Exit a parse tree produced by {@link HestiaParser#varDecl}.
	 * @param ctx the parse tree
	 */
	void exitVarDecl(HestiaParser.VarDeclContext ctx);
	/**
	 * Enter a parse tree produced by {@link HestiaParser#asignacion}.
	 * @param ctx the parse tree
	 */
	void enterAsignacion(HestiaParser.AsignacionContext ctx);
	/**
	 * Exit a parse tree produced by {@link HestiaParser#asignacion}.
	 * @param ctx the parse tree
	 */
	void exitAsignacion(HestiaParser.AsignacionContext ctx);
	/**
	 * Enter a parse tree produced by {@link HestiaParser#siStmt}.
	 * @param ctx the parse tree
	 */
	void enterSiStmt(HestiaParser.SiStmtContext ctx);
	/**
	 * Exit a parse tree produced by {@link HestiaParser#siStmt}.
	 * @param ctx the parse tree
	 */
	void exitSiStmt(HestiaParser.SiStmtContext ctx);
	/**
	 * Enter a parse tree produced by {@link HestiaParser#mientrasStmt}.
	 * @param ctx the parse tree
	 */
	void enterMientrasStmt(HestiaParser.MientrasStmtContext ctx);
	/**
	 * Exit a parse tree produced by {@link HestiaParser#mientrasStmt}.
	 * @param ctx the parse tree
	 */
	void exitMientrasStmt(HestiaParser.MientrasStmtContext ctx);
	/**
	 * Enter a parse tree produced by {@link HestiaParser#paraStmt}.
	 * @param ctx the parse tree
	 */
	void enterParaStmt(HestiaParser.ParaStmtContext ctx);
	/**
	 * Exit a parse tree produced by {@link HestiaParser#paraStmt}.
	 * @param ctx the parse tree
	 */
	void exitParaStmt(HestiaParser.ParaStmtContext ctx);
	/**
	 * Enter a parse tree produced by {@link HestiaParser#retornarStmt}.
	 * @param ctx the parse tree
	 */
	void enterRetornarStmt(HestiaParser.RetornarStmtContext ctx);
	/**
	 * Exit a parse tree produced by {@link HestiaParser#retornarStmt}.
	 * @param ctx the parse tree
	 */
	void exitRetornarStmt(HestiaParser.RetornarStmtContext ctx);
	/**
	 * Enter a parse tree produced by {@link HestiaParser#expresionStmt}.
	 * @param ctx the parse tree
	 */
	void enterExpresionStmt(HestiaParser.ExpresionStmtContext ctx);
	/**
	 * Exit a parse tree produced by {@link HestiaParser#expresionStmt}.
	 * @param ctx the parse tree
	 */
	void exitExpresionStmt(HestiaParser.ExpresionStmtContext ctx);
	/**
	 * Enter a parse tree produced by the {@code llamadaMetodo}
	 * labeled alternative in {@link HestiaParser#expresion}.
	 * @param ctx the parse tree
	 */
	void enterLlamadaMetodo(HestiaParser.LlamadaMetodoContext ctx);
	/**
	 * Exit a parse tree produced by the {@code llamadaMetodo}
	 * labeled alternative in {@link HestiaParser#expresion}.
	 * @param ctx the parse tree
	 */
	void exitLlamadaMetodo(HestiaParser.LlamadaMetodoContext ctx);
	/**
	 * Enter a parse tree produced by the {@code flotanteExpr}
	 * labeled alternative in {@link HestiaParser#expresion}.
	 * @param ctx the parse tree
	 */
	void enterFlotanteExpr(HestiaParser.FlotanteExprContext ctx);
	/**
	 * Exit a parse tree produced by the {@code flotanteExpr}
	 * labeled alternative in {@link HestiaParser#expresion}.
	 * @param ctx the parse tree
	 */
	void exitFlotanteExpr(HestiaParser.FlotanteExprContext ctx);
	/**
	 * Enter a parse tree produced by the {@code horaExpr}
	 * labeled alternative in {@link HestiaParser#expresion}.
	 * @param ctx the parse tree
	 */
	void enterHoraExpr(HestiaParser.HoraExprContext ctx);
	/**
	 * Exit a parse tree produced by the {@code horaExpr}
	 * labeled alternative in {@link HestiaParser#expresion}.
	 * @param ctx the parse tree
	 */
	void exitHoraExpr(HestiaParser.HoraExprContext ctx);
	/**
	 * Enter a parse tree produced by the {@code enteroExpr}
	 * labeled alternative in {@link HestiaParser#expresion}.
	 * @param ctx the parse tree
	 */
	void enterEnteroExpr(HestiaParser.EnteroExprContext ctx);
	/**
	 * Exit a parse tree produced by the {@code enteroExpr}
	 * labeled alternative in {@link HestiaParser#expresion}.
	 * @param ctx the parse tree
	 */
	void exitEnteroExpr(HestiaParser.EnteroExprContext ctx);
	/**
	 * Enter a parse tree produced by the {@code temperaturaSensorExpr}
	 * labeled alternative in {@link HestiaParser#expresion}.
	 * @param ctx the parse tree
	 */
	void enterTemperaturaSensorExpr(HestiaParser.TemperaturaSensorExprContext ctx);
	/**
	 * Exit a parse tree produced by the {@code temperaturaSensorExpr}
	 * labeled alternative in {@link HestiaParser#expresion}.
	 * @param ctx the parse tree
	 */
	void exitTemperaturaSensorExpr(HestiaParser.TemperaturaSensorExprContext ctx);
	/**
	 * Enter a parse tree produced by the {@code listaExpr}
	 * labeled alternative in {@link HestiaParser#expresion}.
	 * @param ctx the parse tree
	 */
	void enterListaExpr(HestiaParser.ListaExprContext ctx);
	/**
	 * Exit a parse tree produced by the {@code listaExpr}
	 * labeled alternative in {@link HestiaParser#expresion}.
	 * @param ctx the parse tree
	 */
	void exitListaExpr(HestiaParser.ListaExprContext ctx);
	/**
	 * Enter a parse tree produced by the {@code identificadorExpr}
	 * labeled alternative in {@link HestiaParser#expresion}.
	 * @param ctx the parse tree
	 */
	void enterIdentificadorExpr(HestiaParser.IdentificadorExprContext ctx);
	/**
	 * Exit a parse tree produced by the {@code identificadorExpr}
	 * labeled alternative in {@link HestiaParser#expresion}.
	 * @param ctx the parse tree
	 */
	void exitIdentificadorExpr(HestiaParser.IdentificadorExprContext ctx);
	/**
	 * Enter a parse tree produced by the {@code estadoSensorExpr}
	 * labeled alternative in {@link HestiaParser#expresion}.
	 * @param ctx the parse tree
	 */
	void enterEstadoSensorExpr(HestiaParser.EstadoSensorExprContext ctx);
	/**
	 * Exit a parse tree produced by the {@code estadoSensorExpr}
	 * labeled alternative in {@link HestiaParser#expresion}.
	 * @param ctx the parse tree
	 */
	void exitEstadoSensorExpr(HestiaParser.EstadoSensorExprContext ctx);
	/**
	 * Enter a parse tree produced by the {@code cadenaExpr}
	 * labeled alternative in {@link HestiaParser#expresion}.
	 * @param ctx the parse tree
	 */
	void enterCadenaExpr(HestiaParser.CadenaExprContext ctx);
	/**
	 * Exit a parse tree produced by the {@code cadenaExpr}
	 * labeled alternative in {@link HestiaParser#expresion}.
	 * @param ctx the parse tree
	 */
	void exitCadenaExpr(HestiaParser.CadenaExprContext ctx);
	/**
	 * Enter a parse tree produced by the {@code logicoY}
	 * labeled alternative in {@link HestiaParser#expresion}.
	 * @param ctx the parse tree
	 */
	void enterLogicoY(HestiaParser.LogicoYContext ctx);
	/**
	 * Exit a parse tree produced by the {@code logicoY}
	 * labeled alternative in {@link HestiaParser#expresion}.
	 * @param ctx the parse tree
	 */
	void exitLogicoY(HestiaParser.LogicoYContext ctx);
	/**
	 * Enter a parse tree produced by the {@code parentesis}
	 * labeled alternative in {@link HestiaParser#expresion}.
	 * @param ctx the parse tree
	 */
	void enterParentesis(HestiaParser.ParentesisContext ctx);
	/**
	 * Exit a parse tree produced by the {@code parentesis}
	 * labeled alternative in {@link HestiaParser#expresion}.
	 * @param ctx the parse tree
	 */
	void exitParentesis(HestiaParser.ParentesisContext ctx);
	/**
	 * Enter a parse tree produced by the {@code sumaResta}
	 * labeled alternative in {@link HestiaParser#expresion}.
	 * @param ctx the parse tree
	 */
	void enterSumaResta(HestiaParser.SumaRestaContext ctx);
	/**
	 * Exit a parse tree produced by the {@code sumaResta}
	 * labeled alternative in {@link HestiaParser#expresion}.
	 * @param ctx the parse tree
	 */
	void exitSumaResta(HestiaParser.SumaRestaContext ctx);
	/**
	 * Enter a parse tree produced by the {@code llamadaFuncion}
	 * labeled alternative in {@link HestiaParser#expresion}.
	 * @param ctx the parse tree
	 */
	void enterLlamadaFuncion(HestiaParser.LlamadaFuncionContext ctx);
	/**
	 * Exit a parse tree produced by the {@code llamadaFuncion}
	 * labeled alternative in {@link HestiaParser#expresion}.
	 * @param ctx the parse tree
	 */
	void exitLlamadaFuncion(HestiaParser.LlamadaFuncionContext ctx);
	/**
	 * Enter a parse tree produced by the {@code verdaderoExpr}
	 * labeled alternative in {@link HestiaParser#expresion}.
	 * @param ctx the parse tree
	 */
	void enterVerdaderoExpr(HestiaParser.VerdaderoExprContext ctx);
	/**
	 * Exit a parse tree produced by the {@code verdaderoExpr}
	 * labeled alternative in {@link HestiaParser#expresion}.
	 * @param ctx the parse tree
	 */
	void exitVerdaderoExpr(HestiaParser.VerdaderoExprContext ctx);
	/**
	 * Enter a parse tree produced by the {@code falsoExpr}
	 * labeled alternative in {@link HestiaParser#expresion}.
	 * @param ctx the parse tree
	 */
	void enterFalsoExpr(HestiaParser.FalsoExprContext ctx);
	/**
	 * Exit a parse tree produced by the {@code falsoExpr}
	 * labeled alternative in {@link HestiaParser#expresion}.
	 * @param ctx the parse tree
	 */
	void exitFalsoExpr(HestiaParser.FalsoExprContext ctx);
	/**
	 * Enter a parse tree produced by the {@code multDiv}
	 * labeled alternative in {@link HestiaParser#expresion}.
	 * @param ctx the parse tree
	 */
	void enterMultDiv(HestiaParser.MultDivContext ctx);
	/**
	 * Exit a parse tree produced by the {@code multDiv}
	 * labeled alternative in {@link HestiaParser#expresion}.
	 * @param ctx the parse tree
	 */
	void exitMultDiv(HestiaParser.MultDivContext ctx);
	/**
	 * Enter a parse tree produced by the {@code negacionAritmetica}
	 * labeled alternative in {@link HestiaParser#expresion}.
	 * @param ctx the parse tree
	 */
	void enterNegacionAritmetica(HestiaParser.NegacionAritmeticaContext ctx);
	/**
	 * Exit a parse tree produced by the {@code negacionAritmetica}
	 * labeled alternative in {@link HestiaParser#expresion}.
	 * @param ctx the parse tree
	 */
	void exitNegacionAritmetica(HestiaParser.NegacionAritmeticaContext ctx);
	/**
	 * Enter a parse tree produced by the {@code comparacionIgualdad}
	 * labeled alternative in {@link HestiaParser#expresion}.
	 * @param ctx the parse tree
	 */
	void enterComparacionIgualdad(HestiaParser.ComparacionIgualdadContext ctx);
	/**
	 * Exit a parse tree produced by the {@code comparacionIgualdad}
	 * labeled alternative in {@link HestiaParser#expresion}.
	 * @param ctx the parse tree
	 */
	void exitComparacionIgualdad(HestiaParser.ComparacionIgualdadContext ctx);
	/**
	 * Enter a parse tree produced by the {@code horaSensorExpr}
	 * labeled alternative in {@link HestiaParser#expresion}.
	 * @param ctx the parse tree
	 */
	void enterHoraSensorExpr(HestiaParser.HoraSensorExprContext ctx);
	/**
	 * Exit a parse tree produced by the {@code horaSensorExpr}
	 * labeled alternative in {@link HestiaParser#expresion}.
	 * @param ctx the parse tree
	 */
	void exitHoraSensorExpr(HestiaParser.HoraSensorExprContext ctx);
	/**
	 * Enter a parse tree produced by the {@code logicoO}
	 * labeled alternative in {@link HestiaParser#expresion}.
	 * @param ctx the parse tree
	 */
	void enterLogicoO(HestiaParser.LogicoOContext ctx);
	/**
	 * Exit a parse tree produced by the {@code logicoO}
	 * labeled alternative in {@link HestiaParser#expresion}.
	 * @param ctx the parse tree
	 */
	void exitLogicoO(HestiaParser.LogicoOContext ctx);
	/**
	 * Enter a parse tree produced by the {@code nuloExpr}
	 * labeled alternative in {@link HestiaParser#expresion}.
	 * @param ctx the parse tree
	 */
	void enterNuloExpr(HestiaParser.NuloExprContext ctx);
	/**
	 * Exit a parse tree produced by the {@code nuloExpr}
	 * labeled alternative in {@link HestiaParser#expresion}.
	 * @param ctx the parse tree
	 */
	void exitNuloExpr(HestiaParser.NuloExprContext ctx);
	/**
	 * Enter a parse tree produced by the {@code negacionLogica}
	 * labeled alternative in {@link HestiaParser#expresion}.
	 * @param ctx the parse tree
	 */
	void enterNegacionLogica(HestiaParser.NegacionLogicaContext ctx);
	/**
	 * Exit a parse tree produced by the {@code negacionLogica}
	 * labeled alternative in {@link HestiaParser#expresion}.
	 * @param ctx the parse tree
	 */
	void exitNegacionLogica(HestiaParser.NegacionLogicaContext ctx);
	/**
	 * Enter a parse tree produced by the {@code comparacionRelacional}
	 * labeled alternative in {@link HestiaParser#expresion}.
	 * @param ctx the parse tree
	 */
	void enterComparacionRelacional(HestiaParser.ComparacionRelacionalContext ctx);
	/**
	 * Exit a parse tree produced by the {@code comparacionRelacional}
	 * labeled alternative in {@link HestiaParser#expresion}.
	 * @param ctx the parse tree
	 */
	void exitComparacionRelacional(HestiaParser.ComparacionRelacionalContext ctx);
	/**
	 * Enter a parse tree produced by {@link HestiaParser#argumentos}.
	 * @param ctx the parse tree
	 */
	void enterArgumentos(HestiaParser.ArgumentosContext ctx);
	/**
	 * Exit a parse tree produced by {@link HestiaParser#argumentos}.
	 * @param ctx the parse tree
	 */
	void exitArgumentos(HestiaParser.ArgumentosContext ctx);
}