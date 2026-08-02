package com.api.rest.controller;

import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.criteria.JoinType;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.api.rest.entidade.Produto;
import com.api.rest.entidade.dto.ProdutoDTO;
import com.api.rest.entidade.filtro.ProdutoFiltroDTO;
import com.api.rest.pesquisa.ImpressaoConsultaDinamica;
import com.crud.framework.config.GenericMapper;
import com.crud.framework.controller.GenericController;
import com.crud.framework.pesquisa.ConfiguradorFiltros;
import com.crud.framework.pesquisa.EspecificacoesGenericas;
import com.crud.framework.pesquisa.OperadorFiltro;
import com.crud.framework.response.ResponseAPI;
import com.crud.framework.service.GenericService;


@RestController
@RequestMapping("/produto")
public class ProdutoController extends GenericController<Produto, ProdutoDTO, Long> {

	@PersistenceContext
	private EntityManager entityManager;
	
    public ProdutoController(GenericService<Produto, Long> service, GenericMapper mapper) {
        super(service, mapper, Produto.class, ProdutoDTO.class);
    }

    @PostMapping("/buscar")
    public ResponseEntity<ResponseAPI<List<ProdutoDTO>>> buscar(@RequestBody ProdutoFiltroDTO filtro) {
        
    	ConfiguradorFiltros config = new ConfiguradorFiltros()
            .adicionarCampo("nome", OperadorFiltro.CONTEM)
            .adicionarCampo("pessoa.nome", OperadorFiltro.CONTEM, "pessoa.nome", JoinType.LEFT);

        Specification<Produto> spec = EspecificacoesGenericas.porDTO(filtro, config);

        ImpressaoConsultaDinamica.sysoutQueryMontada(Produto.class, spec, entityManager);

        List<Produto> produtos = service.pesquisar(spec);
        List<ProdutoDTO> resultados = genericMapper.convertListEntityToListDTO(produtos, ProdutoDTO.class);

        ResponseAPI<List<ProdutoDTO>> response = new ResponseAPI<>();
        response.setData(resultados);

        return ResponseEntity.ok(response);
    }
    
}