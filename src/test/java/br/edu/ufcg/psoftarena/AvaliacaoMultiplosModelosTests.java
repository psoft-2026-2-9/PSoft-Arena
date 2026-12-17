package br.edu.ufcg.psoftarena;

import br.edu.ufcg.psoftarena.Client.ClienteLlm;
import br.edu.ufcg.psoftarena.Client.ConfiguracaoLlm;
import br.edu.ufcg.psoftarena.ENUM.StatusProblema;
import br.edu.ufcg.psoftarena.ENUM.StatusTurma;
import br.edu.ufcg.psoftarena.ENUM.TipoEstrategia;
import br.edu.ufcg.psoftarena.Exception.FalhaAvaliacaoException;
import br.edu.ufcg.psoftarena.Model.Atividade;
import br.edu.ufcg.psoftarena.Model.Avaliacao;
import br.edu.ufcg.psoftarena.Model.Estrategia;
import br.edu.ufcg.psoftarena.Model.Estudante;
import br.edu.ufcg.psoftarena.Model.ModeloLlm;
import br.edu.ufcg.psoftarena.Model.Problema;
import br.edu.ufcg.psoftarena.Model.Professor;
import br.edu.ufcg.psoftarena.Model.ResultadoModelo;
import br.edu.ufcg.psoftarena.Model.State.Atividade.AtividadeAberta;
import br.edu.ufcg.psoftarena.Model.State.Submissao.Concluida;
import br.edu.ufcg.psoftarena.Model.State.Submissao.EmFila;
import br.edu.ufcg.psoftarena.Model.State.Submissao.Falha;
import br.edu.ufcg.psoftarena.Model.Submissao;
import br.edu.ufcg.psoftarena.Model.Turma;
import br.edu.ufcg.psoftarena.Repository.AtividadeRepository;
import br.edu.ufcg.psoftarena.Repository.AvaliacaoRepository;
import br.edu.ufcg.psoftarena.Repository.EstrategiaRepository;
import br.edu.ufcg.psoftarena.Repository.EstudanteRepository;
import br.edu.ufcg.psoftarena.Repository.HistoricoEstadoSubmissaoRepository;
import br.edu.ufcg.psoftarena.Repository.ModeloLlmRepository;
import br.edu.ufcg.psoftarena.Repository.ProblemaRepository;
import br.edu.ufcg.psoftarena.Repository.ProfessorRepository;
import br.edu.ufcg.psoftarena.Repository.ResultadoModeloRepository;
import br.edu.ufcg.psoftarena.Repository.SubmissaoRepository;
import br.edu.ufcg.psoftarena.Repository.TurmaRepository;
import br.edu.ufcg.psoftarena.Service.AvaliacaoService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.encrypt.TextEncryptor;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.when;

@SpringBootTest
@DisplayName("Classe de testes da avaliação com múltiplos modelos de LLM (US18)")
class AvaliacaoMultiplosModelosTests {

    final AtomicLong contador = new AtomicLong();

    @Autowired
    AvaliacaoService avaliacaoService;

    @Autowired
    SubmissaoRepository submissaoRepository;

    @Autowired
    AvaliacaoRepository avaliacaoRepository;

    @Autowired
    ResultadoModeloRepository resultadoModeloRepository;

    @Autowired
    HistoricoEstadoSubmissaoRepository historicoRepository;

    @Autowired
    AtividadeRepository atividadeRepository;

    @Autowired
    ModeloLlmRepository modeloLlmRepository;

    @Autowired
    TurmaRepository turmaRepository;

    @Autowired
    EstudanteRepository estudanteRepository;

    @Autowired
    ProblemaRepository problemaRepository;

    @Autowired
    EstrategiaRepository estrategiaRepository;

    @Autowired
    ProfessorRepository professorRepository;

    @Autowired
    TextEncryptor textEncryptor;

    @MockitoBean
    ClienteLlm clienteLlm;

