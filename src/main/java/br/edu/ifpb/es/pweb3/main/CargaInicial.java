package br.edu.ifpb.es.pweb3.main;

import br.edu.ifpb.es.pweb3.seeds.AmostraSeed;
import br.edu.ifpb.es.pweb3.seeds.AutorizacaoAmbientalSeed;
import br.edu.ifpb.es.pweb3.seeds.CavernaSeed;
import br.edu.ifpb.es.pweb3.seeds.ColetaSeed;
import br.edu.ifpb.es.pweb3.seeds.EquipamentoSeed;
import br.edu.ifpb.es.pweb3.seeds.ExpedicaoSeed;
import br.edu.ifpb.es.pweb3.seeds.GuiaEspeleologiaSeed;
import br.edu.ifpb.es.pweb3.seeds.ParticipacaoExpedicaoSeed;
import br.edu.ifpb.es.pweb3.seeds.PesquisadorSeed;
import br.edu.ifpb.es.pweb3.seeds.PlanoSegurancaSeed;
import br.edu.ifpb.es.pweb3.seeds.RelatorioSeed;
import br.edu.ifpb.es.pweb3.seeds.SetorPesquisaSeed;
import br.edu.ifpb.es.pweb3.seeds.UtilizacaoEquipamentoSeed;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true")
public class CargaInicial implements CommandLineRunner {

    @PersistenceContext
    private EntityManager em;

    @Override
    @Transactional
    public void run(String... args) {
        PesquisadorSeed.carregar(em);
        GuiaEspeleologiaSeed.carregar(em);
        CavernaSeed.carregar(em);
        SetorPesquisaSeed.carregar(em);
        ExpedicaoSeed.carregar(em);
        PlanoSegurancaSeed.carregar(em);
        EquipamentoSeed.carregar(em);
        UtilizacaoEquipamentoSeed.carregar(em);
        ParticipacaoExpedicaoSeed.carregar(em);
        RelatorioSeed.carregar(em);
        ColetaSeed.carregar(em);
        AmostraSeed.carregar(em);
        AutorizacaoAmbientalSeed.carregar(em);

        System.out.println("Dados inseridos com sucesso!");
    }
}
