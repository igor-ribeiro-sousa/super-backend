package com.api.rest.entidade.dto;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class PessoaDTO implements Serializable {

	private static final long serialVersionUID = 1L;

	private Long id;
	private String nome;
	private String sobrenome;
	private List<ItemProduto> produtos = new ArrayList<>();

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}

	public List<ItemProduto> getProdutos() {
		return produtos;
	}

	public String getSobrenome() {
		return sobrenome;
	}

	public void setSobrenome(String sobrenome) {
		this.sobrenome = sobrenome;
	}

	public void setProdutos(List<ItemProduto> produtos) {
		this.produtos = produtos != null ? produtos : new ArrayList<>();
	}
	
	public static class ItemProduto implements Serializable {

		private static final long serialVersionUID = 1L;

		private String nome;
		private Double preco;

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
	}
}
