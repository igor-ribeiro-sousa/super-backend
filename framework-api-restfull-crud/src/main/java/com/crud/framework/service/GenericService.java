package com.crud.framework.service;

import java.util.List;

import org.springframework.data.jpa.domain.Specification;

public interface GenericService<T, ID> {
    
	List<T> pesquisar();

	List<T> pesquisar(Specification<T> specification);
	
	T pesquisarPorId(ID id);
	
	T inserir(T entityDTO);
    
	T alterar(ID id, T entityDTO);

	void deletar(ID id);

}