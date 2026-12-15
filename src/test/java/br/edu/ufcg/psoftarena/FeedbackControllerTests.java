package br.edu.ufcg.psoftarena;

import br.edu.ufcg.psoftarena.ENUM.ConcordanciaFeedback;
import br.edu.ufcg.psoftarena.ENUM.StatusProblema;
import br.edu.ufcg.psoftarena.ENUM.StatusTurma;
import br.edu.ufcg.psoftarena.ENUM.TipoEstrategia;
import br.edu.ufcg.psoftarena.Model.Atividade;
import br.edu.ufcg.psoftarena.Model.Avaliacao;
import br.edu.ufcg.psoftarena.Model.Estrategia;
import br.edu.ufcg.psoftarena.Model.Estudante;
import br.edu.ufcg.psoftarena.Model.Feedback;
import br.edu.ufcg.psoftarena.Model.Problema;
import br.edu.ufcg.psoftarena.Model.Professor;
import br.edu.ufcg.psoftarena.Model.State.Submissao.Concluida;
import br.edu.ufcg.psoftarena.Model.State.Submissao.EmFila;
import br.edu.ufcg.psoftarena.Model.State.Submissao.EstadoSubmissao;
import br.edu.ufcg.psoftarena.Model.State.Submissao.Falha;
import br.edu.ufcg.psoftarena.Model.Submissao;
import br.edu.ufcg.psoftarena.Model.Turma;
import br.edu.ufcg.psoftarena.Repository.AtividadeRepository;
import br.edu.ufcg.psoftarena.Repository.AvaliacaoRepository;
import br.edu.ufcg.psoftarena.Repository.EstrategiaRepository;
import br.edu.ufcg.psoftarena.Repository.EstudanteRepository;
import br.edu.ufcg.psoftarena.Repository.FeedbackRepository;
import br.edu.ufcg.psoftarena.Repository.ProblemaRepository;
import br.edu.ufcg.psoftarena.Repository.ProfessorRepository;
import br.edu.ufcg.psoftarena.Repository.SubmissaoRepository;
import br.edu.ufcg.psoftarena.Repository.TurmaRepository;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@DisplayName("Classe de testes do feedback enviado pelo estudante")
public class FeedbackControllerTests {

    final AtomicLong contador = new AtomicLong();

    @Autowired
    MockMvc driver;

    @Autowired
    FeedbackRepository feedbackRepository;

    @Autowired
    SubmissaoRepository submissaoRepository;

    @Autowired
    AvaliacaoRepository avaliacaoRepository;

    @Autowired
    AtividadeRepository atividadeRepository;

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

    Professor professor;
    Turma turma;
    Estudante ana;
    Estudante bruno;
    Estudante foraDaTurma;
    Problema problema;
    Estrategia estrategia;
    Atividade atividade;
    Atividade outraAtividade;

    @BeforeEach
    void setUp() {
        professor = salvarProfessor();
        turma = salvarTurma(professor);
        ana = salvarEstudante("Ana");
        bruno = salvarEstudante("Bruno");
        foraDaTurma = salvarEstudante("Carla");
        matricular(turma, ana);
        matricular(turma, bruno);

        problema = salvarProblema();
        estrategia = salvarEstrategia();
        atividade = salvarAtividade(turma, "Atividade A");
        outraAtividade = salvarAtividade(turma, "Atividade B");
    }

