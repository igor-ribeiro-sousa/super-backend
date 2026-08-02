package com.crud.framework.pesquisa;

/**
 * Enumeração dos operadores de filtro disponíveis.
 * Define como comparar/filtrar valores.
 */
public enum OperadorFiltro {
	IGUAL("="),
	DIFERENTE("!="),
	MAIOR_QUE(">"),
	MAIOR_OU_IGUAL(">="),
	MENOR_QUE("<"),
	MENOR_OU_IGUAL("<="),
	CONTEM("LIKE"),
	EM("IN"),
	EH_NULO("IS NULL"),
	NAO_EH_NULO("IS NOT NULL");

	private final String simbolo;

	OperadorFiltro(String simbolo) {
		this.simbolo = simbolo;
	}

	public String getSimbolo() {
		return simbolo;
	}
}
