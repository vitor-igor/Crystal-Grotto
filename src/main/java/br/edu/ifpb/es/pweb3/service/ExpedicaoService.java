package br.edu.ifpb.es.pweb3.service;

import java.io.IOException;
import java.time.LocalDateTime;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import br.edu.ifpb.es.pweb3.dto.ExpedicaoFiltroDTO;
import br.edu.ifpb.es.pweb3.dto.ExpedicaoRequest;
import br.edu.ifpb.es.pweb3.dto.ExpedicaoResponse;
import br.edu.ifpb.es.pweb3.exception.RecursoDuplicadoException;
import br.edu.ifpb.es.pweb3.exception.RecursoNaoEncontradoException;
import br.edu.ifpb.es.pweb3.mapper.ExpedicaoMapper;
import br.edu.ifpb.es.pweb3.model.Caverna;
import br.edu.ifpb.es.pweb3.model.Expedicao;
import br.edu.ifpb.es.pweb3.model.PlanoSeguranca;
import br.edu.ifpb.es.pweb3.repository.CavernaRepository;
import br.edu.ifpb.es.pweb3.repository.ExpedicaoRepository;

@Service
@Transactional(readOnly = true)
public class ExpedicaoService {

    private final ExpedicaoRepository repository;
    private final CavernaRepository cavernaRepository;
    private final ExpedicaoMapper mapper;

    public ExpedicaoService(
        ExpedicaoRepository repository,
        CavernaRepository cavernaRepository,
        ExpedicaoMapper mapper
    ) {
        this.repository = repository;
        this.cavernaRepository = cavernaRepository;
        this.mapper = mapper;
    }

    @Transactional
    public ExpedicaoResponse criar(
        ExpedicaoRequest request,
        MultipartFile mapaRota
    ) {
        validarCodigoExpedicao(request.codExpedicao(), null);
        validarPeriodo(request.dataPrevistaInicio(), request.dataPrevistaTermino());

        Caverna caverna = buscarCavernaPorId(request.cavernaId());

        Expedicao expedicao = mapper.toEntity(request);
        expedicao.setCaverna(caverna);

        PlanoSeguranca planoSeguranca = mapper.toEntity(request.planoSeguranca());
        planoSeguranca.setMapaRota(lerMapaRota(mapaRota));
        planoSeguranca.setExpedicao(expedicao);
        expedicao.setPlanoSeguranca(planoSeguranca);

        Expedicao salva = repository.save(expedicao);

        return mapper.toResponse(salva);
    }

    public Page<ExpedicaoResponse> listar(
        ExpedicaoFiltroDTO filtros,
        Pageable pageable
    ) {
        validarFiltros(filtros);

        return repository.buscarComFiltros(filtros, pageable)
            .map(mapper::toResponse);
    }

    public ExpedicaoResponse buscarPorId(Long id) {
        Expedicao expedicao = buscarEntidadePorId(id);

        return mapper.toResponse(expedicao);
    }

    @Transactional
    public ExpedicaoResponse atualizar(
        Long id,
        ExpedicaoRequest request,
        MultipartFile mapaRota
    ) {
        Expedicao expedicao = buscarEntidadePorId(id);

        validarCodigoExpedicao(request.codExpedicao(), id);
        validarPeriodo(request.dataPrevistaInicio(), request.dataPrevistaTermino());

        Caverna caverna = buscarCavernaPorId(request.cavernaId());

        mapper.updateEntity(request, expedicao);
        expedicao.setCaverna(caverna);

        PlanoSeguranca planoSeguranca = expedicao.getPlanoSeguranca();

        if (planoSeguranca == null) {
            planoSeguranca = mapper.toEntity(request.planoSeguranca());
            expedicao.setPlanoSeguranca(planoSeguranca);
        } else {
            mapper.updatePlanoSeguranca(request.planoSeguranca(), planoSeguranca);
        }

        planoSeguranca.setMapaRota(lerMapaRota(mapaRota));
        planoSeguranca.setExpedicao(expedicao);

        Expedicao atualizada = repository.save(expedicao);

        return mapper.toResponse(atualizada);
    }

    @Transactional
    public void remover(Long id) {
        Expedicao expedicao = buscarEntidadePorId(id);

        repository.delete(expedicao);
    }

    private Expedicao buscarEntidadePorId(Long id) {
        return repository.findById(id)
            .orElseThrow(() -> new RecursoNaoEncontradoException(
                "Expedição não encontrada com o ID: " + id
            ));
    }

    private Caverna buscarCavernaPorId(Long id) {
        return cavernaRepository.findById(id)
            .orElseThrow(() -> new RecursoNaoEncontradoException(
                "Caverna não encontrada com o ID: " + id
            ));
    }

    private void validarCodigoExpedicao(Long codigo, Long idAtual) {
        boolean codigoEmUso;

        if (idAtual == null) {
            codigoEmUso = repository.existsByCodExpedicao(codigo);
        } else {
            codigoEmUso = repository.existsByCodExpedicaoAndIdNot(codigo, idAtual);
        }

        if (codigoEmUso) {
            throw new RecursoDuplicadoException(
                "Já existe uma expedição com o código: " + codigo
            );
        }
    }

    private void validarPeriodo(
        LocalDateTime dataInicio,
        LocalDateTime dataTermino
    ) {
        if (dataTermino.isBefore(dataInicio)) {
            throw new IllegalArgumentException(
                "A data prevista de término não pode ser anterior à data prevista de início."
            );
        }
    }

    private void validarFiltros(ExpedicaoFiltroDTO filtros) {
        if (filtros.getDataInicio() != null
                && filtros.getDataFim() != null
                && filtros.getDataFim().isBefore(filtros.getDataInicio())) {
            throw new IllegalArgumentException(
                "A data final do filtro não pode ser anterior à data inicial."
            );
        }

        if (filtros.getOrcamentoMinimo() != null
                && filtros.getOrcamentoMinimo().signum() < 0) {
            throw new IllegalArgumentException(
                "O orçamento mínimo não pode ser negativo."
            );
        }

        if (filtros.getCavernaId() != null && filtros.getCavernaId() <= 0) {
            throw new IllegalArgumentException(
                "O identificador da caverna deve ser positivo."
            );
        }
    }

    private byte[] lerMapaRota(MultipartFile mapaRota) {
        if (mapaRota == null || mapaRota.isEmpty()) {
            throw new IllegalArgumentException(
                "O arquivo do mapa de rota é obrigatório."
            );
        }

        try {
            byte[] conteudo = mapaRota.getBytes();

            if (!ehArquivoPdf(conteudo)) {
                throw new IllegalArgumentException(
                    "O mapa de rota deve ser enviado em formato PDF."
                );
            }

            return conteudo;
        } catch (IOException exception) {
            throw new IllegalArgumentException(
                "Não foi possível ler o arquivo do mapa de rota."
            );
        }
    }

    private boolean ehArquivoPdf(byte[] conteudo) {
        byte[] assinaturaPdf = "%PDF-".getBytes(java.nio.charset.StandardCharsets.US_ASCII);
        int limite = Math.min(conteudo.length, 1024);

        for (int i = 0; i <= limite - assinaturaPdf.length; i++) {
            boolean encontrouAssinatura = true;

            for (int j = 0; j < assinaturaPdf.length; j++) {
                if (conteudo[i + j] != assinaturaPdf[j]) {
                    encontrouAssinatura = false;
                    break;
                }
            }

            if (encontrouAssinatura) {
                return true;
            }
        }

        return false;
    }

}
