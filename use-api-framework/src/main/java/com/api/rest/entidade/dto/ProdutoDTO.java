package com.api.rest.entidade.dto;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

public class ProdutoDTO implements Serializable {

	private static final long serialVersionUID = 1L;

	private String nome;
	private Double preco;

	/**
	 * Na serialização de produto, não expõe {@code produtos} da pessoa (evita lista repetida e pesada).
	 * Em {@code GET /pessoa} o {@link PessoaDTO} continua serializando {@code produtos} normalmente.
	 */
	@JsonIgnoreProperties(value = { "produtos" }, allowSetters = true)
	private PessoaDTO pessoa;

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

	public PessoaDTO getPessoa() {
		return pessoa;
	}

	public void setPessoa(PessoaDTO pessoa) {
		this.pessoa = pessoa;
	}
}