    @Test
    @DisplayName("Envia feedback para uma avaliação concluída")
    void deveEnviarFeedbackParaAvaliacaoConcluida() throws Exception {
        Submissao submissao = salvarSubmissao(atividade, ana, new Concluida());
        Avaliacao avaliacao = avaliar(submissao);

        driver.perform(post(uriFeedbacks(atividade.getId(), submissao.getId()))
                        .param("estudanteId", ana.getId().toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpoFeedback("A nota faz sentido", "CONCORDA")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.avaliacao_id").value(avaliacao.getId()))
                .andExpect(jsonPath("$.submissao_id").value(submissao.getId()))
                .andExpect(jsonPath("$.estudante.id").value(ana.getId()))
                .andExpect(jsonPath("$.estudante.nome").value("Ana"))
                .andExpect(jsonPath("$.atividade.id").value(atividade.getId()))
                .andExpect(jsonPath("$.atividade.titulo").value("Atividade A"))
                .andExpect(jsonPath("$.comentario").value("A nota faz sentido"))
                .andExpect(jsonPath("$.concordancia").value("CONCORDA"))
                .andExpect(jsonPath("$.data_hora").exists());

        List<Feedback> feedbacks = feedbackRepository.findAll();
        assertEquals(1, feedbacks.size());
        assertEquals(avaliacao.getId(), feedbacks.get(0).getAvaliacao().getId());
    }

    @Test
    @DisplayName("Permite múltiplos feedbacks e mantém o histórico em ordem decrescente")
    void devePermitirMultiplosFeedbacksEManterHistorico() throws Exception {
        Submissao submissao = salvarSubmissao(atividade, ana, new Concluida());
        avaliar(submissao);
        String uri = uriFeedbacks(atividade.getId(), submissao.getId());

        driver.perform(post(uri)
                        .param("estudanteId", ana.getId().toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpoFeedback("Primeiro feedback", "CONCORDA")))
                .andExpect(status().isCreated());

        driver.perform(post(uri)
                        .param("estudanteId", ana.getId().toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpoFeedback("Segundo feedback", "DISCORDA")))
                .andExpect(status().isCreated());

        driver.perform(get(uri).param("estudanteId", ana.getId().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].comentario").value("Segundo feedback"))
                .andExpect(jsonPath("$[0].concordancia").value("DISCORDA"))
                .andExpect(jsonPath("$[1].comentario").value("Primeiro feedback"))
                .andExpect(jsonPath("$[1].concordancia").value("CONCORDA"));
    }

    @Test
    @DisplayName("Rejeita feedback antes da conclusão da avaliação")
    void deveRejeitarFeedbackAntesDaConclusao() throws Exception {
        Submissao emFila = salvarSubmissao(atividade, ana, new EmFila());
        Submissao comFalha = salvarSubmissao(outraAtividade, bruno, new Falha());

        driver.perform(post(uriFeedbacks(atividade.getId(), emFila.getId()))
                        .param("estudanteId", ana.getId().toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpoFeedback("Feedback antecipado", "CONCORDA")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(
                        "Feedback só pode ser enviado após a conclusão da avaliação"));

        driver.perform(post(uriFeedbacks(outraAtividade.getId(), comFalha.getId()))
                        .param("estudanteId", bruno.getId().toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpoFeedback("Feedback em falha", "DISCORDA")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(
                        "Feedback só pode ser enviado após a conclusão da avaliação"));

        assertEquals(0, feedbackRepository.count());
    }

    @Test
    @DisplayName("Rejeita feedback de submissão pertencente a outro estudante")
    void deveRejeitarSubmissaoDeOutroEstudante() throws Exception {
        Submissao submissaoDoBruno = salvarSubmissao(atividade, bruno, new Concluida());
        avaliar(submissaoDoBruno);

        driver.perform(post(uriFeedbacks(atividade.getId(), submissaoDoBruno.getId()))
                        .param("estudanteId", ana.getId().toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpoFeedback("Feedback indevido", "CONCORDA")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Submissão não encontrada"));

        assertEquals(0, feedbackRepository.count());
    }

    @Test
    @DisplayName("Rejeita feedback de estudante que não pertence à turma")
    void deveRejeitarEstudanteForaDaTurma() throws Exception {
        Submissao submissao = salvarSubmissao(atividade, foraDaTurma, new Concluida());
        avaliar(submissao);

        driver.perform(post(uriFeedbacks(atividade.getId(), submissao.getId()))
                        .param("estudanteId", foraDaTurma.getId().toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpoFeedback("Feedback fora da turma", "CONCORDA")))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.detail").value("Estudante não pertence à turma"));

        assertEquals(0, feedbackRepository.count());
    }

    @Test
    @DisplayName("Valida comentário e concordância obrigatórios")
    void deveValidarCamposObrigatorios() throws Exception {
        Submissao submissao = salvarSubmissao(atividade, ana, new Concluida());
        avaliar(submissao);
        String uri = uriFeedbacks(atividade.getId(), submissao.getId());

        driver.perform(post(uri)
                        .param("estudanteId", ana.getId().toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpoFeedback("   ", "CONCORDA")))
                .andExpect(status().isBadRequest());

        driver.perform(post(uri)
                        .param("estudanteId", ana.getId().toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"comentario\":\"Sem concordância\"}"))
                .andExpect(status().isBadRequest());

        assertEquals(0, feedbackRepository.count());
    }

    @Test
    @DisplayName("Lista apenas os feedbacks do próprio estudante")
    void deveListarApenasFeedbacksDoEstudante() throws Exception {
        Submissao submissaoAna = salvarSubmissao(atividade, ana, new Concluida());
        Avaliacao avaliacaoAna = avaliar(submissaoAna);
        salvarFeedback(avaliacaoAna, "Feedback da Ana", ConcordanciaFeedback.CONCORDA);

        Submissao submissaoBruno = salvarSubmissao(atividade, bruno, new Concluida());
        Avaliacao avaliacaoBruno = avaliar(submissaoBruno);
        salvarFeedback(avaliacaoBruno, "Feedback do Bruno", ConcordanciaFeedback.DISCORDA);

        driver.perform(get(uriFeedbacks(atividade.getId(), submissaoAna.getId()))
                        .param("estudanteId", ana.getId().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].comentario").value("Feedback da Ana"))
                .andExpect(jsonPath("$[0].estudante.nome").value("Ana"));
    }

    @Test
    @DisplayName("Retorna lista vazia quando não há feedback")
    void deveRetornarListaVaziaQuandoNaoHouverFeedback() throws Exception {
        Submissao submissao = salvarSubmissao(atividade, ana, new Concluida());
        avaliar(submissao);

        driver.perform(get(uriFeedbacks(atividade.getId(), submissao.getId()))
                        .param("estudanteId", ana.getId().toString()))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }

    @Test
    @DisplayName("Retorna 404 para atividade inexistente")
    void deveRetornar404ParaAtividadeInexistente() throws Exception {
        Submissao submissao = salvarSubmissao(atividade, ana, new Concluida());
        avaliar(submissao);

        driver.perform(post(uriFeedbacks(999_999L, submissao.getId()))
                        .param("estudanteId", ana.getId().toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpoFeedback("Feedback sem atividade", "CONCORDA")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Atividade não encontrada"));
    }

    String uriFeedbacks(Long atividadeId, Long submissaoId) {
        return "/atividades/" + atividadeId + "/submissoes/" + submissaoId + "/avaliacao/feedbacks";
    }

    String corpoFeedback(String comentario, String concordancia) {
        return "{\"comentario\":\"" + comentario + "\",\"concordancia\":\"" + concordancia + "\"}";
    }

    Professor salvarProfessor() {
        return professorRepository.saveAndFlush(Professor.builder()
                .nome("Professor " + contador.incrementAndGet())
                .build());
    }

    Turma salvarTurma(Professor professorResponsavel) {
        return turmaRepository.saveAndFlush(Turma.builder()
                .nome("Turma " + contador.incrementAndGet())
                .codigo("TURMA-" + contador.incrementAndGet())
                .periodoLetivo("2026.2")
                .professor(professorResponsavel)
                .status(StatusTurma.ATIVA)
                .build());
    }

    Estudante salvarEstudante(String nome) {
        long numero = contador.incrementAndGet();
        return estudanteRepository.saveAndFlush(Estudante.builder()
                .nome(nome)
                .matricula("2026" + numero)
                .email("estudante" + numero + "@ufcg.edu.br")
                .build());
    }

    void matricular(Turma turmaDaMatricula, Estudante estudante) {
        turmaDaMatricula.getEstudantes().add(estudante);
        turmaRepository.saveAndFlush(turmaDaMatricula);
    }

    Problema salvarProblema() {
        return problemaRepository.saveAndFlush(Problema.builder()
                .titulo("Arena")
                .descricao("Descrição do problema")
                .requisitosFuncionais(List.of("Cadastrar jogador"))
                .requisitosDeProjeto(List.of("Usar Spring"))
                .status(StatusProblema.ATIVO)
                .build());
    }

    Estrategia salvarEstrategia() {
        return estrategiaRepository.saveAndFlush(Estrategia.builder()
                .nome("Code Smells Básico")
                .tipo(TipoEstrategia.CODE_SMELLS)
                .descricao("Avalia a presença de code smells")
                .prompt("Analise o código e identifique code smells.")
                .build());
    }

    Atividade salvarAtividade(Turma turmaDaAtividade, String titulo) {
        return atividadeRepository.saveAndFlush(Atividade.builder()
                .titulo(titulo)
                .descricao("Descrição da " + titulo)
                .prazo(LocalDateTime.now().plusDays(7))
                .turma(turmaDaAtividade)
                .problema(problema)
                .estrategia(estrategia)
                .llmModelo("grok-2")
                .llmUrlApi("https://api.x.ai/v1")
                .llmChaveApiCriptografada("chave")
                .build());
    }

    Submissao salvarSubmissao(Atividade atividadeDaSubmissao, Estudante estudante, EstadoSubmissao estado) {
        return submissaoRepository.saveAndFlush(Submissao.builder()
                .estudante(estudante)
                .atividade(atividadeDaSubmissao)
                .versao((int) contador.incrementAndGet())
                .dataHoraSubmissao(LocalDateTime.now())
                .codigoFonte("public class Main {}")
                .estadoSubmissao(estado)
                .build());
    }

    Avaliacao avaliar(Submissao submissao) {
        return avaliacaoRepository.saveAndFlush(Avaliacao.builder()
                .submissao(submissao)
                .nota(8.5)
                .justificativa("Boa solução")
                .evidencias(List.of("Baixo acoplamento"))
                .dataHora(LocalDateTime.now())
                .build());
    }

    Feedback salvarFeedback(
            Avaliacao avaliacao,
            String comentario,
            ConcordanciaFeedback concordancia) {
        return feedbackRepository.saveAndFlush(Feedback.builder()
                .avaliacao(avaliacao)
                .comentario(comentario)
                .concordancia(concordancia)
                .dataHora(LocalDateTime.now())
                .build());
    }
}
