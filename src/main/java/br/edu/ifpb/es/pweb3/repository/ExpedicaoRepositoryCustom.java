package br.edu.ifpb.es.pweb3.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import br.edu.ifpb.es.pweb3.dto.ExpedicaoFiltroDTO;
import br.edu.ifpb.es.pweb3.model.Expedicao;

public interface ExpedicaoRepositoryCustom {

    Page<Expedicao> buscarComFiltros(
        ExpedicaoFiltroDTO filtros,
        Pageable pageable
    );
}