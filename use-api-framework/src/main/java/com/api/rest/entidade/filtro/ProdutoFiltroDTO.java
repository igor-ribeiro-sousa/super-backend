package com.api.rest.entidade.filtro;

import java.io.Serializable;

public class ProdutoFiltroDTO implements Serializable {
	
	private static final long serialVersionUID = 1L;

	private String nome;
	private Double preco;
	private PessoaFiltro pessoa;
	
	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}

	public Double getPreco() {
		return preco;
	}

	public void setPreco(Double preco) {
		this.preco = preco;
	}

	public PessoaFiltro getPessoa() {
		return pessoa;
	}

	public void setPessoa(PessoaFiltro pessoa) {
		this.pessoa = pessoa;
	}

	public static class PessoaFiltro implements Serializable {

		private static final long serialVersionUID = 1L;

		private String nome;
		private String sobrenome;

		public String getNome() {
			return nome;
		}

		public void setNome(String nome) {
			this.nome = nome;
		}

		public String getSobrenome() {
			return sobrenome;
		}

		public void setSobrenome(String sobrenome) {
			this.sobrenome = sobrenome;
		}
	}
}