    @AfterEach
    void tearDown() {
        resultadoModeloRepository.deleteAll();
        avaliacaoRepository.deleteAll();
        historicoRepository.deleteAll();
        submissaoRepository.deleteAll();
        atividadeRepository.deleteAll();
        modeloLlmRepository.deleteAll();
        turmaRepository.deleteAll();
        estudanteRepository.deleteAll();
        problemaRepository.deleteAll();
        estrategiaRepository.deleteAll();
        professorRepository.deleteAll();
    }

    private Submissao criarSubmissaoComDoisModelos() {
        long n = contador.incrementAndGet();
        Professor professor = professorRepository.save(Professor.builder().nome("Prof " + n).build());
        Estudante estudante = estudanteRepository.save(Estudante.builder()
                .nome("Estudante " + n)
                .matricula("2026" + n)
                .email("est" + n + "@ufcg.edu.br")
                .build());
        Turma turma = Turma.builder()
                .nome("Turma " + n)
                .codigo("T-" + n)
                .periodoLetivo("2026.2")
                .professor(professor)
                .status(StatusTurma.ATIVA)
                .build();
        turma.getEstudantes().add(estudante);
        turma = turmaRepository.save(turma);

        Problema problema = problemaRepository.save(Problema.builder()
                .titulo("Arena")
                .descricao("Descrição")
                .requisitosFuncionais(List.of("RF1"))
                .requisitosDeProjeto(List.of("RP1"))
                .status(StatusProblema.ATIVO)
                .build());
        Estrategia estrategia = estrategiaRepository.save(Estrategia.builder()
                .nome("Coesão")
                .tipo(TipoEstrategia.BAIXO_ACOPLAMENTO_ALTA_COESAO_PRINCIPIOS)
                .descricao("Avalia coesão")
                .prompt("Avalie a coesão.")
                .build());
        ModeloLlm modeloAdicional = modeloLlmRepository.save(ModeloLlm.builder()
                .nome("modelo-extra")
                .urlApi("https://extra.llm/v1")
                .chaveApiCriptografada(textEncryptor.encrypt("sk-extra"))
                .build());

        Atividade atividade = Atividade.builder()
                .titulo("Atividade " + n)
                .descricao("Descrição")
                .prazo(LocalDateTime.now().plusDays(5))
                .status(new AtividadeAberta())
                .turma(turma)
                .problema(problema)
                .estrategia(estrategia)
                .llmModelo("modelo-padrao")
                .llmUrlApi("https://padrao.llm/v1")
                .llmChaveApiCriptografada(textEncryptor.encrypt("sk-padrao"))
                .build();
        atividade.adicionarModeloLlm(modeloAdicional);
        atividade = atividadeRepository.save(atividade);

        return submissaoRepository.save(Submissao.builder()
                .atividade(atividade)
                .estudante(estudante)
                .versao(1)
                .codigoFonte("public class Arena {}")
                .dataHoraSubmissao(LocalDateTime.now())
                .estadoSubmissao(new EmFila())
                .build());
    }

    @Test
    void deveAvaliarComTodosOsModelosRegistrarResultadosEComporAvaliacaoFinal() {
        Submissao submissao = criarSubmissaoComDoisModelos();

        when(clienteLlm.enviarPrompt(
                argThat((ConfiguracaoLlm cfg) -> cfg != null && "modelo-padrao".equals(cfg.getModelo())),
                anyString()))
                .thenReturn("""
                        {"nota": 8.0, "justificativa": "Justificativa padrão", "evidencias": ["Evidência 1"]}
                        """);
        when(clienteLlm.enviarPrompt(
                argThat((ConfiguracaoLlm cfg) -> cfg != null && "modelo-extra".equals(cfg.getModelo())),
                anyString()))
                .thenReturn("""
                        {"nota": 9.0, "justificativa": "Justificativa extra", "evidencias": ["Evidência 2"]}
                        """);

        avaliacaoService.avaliarSubmissao(submissao.getId());

        Submissao atualizada = submissaoRepository.findById(submissao.getId()).orElseThrow();
        assertInstanceOf(Concluida.class, atualizada.getEstadoSubmissao());

        List<ResultadoModelo> resultados = resultadoModeloRepository.findBySubmissaoIdOrderByIdAsc(submissao.getId());
        assertEquals(2, resultados.size());
        assertTrue(resultados.stream().allMatch(ResultadoModelo::isSucesso));
        assertEquals("modelo-padrao", resultados.get(0).getModelo());
        assertEquals("modelo-extra", resultados.get(1).getModelo());

        Avaliacao avaliacao = avaliacaoRepository.findBySubmissaoId(submissao.getId()).orElseThrow();
        assertEquals(8.5, avaliacao.getNota());
        assertEquals("Justificativa padrão\n\nJustificativa extra", avaliacao.getJustificativa());
        assertEquals(List.of("Evidência 1", "Evidência 2"), avaliacao.getEvidencias());
    }

