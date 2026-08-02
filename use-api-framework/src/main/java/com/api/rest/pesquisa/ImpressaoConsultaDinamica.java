package com.api.rest.pesquisa;

import javax.persistence.EntityManager;
import javax.persistence.TypedQuery;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;

import org.springframework.data.jpa.domain.Specification;

/**
 * Monta a mesma {@link CriteriaQuery} usada na busca e imprime no stdout o que o Hibernate expõe
 * como string da query (em geral JPQL/HQL gerado a partir do Criteria; o SQL nativo costuma aparecer
 * no log do Hibernate com {@code show-sql}).
 */
public final class ImpressaoConsultaDinamica {

	private ImpressaoConsultaDinamica() {
	}

	public static <T> void sysoutQueryMontada(Class<T> tipoRaiz, Specification<T> spec, EntityManager em) {
		try {
			CriteriaBuilder cb = em.getCriteriaBuilder();
			CriteriaQuery<T> cq = cb.createQuery(tipoRaiz);
			Root<T> root = cq.from(tipoRaiz);
			cq.select(root);
			Predicate predicado = spec.toPredicate(root, cq, cb);
			if (predicado != null) {
				cq.where(predicado);
			}
			TypedQuery<T> typed = em.createQuery(cq);
			String texto;
			try {
				org.hibernate.query.Query<?> hq = typed.unwrap(org.hibernate.query.Query.class);
				texto = hq.getQueryString();
			} catch (Exception e) {
				texto = typed.toString();
			}
			System.out.println("========== CONSULTA DINÂMICA (query montada) ==========");
			System.out.println(texto != null && !texto.isEmpty() ? texto : cq.toString());
			System.out.println("=======================================================");
		} catch (Exception e) {
			System.out.println("========== CONSULTA DINÂMICA (erro ao inspecionar) ==========");
			e.printStackTrace(System.out);
			System.out.println("============================================================");
		}
	}
}
