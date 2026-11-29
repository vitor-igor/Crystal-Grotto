package br.edu.ifpb.es.pweb3.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.edu.ifpb.es.pweb3.dto.CavernaRequest;
import br.edu.ifpb.es.pweb3.dto.CavernaResponse;
import br.edu.ifpb.es.pweb3.exception.RecursoDuplicadoException;
import br.edu.ifpb.es.pweb3.exception.RecursoNaoEncontradoException;
import br.edu.ifpb.es.pweb3.mapper.CavernaMapper;
import br.edu.ifpb.es.pweb3.model.Caverna;
import br.edu.ifpb.es.pweb3.repository.CavernaRepository;

@Service
@Transactional(readOnly = true)
public class CavernaService {

    private final CavernaRepository repository;
    private final CavernaMapper mapper;

    public CavernaService(CavernaRepository repository, CavernaMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Transactional
    public CavernaResponse criar(CavernaRequest request) {
        validarCodigoCadastro(request.codCadastroAmbiental(), null);

        Caverna caverna = mapper.toEntity(request);

        Caverna salva = repository.save(caverna);

        return mapper.toResponse(salva);
    }

    public Page<CavernaResponse> listar(Pageable pageable) {
        return repository.findAll(pageable).map(mapper::toResponse);
    }

    public CavernaResponse buscarPorId(Long id) {
        Caverna caverna = buscarEntidadePorId(id);

        return mapper.toResponse(caverna);
    }

    @Transactional
    public CavernaResponse atualizar(Long id, CavernaRequest request) {
        Caverna caverna = buscarEntidadePorId(id);

        validarCodigoCadastro(request.codCadastroAmbiental(), id);

        mapper.updateEntity(request, caverna);

        Caverna atualizada = repository.save(caverna);

        return mapper.toResponse(atualizada);
    }

    @Transactional
    public void remover(Long id) {
        Caverna caverna = buscarEntidadePorId(id);

        repository.delete(caverna);
    }

    private Caverna buscarEntidadePorId(Long id) {
        return repository.findById(id)
            .orElseThrow(() -> new RecursoNaoEncontradoException(
                "Caverna não encontrada com o ID: " + id
            ));
    }

    private void validarCodigoCadastro(Long codigo, Long idAtual) {
        boolean codigoEmUso;

        if(idAtual == null) {
            codigoEmUso = repository.existsByCodCadastroAmbiental(codigo);
        } else {
            codigoEmUso = repository.existsByCodCadastroAmbientalAndIdNot(codigo, idAtual);
        }

        if(codigoEmUso) {
            throw new RecursoDuplicadoException(
                "Já existe uma caverna com o código de cadastro ambiental: " + codigo
            );
        }
    }

}