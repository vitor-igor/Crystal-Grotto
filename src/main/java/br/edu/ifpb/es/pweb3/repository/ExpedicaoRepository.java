package br.edu.ifpb.es.pweb3.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import br.edu.ifpb.es.pweb3.model.Expedicao;

public interface ExpedicaoRepository
        extends JpaRepository<Expedicao, Long>, ExpedicaoRepositoryCustom {
}