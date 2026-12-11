package br.edu.ufcg.psoftarena.Service;

import br.edu.ufcg.psoftarena.ENUM.TipoEstrategia;
import br.edu.ufcg.psoftarena.Model.Atividade;
import br.edu.ufcg.psoftarena.Model.Estrategia;
import br.edu.ufcg.psoftarena.Model.Problema;
import br.edu.ufcg.psoftarena.Model.Submissao;
import br.edu.ufcg.psoftarena.Service.Avaliacao.EstrategiaAcoplamentoCoesao;
import br.edu.ufcg.psoftarena.Service.Avaliacao.EstrategiaCodeSmells;
import br.edu.ufcg.psoftarena.Service.Avaliacao.EstrategiaPadroesProjeto;
import br.edu.ufcg.psoftarena.Service.Avaliacao.SeletorEstrategiaAvaliacao;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

class MontadorPromptAvaliacaoTests {

    private MontadorPromptAvaliacao montador() {
        return new MontadorPromptAvaliacao(new SeletorEstrategiaAvaliacao(List.of(
                new EstrategiaCodeSmells(),
                new EstrategiaAcoplamentoCoesao(),
                new EstrategiaPadroesProjeto())));
    }

    private Submissao submissao(TipoEstrategia tipo, List<String> requisitosFuncionais,
                                List<String> requisitosDeProjeto) {
        Problema problema = Problema.builder().titulo("Problema").descricao("Descrição")
                .requisitosFuncionais(requisitosFuncionais).requisitosDeProjeto(requisitosDeProjeto).build();
        Estrategia estrategia = Estrategia.builder()
                .nome("Estratégia personalizada")
                .tipo(tipo)
                .prompt("Analise o código submetido.")
                .build();
        return Submissao.builder().codigoFonte("class Main {}")
                .atividade(Atividade.builder().problema(problema).estrategia(estrategia).build()).build();
    }

    @Test
    void representaRequisitosAusentesSemInterromperMontagem() {
        Submissao submissao = submissao(
                TipoEstrategia.BAIXO_ACOPLAMENTO_ALTA_COESAO_PRINCIPIOS, null, List.of());

        String prompt = montador().montar(submissao);

        assertTrue(prompt.contains("Requisitos funcionais:\n- Nenhum"));
        assertTrue(prompt.contains("Requisitos de projeto:\n- Nenhum"));
        assertTrue(prompt.contains("Analise o código submetido."));
        assertTrue(prompt.contains("class Main {}"));
    }

    @Test
    void usaOrientacaoEspecificaDeCodeSmells() {
        String prompt = montador().montar(submissao(
                TipoEstrategia.CODE_SMELLS, List.of("Cadastrar jogador"), List.of("Usar Spring")));

        assertTrue(prompt.contains("code smells"));
        assertTrue(prompt.contains("Analise o código submetido."));
        assertTrue(prompt.contains("- Cadastrar jogador"));
        assertTrue(prompt.contains("- Usar Spring"));
    }

    @Test
    void usaOrientacaoEspecificaDeAcoplamentoECoesao() {
        String prompt = montador().montar(submissao(
                TipoEstrategia.BAIXO_ACOPLAMENTO_ALTA_COESAO_PRINCIPIOS,
                List.of("Cadastrar jogador"), List.of("Usar Spring")));

        assertTrue(prompt.contains("baixo acoplamento, alta coesão"));
        assertTrue(prompt.contains("Analise o código submetido."));
        assertTrue(prompt.contains("- Cadastrar jogador"));
        assertTrue(prompt.contains("- Usar Spring"));
    }

    @Test
    void usaOrientacaoEspecificaDePadroesDeProjeto() {
        String prompt = montador().montar(submissao(
                TipoEstrategia.APLICACAO_PADROES_PROJETO,
                List.of("Cadastrar jogador"), List.of("Usar Spring")));

        assertTrue(prompt.contains("aplicação de padrões de projeto"));
        assertTrue(prompt.contains("Analise o código submetido."));
        assertTrue(prompt.contains("- Cadastrar jogador"));
        assertTrue(prompt.contains("- Usar Spring"));
    }
}
