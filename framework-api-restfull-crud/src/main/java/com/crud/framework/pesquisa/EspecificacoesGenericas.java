package com.crud.framework.pesquisa;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.Expression;
import javax.persistence.criteria.From;
import javax.persistence.criteria.Join;
import javax.persistence.criteria.JoinType;
import javax.persistence.criteria.Predicate;

import org.springframework.data.jpa.domain.Specification;

/**
 * Gera {@link Specification} a partir de um DTO de filtro + {@link ConfiguradorFiltros}.
 * <ul>
 *   <li>Caminhos com ponto no DTO (ex.: {@code pessoa.nome}) leem objetos aninhados por reflection.</li>
 *   <li>Caminhos com ponto na entidade criam <strong>INNER JOIN</strong> em cada associação do caminho.</li>
 * </ul>
 */
public final class EspecificacoesGenericas {

	private EspecificacoesGenericas() { 
	}

	/**
	 * Cria uma Specification a partir de um DTO com configuração controlada pelo backend.
	 * 
	 * Exemplo:
	 * ConfiguradorFiltros config = new ConfiguradorFiltros()
	 *   .adicionarCampo("nome", OperadorFiltro.CONTEM)
	 *   .adicionarCampo("idade", OperadorFiltro.MAIOR_OU_IGUAL)
	 *   .adicionarCampo("departamento", OperadorFiltro.IGUAL, "departamento.nome");
	 * 
	 * Specification<Usuario> spec = EspecificacoesGenericas.porDTO(usuarioDTO, config);
	 * Page<Usuario> usuarios = usuarioRepository.findAll(spec, pageable);
	 * 
	 * @param dto Objeto DTO com campos preenchidos
	 * @param configurador Configuração de quais campos filtrar e como
	 * @return Specification para usar no repository
	 */
	public static <T> Specification<T> porDTO(Object dto, ConfiguradorFiltros configurador) {
		return (root, query, cb) -> {
			if (dto == null || configurador == null) {
				return cb.conjunction();
			}

			Map<String, Join<?, ?>> joins = new HashMap<>();
			List<Predicate> predicados = new ArrayList<>();

			try {
				// Itera sobre TODOS os campos configurados
				for (Map.Entry<String, ConfiguradorCampo> entrada : configurador.obterTodosCampos().entrySet()) {
					String nomeCampoDTO = entrada.getKey();
					ConfiguradorCampo config = entrada.getValue();

					// Tenta obter o valor do campo no DTO
					Object valor = obterValorDoDTo(dto, nomeCampoDTO);

					// Se o campo tem valor e não está vazio, cria o predicado
					if (valor != null && !valorVazio(valor)) {
						Predicate predicado = montarPredicado(
							config,
							valor,
							root,
							cb,
							joins
						);
						if (predicado != null) {
							predicados.add(predicado);
						}
					}
				}
			} catch (Exception e) {
				throw new RuntimeException("Erro ao processar filtros: " + e.getMessage(), e);
			}

			if (!joins.isEmpty() && query != null) {
				query.distinct(true);
			}

			if (predicados.isEmpty()) {
				return cb.conjunction();
			}
			return cb.and(predicados.toArray(new Predicate[0]));
		};
	}

	/**
	 * Monta um predicado baseado no operador fornecido
	 */
	private static Predicate montarPredicado(
		ConfiguradorCampo campo,
		Object valor,
		From<?, ?> root,
		CriteriaBuilder cb,
		Map<String, Join<?, ?>> joins
	) {
		Expression<?> expressao = resolverExpressao(root, campo.getCaminhoJoin(), campo.getJoinType(), joins);

		switch (campo.getOperadorPadrao()) {
		case IGUAL:
			return cb.equal(expressao, valor);
		case DIFERENTE:
			return cb.notEqual(expressao, valor);
		case CONTEM:
			return cb.like(cb.lower(expressao.as(String.class)), padraoContem(valor));
		case MAIOR_QUE:
			return cb.greaterThan(castComparable(expressao), castComparableExpression(valor, cb));
		case MAIOR_OU_IGUAL:
			return cb.greaterThanOrEqualTo(castComparable(expressao), castComparableExpression(valor, cb));
		case MENOR_QUE:
			return cb.lessThan(castComparable(expressao), castComparableExpression(valor, cb));
		case MENOR_OU_IGUAL:
			return cb.lessThanOrEqualTo(castComparable(expressao), castComparableExpression(valor, cb));
		case EM:
			return montarPredicadoEm(expressao, valor, cb);
		case EH_NULO:
			return cb.isNull(expressao);
		case NAO_EH_NULO:
			return cb.isNotNull(expressao);
		default:
			return null;
		}
	}

