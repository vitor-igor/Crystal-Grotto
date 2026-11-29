package br.edu.ifpb.es.pweb3.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import br.edu.ifpb.es.pweb3.model.Caverna;

public interface CavernaRepository extends JpaRepository<Caverna, Long> {

    boolean existsByCodCadastroAmbiental(Long codCadastroAmbiental);

    boolean existsByCodCadastroAmbientalAndIdNot(
        Long codCadastroAmbiental,
        Long id
    );

}