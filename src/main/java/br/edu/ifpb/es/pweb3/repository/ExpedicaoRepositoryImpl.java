package br.edu.ifpb.es.pweb3.repository;

import java.util.ArrayList;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import br.edu.ifpb.es.pweb3.dto.ExpedicaoFiltroDTO;
import br.edu.ifpb.es.pweb3.model.Expedicao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Order;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

@Repository
public class ExpedicaoRepositoryImpl implements ExpedicaoRepositoryCustom {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Page<Expedicao> buscarComFiltros(
            ExpedicaoFiltroDTO filtros,
            Pageable pageable) {

        CriteriaBuilder cb = entityManager.getCriteriaBuilder();

        CriteriaQuery<Expedicao> consulta =
                cb.createQuery(Expedicao.class);

        Root<Expedicao> root = consulta.from(Expedicao.class);

        List<Predicate> predicados = criarPredicados(cb, root, filtros);

        consulta.select(root);
        consulta.where(predicados.toArray(new Predicate[0]));

        List<Order> ordenacoes = new ArrayList<>();

        for (Sort.Order ordem : pageable.getSort()) {
            if (ordem.isAscending()) {
                ordenacoes.add(cb.asc(root.get(ordem.getProperty())));
            } else {
                ordenacoes.add(cb.desc(root.get(ordem.getProperty())));
            }
        }

        if (!ordenacoes.isEmpty()) {
            consulta.orderBy(ordenacoes);
        }

        TypedQuery<Expedicao> query =
                entityManager.createQuery(consulta);

        if (pageable.isPaged()) {
            query.setFirstResult((int) pageable.getOffset());
            query.setMaxResults(pageable.getPageSize());
        }

        List<Expedicao> expedicoes = query.getResultList();

        CriteriaQuery<Long> consultaContagem =
                cb.createQuery(Long.class);

        Root<Expedicao> rootContagem =
                consultaContagem.from(Expedicao.class);

        List<Predicate> predicadosContagem =
                criarPredicados(cb, rootContagem, filtros);

        consultaContagem.select(cb.count(rootContagem));
        consultaContagem.where(
                predicadosContagem.toArray(new Predicate[0])
        );

        Long total = entityManager
                .createQuery(consultaContagem)
                .getSingleResult();

        return new PageImpl<>(expedicoes, pageable, total);
    }

    private List<Predicate> criarPredicados(
            CriteriaBuilder cb,
            Root<Expedicao> root,
            ExpedicaoFiltroDTO filtros) {

        List<Predicate> predicados = new ArrayList<>();

        if (filtros.getSituacao() != null) {
            predicados.add(
                    cb.equal(root.get("situacao"), filtros.getSituacao())
            );
        }

        if (filtros.getDataInicio() != null) {
            predicados.add(
                    cb.greaterThanOrEqualTo(
                            root.get("dataPrevistaInicio"),
                            filtros.getDataInicio()
                    )
            );
        }

        if (filtros.getDataFim() != null) {
            predicados.add(
                    cb.lessThanOrEqualTo(
                            root.get("dataPrevistaInicio"),
                            filtros.getDataFim()
                    )
            );
        }

        if (filtros.getOrcamentoMinimo() != null) {
            predicados.add(
                    cb.greaterThanOrEqualTo(
                            root.get("orcamentoAprovado"),
                            filtros.getOrcamentoMinimo()
                    )
            );
        }

        if (filtros.getCavernaId() != null) {
            predicados.add(
                    cb.equal(
                            root.get("caverna").get("id"),
                            filtros.getCavernaId()
                    )
            );
        }

        return predicados;
    }
}