    @Test
    void deveRegistrarFalhaEImpedirConclusaoQuandoUmDosModelosFalhar() {
        Submissao submissao = criarSubmissaoComDoisModelos();

        when(clienteLlm.enviarPrompt(
                argThat((ConfiguracaoLlm cfg) -> cfg != null && "modelo-padrao".equals(cfg.getModelo())),
                anyString()))
                .thenReturn("""
                        {"nota": 8.0, "justificativa": "OK", "evidencias": ["E1"]}
                        """);
        when(clienteLlm.enviarPrompt(
                argThat((ConfiguracaoLlm cfg) -> cfg != null && "modelo-extra".equals(cfg.getModelo())),
                anyString()))
                .thenThrow(new FalhaAvaliacaoException("Erro na API do modelo extra"));

        avaliacaoService.avaliarSubmissao(submissao.getId());

        Submissao atualizada = submissaoRepository.findById(submissao.getId()).orElseThrow();
        assertInstanceOf(Falha.class, atualizada.getEstadoSubmissao());

        List<ResultadoModelo> resultados = resultadoModeloRepository.findBySubmissaoIdOrderByIdAsc(submissao.getId());
        assertEquals(2, resultados.size());
        assertTrue(resultados.get(0).isSucesso());
        assertFalse(resultados.get(1).isSucesso());
        assertEquals("Erro na API do modelo extra", resultados.get(1).getErro());

        assertTrue(avaliacaoRepository.findBySubmissaoId(submissao.getId()).isEmpty());
    }

    @Test
    void deveRegistrarFalhaPorModeloQuandoOcorrerExcecaoInesperada() {
        Submissao submissao = criarSubmissaoComDoisModelos();

        when(clienteLlm.enviarPrompt(
                argThat((ConfiguracaoLlm cfg) -> cfg != null && "modelo-padrao".equals(cfg.getModelo())),
                anyString()))
                .thenReturn("""
                        {"nota": 8.0, "justificativa": "OK", "evidencias": ["E1"]}
                        """);
        when(clienteLlm.enviarPrompt(
                argThat((ConfiguracaoLlm cfg) -> cfg != null && "modelo-extra".equals(cfg.getModelo())),
                anyString()))
                .thenThrow(new IllegalStateException("Erro inesperado de rede"));

        avaliacaoService.avaliarSubmissao(submissao.getId());

        Submissao atualizada = submissaoRepository.findById(submissao.getId()).orElseThrow();
        assertInstanceOf(Falha.class, atualizada.getEstadoSubmissao());

        List<ResultadoModelo> resultados = resultadoModeloRepository.findBySubmissaoIdOrderByIdAsc(submissao.getId());
        assertEquals(2, resultados.size());
        assertEquals("modelo-padrao", resultados.get(0).getModelo());
        assertTrue(resultados.get(0).isSucesso());
        assertEquals("modelo-extra", resultados.get(1).getModelo());
        assertFalse(resultados.get(1).isSucesso());
        assertTrue(resultados.get(1).getErro().contains("Falha inesperada"));
        assertTrue(resultados.get(1).getErro().contains("Erro inesperado de rede"));

        assertTrue(avaliacaoRepository.findBySubmissaoId(submissao.getId()).isEmpty());
    }
}