	/**
	 * Trata o operador EM (IN clause)
	 */
	private static Predicate montarPredicadoEm(Expression<?> expressao, Object valor, CriteriaBuilder cb) {
		if (valor == null) {
			return cb.disjunction();
		}
		if (valor instanceof Collection<?>) {
			Collection<?> valores = (Collection<?>) valor;
			if (valores.isEmpty()) {
				return cb.disjunction();
			}
			return expressao.in(valores);
		}
		return expressao.in(valor);
	}

	/**
	 * Resolve a expressão do campo, criando JOINs conforme necessário.
	 * O tipo de JOIN é controlado pelo campo config.
	 */
	private static Expression<?> resolverExpressao(
		From<?, ?> root,
		String caminhoCampo,
		JoinType joinType,
		Map<String, Join<?, ?>> joins
	) {
		if (!caminhoCampo.contains(".")) {
			return root.get(caminhoCampo);
		}

		String[] partes = caminhoCampo.split("\\.");
		From<?, ?> atual = root;
		StringBuilder prefixo = new StringBuilder();

		for (int i = 0; i < partes.length - 1; i++) {
			if (prefixo.length() > 0) {
				prefixo.append(".");
			}
			prefixo.append(partes[i]);
			String chave = prefixo.toString();

			Join<?, ?> join = joins.get(chave);
			if (join == null) {
				join = atual.join(partes[i], joinType == null ? JoinType.INNER : joinType);
				joins.put(chave, join);
			}
			atual = join;
		}
		return atual.get(partes[partes.length - 1]);
	}

	/**
	 * Obtém o valor de um campo do DTO usando reflection.
	 * Suporta campos aninhados com ponto (ex: "departamento.nome")
	 */
	private static Object obterValorDoDTo(Object dto, String caminho) throws IllegalAccessException {
		if (dto == null || estaVazio(caminho)) {
			return null;
		}

		if (!caminho.contains(".")) {
			return obterValorCampoSimples(dto, caminho);
		}

		String[] partes = caminho.split("\\.", 2);
		Object objetoIntermediario = obterValorCampoSimples(dto, partes[0]);

		if (objetoIntermediario == null) {
			return null;
		}

		return obterValorDoDTo(objetoIntermediario, partes[1]);
	}

	/**
	 * Obtém o valor de um campo simples (sem ponto) do objeto usando reflection.
	 */
	private static Object obterValorCampoSimples(Object objeto, String nomeCampo) throws IllegalAccessException {
		if (objeto == null) {
			return null;
		}

		Class<?> clazz = objeto.getClass();
		while (clazz != null) {
			try {
				Field field = clazz.getDeclaredField(nomeCampo);
				field.setAccessible(true);
				return field.get(objeto);
			} catch (NoSuchFieldException e) {
				clazz = clazz.getSuperclass();
			}
		}
		return null;
	}

	/**
	 * Cast para Comparable com suppressão de warnings genéricos
	 */
	@SuppressWarnings({ "rawtypes", "unchecked" })
	private static Expression<? extends Comparable> castComparable(Expression<?> expressao) {
		return (Expression<? extends Comparable>) expressao;
	}

	/**
	 * Converte um valor em Expression<? extends Comparable> para operadores de comparação
	 */
	@SuppressWarnings("rawtypes")
	private static Expression<? extends Comparable> castComparableExpression(Object valor, CriteriaBuilder cb) {
		if (!(valor instanceof Comparable)) {
			throw new IllegalArgumentException("Valor do filtro deve ser Comparable para operador relacional.");
		}
		return (Expression<? extends Comparable>) cb.literal((Comparable) valor);
	}

	/**
	 * Formata um valor para padrão LIKE de busca
	 */
	private static String padraoContem(Object valor) {
		if (valor == null) {
			return "%%";
		}
		return "%" + String.valueOf(valor).toLowerCase() + "%";
	}

	/**
	 * Verifica se uma string está vazia
	 */
	private static boolean estaVazio(String valor) {
		return valor == null || valor.trim().isEmpty();
	}

	/**
	 * Verifica se um valor está vazio (null, string vazia, coleção vazia, etc)
	 */
	private static boolean valorVazio(Object valor) {
		if (valor == null) {
			return true;
		}
		if (valor instanceof String) {
			return ((String) valor).trim().isEmpty();
		}
		if (valor instanceof Collection<?>) {
			return ((Collection<?>) valor).isEmpty();
		}
		return false;
	}
}
