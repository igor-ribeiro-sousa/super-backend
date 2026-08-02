package com.crud.framework.pesquisa;

import java.io.Serializable;

import javax.persistence.criteria.JoinType;

/**
 * Configura como um campo específico deve ser filtrado.
 * O caminho no DTO (chave no {@link ConfiguradorFiltros}) pode ser aninhado, ex.: {@code pessoa.nome},
 * desde que exista no filtro um objeto {@code pessoa} com o campo {@code nome}.
 * <p>
 * O padrão de JOIN é {@link javax.persistence.criteria.JoinType#INNER}, mas é possível alterar para LEFT ou RIGHT.
 */
public class ConfiguradorCampo implements Serializable {

	private static final long serialVersionUID = 1L;

	private String nomeCampo;
	private OperadorFiltro operadorPadrao;
	private String caminhoJoin;
	private JoinType joinType = JoinType.INNER;

	public ConfiguradorCampo(String nomeCampo, OperadorFiltro operadorPadrao) {
		this(nomeCampo, operadorPadrao, nomeCampo, JoinType.INNER);
	}

	/**
	 * @param nomeCampo chave no DTO de filtro (ex.: {@code nome}, {@code pessoa.nome})
	 * @param caminhoJoin caminho na entidade JPA (ex.: {@code nome}, {@code pessoa.nome})
	 */
	public ConfiguradorCampo(String nomeCampo, OperadorFiltro operadorPadrao, String caminhoJoin) {
		this(nomeCampo, operadorPadrao, caminhoJoin, JoinType.INNER);
	}

	public ConfiguradorCampo(String nomeCampo, OperadorFiltro operadorPadrao, String caminhoJoin, JoinType joinType) {
		this.nomeCampo = nomeCampo;
		this.operadorPadrao = operadorPadrao;
		this.caminhoJoin = caminhoJoin;
		this.joinType = joinType == null ? JoinType.INNER : joinType;
	}

	public String getNomeCampo() {
		return nomeCampo;
	}

	public OperadorFiltro getOperadorPadrao() {
		return operadorPadrao;
	}

	public String getCaminhoJoin() {
		return caminhoJoin;
	}

	public JoinType getJoinType() {
		return joinType;
	}

	@Override
	public String toString() {
		return "ConfiguradorCampo{" + "nomeCampo='" + nomeCampo + '\'' + ", operador=" + operadorPadrao + ", caminhoJoin='" + caminhoJoin + '\'' + ", joinType=" + joinType + '}';
	}
}
