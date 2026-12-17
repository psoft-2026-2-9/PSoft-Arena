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
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@DisplayName("Classe de testes da consulta de feedbacks da turma pelo professor")
public class FeedbackProfessorControllerTests {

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
    Professor outroProfessor;
    Turma turma;
    Turma outraTurma;
    Estudante ana;
    Estudante bruno;
    Estudante carla;
    Problema problema;
    Estrategia estrategia;
    Atividade atividade;
    Atividade outraAtividade;
    Atividade atividadeOutraTurma;

    @BeforeEach
    void setUp() {
        professor = salvarProfessor();
        outroProfessor = salvarProfessor();
        turma = salvarTurma(professor);
        outraTurma = salvarTurma(outroProfessor);
        ana = salvarEstudante("Ana");
        bruno = salvarEstudante("Bruno");
        carla = salvarEstudante("Carla");
        matricular(turma, ana);
        matricular(turma, bruno);
        matricular(outraTurma, carla);

        problema = salvarProblema();
        estrategia = salvarEstrategia();
        atividade = salvarAtividade(turma, "Atividade A");
        outraAtividade = salvarAtividade(turma, "Atividade B");
        atividadeOutraTurma = salvarAtividade(outraTurma, "Atividade C");
    }

    @Test
    @DisplayName("Lista os feedbacks das atividades da turma do professor")
    void deveListarFeedbacksDaTurmaDoProfessor() throws Exception {
        LocalDateTime agora = LocalDateTime.now();
        Feedback feedbackAna = criarFeedback(
                atividade, ana, "Feedback da Ana", ConcordanciaFeedback.CONCORDA, agora.minusMinutes(2));
        Feedback feedbackBruno = criarFeedback(
                outraAtividade, bruno, "Feedback do Bruno", ConcordanciaFeedback.DISCORDA, agora.minusMinutes(1));
        criarFeedback(
                atividadeOutraTurma, carla, "Feedback da Carla", ConcordanciaFeedback.CONCORDA, agora);

        driver.perform(get(uriFeedbacks(professor.getId(), turma.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(feedbackBruno.getId()))
                .andExpect(jsonPath("$[0].estudante.nome").value("Bruno"))
                .andExpect(jsonPath("$[0].atividade.titulo").value("Atividade B"))
                .andExpect(jsonPath("$[0].comentario").value("Feedback do Bruno"))
                .andExpect(jsonPath("$[0].concordancia").value("DISCORDA"))
                .andExpect(jsonPath("$[0].data_hora").exists())
                .andExpect(jsonPath("$[1].id").value(feedbackAna.getId()))
                .andExpect(jsonPath("$[1].estudante.nome").value("Ana"))
                .andExpect(jsonPath("$[1].atividade.titulo").value("Atividade A"))
                .andExpect(jsonPath("$[1].comentario").value("Feedback da Ana"))
                .andExpect(jsonPath("$[1].concordancia").value("CONCORDA"));
    }

    @Test
    @DisplayName("Retorna 403 quando o professor não é responsável pela turma")
    void deveRejeitarProfessorNaoResponsavel() throws Exception {
        criarFeedback(
                atividade, ana, "Feedback da Ana", ConcordanciaFeedback.CONCORDA, LocalDateTime.now());

        driver.perform(get(uriFeedbacks(outroProfessor.getId(), turma.getId())))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.detail").value("Professor não é responsável pela turma"));
    }

    @Test
    @DisplayName("Retorna 404 para professor ou turma inexistentes")
    void deveRetornar404ParaProfessorOuTurmaInexistentes() throws Exception {
        driver.perform(get(uriFeedbacks(999_999L, turma.getId())))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Professor não encontrado"));

        driver.perform(get(uriFeedbacks(professor.getId(), 999_999L)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Turma não encontrada"));
    }

    @Test
    @DisplayName("Retorna lista vazia quando a turma não tem feedbacks")
    void deveRetornarListaVaziaSemFeedbacks() throws Exception {
        driver.perform(get(uriFeedbacks(professor.getId(), turma.getId())))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }

    @Test
    @DisplayName("Continua listando feedback de estudante removido da turma")
    void deveManterFeedbackDeEstudanteRemovidoDaTurma() throws Exception {
        Feedback feedback = criarFeedback(
                atividade, ana, "Feedback da Ana", ConcordanciaFeedback.CONCORDA, LocalDateTime.now());
        turma.getEstudantes().remove(ana);
        turmaRepository.saveAndFlush(turma);

        driver.perform(get(uriFeedbacks(professor.getId(), turma.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(feedback.getId()))
                .andExpect(jsonPath("$[0].estudante.nome").value("Ana"))
                .andExpect(jsonPath("$[0].atividade.titulo").value("Atividade A"));
    }

    String uriFeedbacks(Long professorId, Long turmaId) {
        return "/professores/" + professorId + "/turmas/" + turmaId + "/feedbacks";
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

    Submissao salvarSubmissao(Atividade atividadeDaSubmissao, Estudante estudante) {
        return submissaoRepository.saveAndFlush(Submissao.builder()
                .estudante(estudante)
                .atividade(atividadeDaSubmissao)
                .versao((int) contador.incrementAndGet())
                .dataHoraSubmissao(LocalDateTime.now())
                .codigoFonte("public class Main {}")
                .estadoSubmissao(new Concluida())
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

    Feedback criarFeedback(
            Atividade atividadeDoFeedback,
            Estudante estudante,
            String comentario,
            ConcordanciaFeedback concordancia,
            LocalDateTime dataHora) {
        Submissao submissao = salvarSubmissao(atividadeDoFeedback, estudante);
        Avaliacao avaliacao = avaliar(submissao);

        return feedbackRepository.saveAndFlush(Feedback.builder()
                .avaliacao(avaliacao)
                .comentario(comentario)
                .concordancia(concordancia)
                .dataHora(dataHora)
                .build());
    }
}
