package com.crud.framework.pesquisa;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

import javax.persistence.criteria.JoinType;

/**
 * Gerencia a configuração de filtros para uma entidade específica.
 * Mapeia quais campos podem ser filtrados e como.
 * <p>
 * Uso (builder pattern):
 * <p>
 * ConfiguradorFiltros config = new ConfiguradorFiltros()
 * .adicionarCampo("nome", OperadorFiltro.CONTEM)
 * .adicionarCampo("preco", OperadorFiltro.MAIOR_OU_IGUAL)
 * .adicionarCampo("pessoa.nome", OperadorFiltro.CONTEM, "pessoa.nome");
 */
public class ConfiguradorFiltros implements Serializable {

    private static final long serialVersionUID = 1L;

    private Map<String, ConfiguradorCampo> camposConfigurados = new HashMap<>();

    /**
     * Adiciona um campo simples (sem join)
     *
     * @param nomeCampo Nome do campo no DTO e no banco
     * @param operador  Operador a usar
     * @return this (para encadeamento)
     */
    public ConfiguradorFiltros adicionarCampo(String nomeCampo, OperadorFiltro operador) {
        camposConfigurados.put(nomeCampo, new ConfiguradorCampo(nomeCampo, operador));
        return this;
    }

    /**
     * Adiciona um campo com join
     *
     * @param nomeCampo   Nome do campo no DTO
     * @param operador    Operador a usar
     * @param caminhoJoin Caminho completo (ex: "departamento.nome")
     * @return this (para encadeamento)
     */
    public ConfiguradorFiltros adicionarCampo(String nomeCampo, OperadorFiltro operador, String caminhoJoin) {
        camposConfigurados.put(nomeCampo, new ConfiguradorCampo(nomeCampo, operador, caminhoJoin));
        return this;
    }

    /**
     * Adiciona um campo com join e tipo de join customizado
     *
     * @param nomeCampo   Nome do campo no DTO
     * @param operador    Operador a usar
     * @param caminhoJoin Caminho completo (ex: "departamento.nome")
     * @param joinType    Tipo de join a usar (INNER, LEFT, RIGHT)
     * @return this (para encadeamento)
     */
    public ConfiguradorFiltros adicionarCampo(String nomeCampo, OperadorFiltro operador, String caminhoJoin, JoinType joinType) {
        camposConfigurados.put(nomeCampo, new ConfiguradorCampo(nomeCampo, operador, caminhoJoin, joinType));
        return this;
    }

    /**
     * Obtém a configuração de um campo
     */
    public ConfiguradorCampo obterConfiguracao(String nomeCampo) {
        return camposConfigurados.get(nomeCampo);
    }

    /**
     * Verifica se um campo está configurado
     */
    public boolean temCampo(String nomeCampo) {
        return camposConfigurados.containsKey(nomeCampo);
    }

    /**
     * Obtém todos os campos configurados
     */
    public Map<String, ConfiguradorCampo> obterTodosCampos() {
        return new HashMap<>(camposConfigurados);
    }

    /**
     * Obtém a quantidade de campos configurados
     */
    public int obterQuantidadeCampos() {
        return camposConfigurados.size();
    }

    @Override
    public String toString() {
        return "ConfiguradorFiltros{" + "campos=" + camposConfigurados.size() + '}';
    }
}
