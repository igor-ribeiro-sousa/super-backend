package com.crud.framework.pesquisa;

import javax.persistence.criteria.JoinType;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

/**
 * EXEMPLO DE USO: Como implementar a solução controlada pelo backend
 *
 * Use JoinType.LEFT ou JoinType.RIGHT quando precisar de joins opcionais ou quando quiser incluir registros
 * mesmo quando a associação não existir. O padrão da implementação é INNER JOIN.
 */
public class ExemploConfiguracao {

	/**
	 * DTO simples que o front envia
	 */
	public static class UsuarioFiltroDTO {
		private String nome;
		private Integer idade;
		private DepartamentoFiltro departamento;

		public String getNome() {
			return nome;
		}

		public void setNome(String nome) {
			this.nome = nome;
		}

		public Integer getIdade() {
			return idade;
		}

		public void setIdade(Integer idade) {
			this.idade = idade;
		}

		public DepartamentoFiltro getDepartamento() {
			return departamento;
		}

		public void setDepartamento(DepartamentoFiltro departamento) {
			this.departamento = departamento;
		}

		@Override
		public String toString() {
			return "UsuarioFiltroDTO{" + "nome='" + nome + '\'' + ", idade=" + idade + ", departamento=" + departamento + '}';
		}

		public static class DepartamentoFiltro {
			private String nome;

			public String getNome() {
				return nome;
			}

			public void setNome(String nome) {
				this.nome = nome;
			}

			@Override
			public String toString() {
				return "DepartamentoFiltro{" + "nome='" + nome + '\'' + '}';
			}
		}
	}

	/**
	 * Configuração de filtros (você faz uma única vez e reutiliza)
	 */
	public static ConfiguradorFiltros configurarFiltrosUsuario() {
		return new ConfiguradorFiltros()
			// Campo simples: busca por CONTEM (LIKE)
			.adicionarCampo("nome", OperadorFiltro.CONTEM)

			// Campo simples: comparação numérica
			.adicionarCampo("idade", OperadorFiltro.MAIOR_OU_IGUAL)

			// Campo com JOIN: usa DTO aninhado DepartamentoFiltro e filtra por departamento.nome
			// Padrão de JOIN é INNER JOIN. Para LEFT JOIN use JoinType.LEFT, para RIGHT JOIN use JoinType.RIGHT.
			.adicionarCampo("departamento.nome", OperadorFiltro.IGUAL, "departamento.nome");
	}

	/**
	 * Exemplo de uso em um Controller/Service
	 */
	// @RestController
	// @RequestMapping("/usuarios")
	// public static class UsuarioController {
	//
	//	 @Autowired
	//	 private UsuarioRepository usuarioRepository;
	//
	//	 /**
	//	  * POST /usuarios/buscar
	//	  * Body: { "nome": "João", "idade": 18, "departamento": { "nome": "Vendas" } }
	//	  */
	//	 @PostMapping("/buscar")
	//	 public Page<Usuario> buscar(@RequestBody UsuarioFiltroDTO filtro, Pageable pageable) {
	//
	//		// 1. Backend configura como quer (você controla TUDO)
	//		ConfiguradorFiltros config = configurarFiltrosUsuario();
	//
	//		// 2. Front envia só o DTO
	//		// Exemplo: filtro.setNome("João");
	//
	//		// 3. Backend gera a query automaticamente
	//		Specification<Usuario> spec = EspecificacoesGenericas.porDTO(filtro, config);
	//
	//		// 4. Repository executa
	//		return usuarioRepository.findAll(spec, pageable);
	//	 }
	// }

