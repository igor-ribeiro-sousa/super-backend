package com.api.rest.service.impl;

import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import com.api.rest.entidade.Produto;
import com.api.rest.repository.PessoaRepository;
import com.api.rest.repository.ProdutoRepository;
import com.api.rest.service.ProdutoService;
import com.crud.framework.service.impl.GenericServiceImpl;

@Service
public class ProdutoServiceImpl extends GenericServiceImpl<Produto, Long> implements ProdutoService {

	private final PessoaRepository pessoaRepository;

	public ProdutoServiceImpl(ProdutoRepository repository, PessoaRepository pessoaRepository) {
		super(repository);
		this.pessoaRepository = pessoaRepository;
	}

	@Override
	protected boolean validarInserir(Produto entity) {
		Long idPessoa = obterIdPessoaInformado(entity);
		if (idPessoa != null) {
			if (!pessoaRepository.existsById(idPessoa)) {
				throw new RuntimeException("Pessoa não encontrada com ID: " + idPessoa);
			}
		} else if (entity.getPessoa() != null) {
			throw new RuntimeException("Para vincular a uma pessoa existente, informe pessoa.id no JSON.");
		}
		return true;
	}

	@Override
	protected boolean validarAlterar(Produto entity) {
		Long idPessoa = obterIdPessoaInformado(entity);
		if (idPessoa != null && !pessoaRepository.existsById(idPessoa)) {
			throw new RuntimeException("Pessoa não encontrada com ID: " + idPessoa);
		}
		return true;
	}

	@Override
	protected void completarInserir(Produto entity) {
		resolverPessoaPorId(entity);
	}

	@Override
	public Produto alterar(Long id, Produto entity) {
		if (!validarAlterar(entity)) {
			throw new RuntimeException("Falha na validação da alteração.");
		}
		try {
			completarAlterar(entity);

			Produto entityBD = repository.findById(id).orElseThrow(() -> new RuntimeException("Entidade não encontrada"));

			Long idPessoa = obterIdPessoaInformado(entity);
			if (idPessoa != null) {
				entity.setPessoa(pessoaRepository.getReferenceById(idPessoa));
			} else {
				entity.setPessoa(entityBD.getPessoa());
			}

			BeanUtils.copyProperties(entity, entityBD, "id", "pessoaId");

			Produto resultado = repository.save(entityBD);

			completarPosAlterar(resultado);

			return resultado;

		} catch (Exception e) {
			throw new RuntimeException("Erro ao alterar a entidade: " + e.getMessage(), e);
		}
	}

	private void resolverPessoaPorId(Produto entity) {
		Long idPessoa = obterIdPessoaInformado(entity);
		if (idPessoa != null) {
			entity.setPessoa(pessoaRepository.getReferenceById(idPessoa));
		}
		entity.setPessoaId(null);
	}

	/** Id vindo do transient, ou do objeto {@code pessoa} mapeado pelo ModelMapper a partir do DTO. */
	private static Long obterIdPessoaInformado(Produto entity) {
		if (entity.getPessoaId() != null) {
			return entity.getPessoaId();
		}
		if (entity.getPessoa() != null && entity.getPessoa().getId() != null) {
			return entity.getPessoa().getId();
		}
		return null;
	}

}