	/**
	 * FLUXO COMPLETO:
	 * 
	 * 1. FRONT ENVIA (JSON simples):
	 * {
	 *   "nome": "João",
	 *   "idade": 18,
	 *   "departamento": { "nome": "Vendas" }
	 * }
	 * 
	 * 2. BACKEND RECEBE DTO e processa:
	 * 
	 *    ConfiguradorFiltros config = configurarFiltrosUsuario();
	 *    Specification<Usuario> spec = EspecificacoesGenericas.porDTO(filtro, config);
	 * 
	 * 3. BACKEND DETERMINA:
	 *    - nome → CONTEM → LOWER(nome) LIKE '%joão%'
	 *    - idade → MAIOR_OU_IGUAL → idade >= 18
	 *    - departamento → IGUAL com JOIN → d.nome = 'Vendas'
	 * 
	 * 4. SQL GERADO:
	 * 
	 *    SELECT u.* FROM usuarios u
	 *    INNER JOIN departamento d ON u.departamento_id = d.id
	 *    WHERE LOWER(u.nome) LIKE '%joão%'
	 *      AND u.idade >= 18
	 *      AND d.nome = 'Vendas'
	 * 
	 */

	/**
	 * VANTAGENS:
	 * 
	 * 1. SEGURANÇA
	 *    - Front não pode inventar novos operadores
	 *    - Front não pode fazer joins não autorizados
	 *    - Backend controla EXATAMENTE como filtrar
	 * 
	 * 2. SIMPLICIDADE
	 *    - Front envia apenas dados
	 *    - DTO é simples e tipado
	 *    - Sem strings mágicas
	 * 
	 * 3. FLEXIBILIDADE
	 *    - Mudar operador? Só editar a configuração
	 *    - Adicionar join? Só editar a configuração
	 *    - Backend controla tudo
	 * 
	 * 4. MANUTENIBILIDADE
	 *    - Lógica centralizada
	 *    - Fácil de entender
	 *    - Fácil de testar
	 */

	/**
	 * EXEMPLOS DE VARIAÇÕES
	 */

	public static ConfiguradorFiltros exemplo_ApenasTexto() {
		return new ConfiguradorFiltros()
			.adicionarCampo("nome", OperadorFiltro.CONTEM)
			.adicionarCampo("email", OperadorFiltro.CONTEM)
			.adicionarCampo("descricao", OperadorFiltro.CONTEM);
	}

	public static ConfiguradorFiltros exemplo_ApenasNumeros() {
		return new ConfiguradorFiltros()
			.adicionarCampo("idade", OperadorFiltro.MAIOR_QUE)
			.adicionarCampo("salario", OperadorFiltro.MENOR_OU_IGUAL)
			.adicionarCampo("quantidade", OperadorFiltro.IGUAL);
	}

	public static ConfiguradorFiltros exemplo_MultiplosJoins() {
		return new ConfiguradorFiltros()
			.adicionarCampo("nome", OperadorFiltro.CONTEM)
			// JOIN simples (INNER por padrão)
			.adicionarCampo("departamento", OperadorFiltro.IGUAL, "departamento.nome")
			// JOIN aninhado (2 níveis, INNER por padrão)
			.adicionarCampo("empresa", OperadorFiltro.IGUAL, "departamento.empresa.nome");
	}

	public static ConfiguradorFiltros exemplo_OperadoresVariados() {
		return new ConfiguradorFiltros()
			.adicionarCampo("nome", OperadorFiltro.CONTEM)
			.adicionarCampo("ativo", OperadorFiltro.IGUAL)
			.adicionarCampo("dataCriacao", OperadorFiltro.MAIOR_OU_IGUAL)
			.adicionarCampo("categoria", OperadorFiltro.EM);
	}

	public static ConfiguradorFiltros exemplo_JoinLeft() {
		return new ConfiguradorFiltros()
			.adicionarCampo("nome", OperadorFiltro.CONTEM)
			.adicionarCampo("departamento", OperadorFiltro.IGUAL, "departamento.nome", JoinType.LEFT);
	}

	public static ConfiguradorFiltros exemplo_JoinRight() {
		return new ConfiguradorFiltros()
			.adicionarCampo("nome", OperadorFiltro.CONTEM)
			.adicionarCampo("departamento", OperadorFiltro.IGUAL, "departamento.nome", JoinType.RIGHT);
	}

}
