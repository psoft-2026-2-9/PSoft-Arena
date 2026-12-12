package br.edu.ufcg.psoftarena;

import br.edu.ufcg.psoftarena.DTO.SubmissaoPostDto;
import br.edu.ufcg.psoftarena.DTO.SubmissaoResponseDto;
import br.edu.ufcg.psoftarena.ENUM.StatusProblema;
import br.edu.ufcg.psoftarena.ENUM.StatusTurma;
import br.edu.ufcg.psoftarena.ENUM.TipoEstrategia;
import br.edu.ufcg.psoftarena.Model.Atividade;
import br.edu.ufcg.psoftarena.Model.Avaliacao;
import br.edu.ufcg.psoftarena.Model.Estrategia;
import br.edu.ufcg.psoftarena.Model.Estudante;
import br.edu.ufcg.psoftarena.Model.Problema;
import br.edu.ufcg.psoftarena.Model.Professor;
import br.edu.ufcg.psoftarena.Model.ResultadoModelo;
import br.edu.ufcg.psoftarena.Model.State.Atividade.AtividadeAberta;
import br.edu.ufcg.psoftarena.Model.State.Submissao.Concluida;
import br.edu.ufcg.psoftarena.Model.Submissao;
import br.edu.ufcg.psoftarena.Model.Turma;
import br.edu.ufcg.psoftarena.Repository.AtividadeRepository;
import br.edu.ufcg.psoftarena.Repository.AvaliacaoRepository;
import br.edu.ufcg.psoftarena.Repository.EstrategiaRepository;
import br.edu.ufcg.psoftarena.Repository.EstudanteRepository;
import br.edu.ufcg.psoftarena.Repository.HistoricoEstadoSubmissaoRepository;
import br.edu.ufcg.psoftarena.Repository.ProblemaRepository;
import br.edu.ufcg.psoftarena.Repository.ProfessorRepository;
import br.edu.ufcg.psoftarena.Repository.ResultadoModeloRepository;
import br.edu.ufcg.psoftarena.Repository.SubmissaoRepository;
import br.edu.ufcg.psoftarena.Repository.TurmaRepository;
import br.edu.ufcg.psoftarena.Service.EnfileiradorSubmissoes;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.encrypt.TextEncryptor;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
abstract class DesempenhoTestBase {

    final AtomicLong contador = new AtomicLong();

    @Autowired
    MockMvc driver;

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
    EnfileiradorSubmissoes enfileiradorSubmissoes;

    ObjectMapper objectMapper = new ObjectMapper();

    Professor professor;
    Turma turma;
    Estudante ana;
    Estudante bruno;
    Estudante carla;
    Problema problema;
    Estrategia estrategia;
    Atividade atividade;

    @BeforeEach
    void setUp() {
        professor = salvarProfessor();
        turma = salvarTurma(professor);
        ana = salvarEstudante("Ana");
        bruno = salvarEstudante("Bruno");
        carla = salvarEstudante("Carla");
        matricular(turma, ana);
        matricular(turma, bruno);
        matricular(turma, carla);

        problema = salvarProblema();
        estrategia = salvarEstrategia();
        atividade = salvarAtividade(turma, "Atividade A");
    }

    @AfterEach
    void tearDown() {
        resultadoModeloRepository.deleteAll();
        avaliacaoRepository.deleteAll();
        historicoRepository.deleteAll();
        submissaoRepository.deleteAll();
        atividadeRepository.deleteAll();
        turmaRepository.deleteAll();
        estudanteRepository.deleteAll();
        problemaRepository.deleteAll();
        estrategiaRepository.deleteAll();
        professorRepository.deleteAll();
    }

    Professor salvarProfessor() {
        return professorRepository.save(Professor.builder()
                .nome("Professor " + contador.incrementAndGet())
                .build());
    }

    Turma salvarTurma(Professor professorResponsavel) {
        return turmaRepository.save(Turma.builder()
                .nome("Turma A")
                .codigo("TURMA-DESEMPENHO-ESTUDANTE-" + contador.incrementAndGet())
                .periodoLetivo("2026.2")
                .professor(professorResponsavel)
                .status(StatusTurma.ATIVA)
                .build());
    }

    Estudante salvarEstudante(String nome) {
        long numero = contador.incrementAndGet();
        return estudanteRepository.save(Estudante.builder()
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
        return problemaRepository.save(Problema.builder()
                .titulo("Arena")
                .descricao("Descrição do problema")
                .requisitosFuncionais(List.of("Cadastrar jogador"))
                .requisitosDeProjeto(List.of("Usar Spring"))
                .status(StatusProblema.ATIVO)
                .build());
    }

    Estrategia salvarEstrategia() {
        return estrategiaRepository.save(Estrategia.builder()
                .nome("Code Smells Básico")
                .tipo(TipoEstrategia.CODE_SMELLS)
                .descricao("Avalia a presença de code smells")
                .prompt("Analise o código e identifique code smells.")
                .build());
    }

    Atividade salvarAtividade(Turma turmaDaAtividade, String titulo) {
        return salvarAtividade(turmaDaAtividade, titulo, LocalDateTime.now().plusDays(7));
    }

    Atividade salvarAtividade(Turma turmaDaAtividade, String titulo, LocalDateTime prazo) {
        return atividadeRepository.save(Atividade.builder()
                .titulo(titulo)
                .descricao("Descrição da " + titulo)
                .prazo(prazo)
                .status(new AtividadeAberta())
                .turma(turmaDaAtividade)
                .problema(problema)
                .estrategia(estrategia)
                .llmModelo("grok-2")
                .llmUrlApi("https://api.x.ai/v1")
                .llmChaveApiCriptografada(textEncryptor.encrypt("sk-test"))
                .build());
    }

    SubmissaoResponseDto submeter(Atividade atividadeDaSubmissao, Estudante estudante, String codigoFonte)
            throws Exception {
        String corpo = objectMapper.writeValueAsString(SubmissaoPostDto.builder()
                .estudanteId(estudante.getId())
                .codigoFonte(codigoFonte)
                .build());

        String resposta = driver.perform(post("/atividades/" + atividadeDaSubmissao.getId() + "/submissoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        return objectMapper.readValue(resposta, SubmissaoResponseDto.class);
    }

    void concluirComNota(Long submissaoId, double nota) {
        Submissao submissao = submissaoRepository.findById(submissaoId).orElseThrow();
        submissao.mudarEstado(new Concluida());
        submissaoRepository.saveAndFlush(submissao);

        avaliacaoRepository.saveAndFlush(Avaliacao.builder()
                .submissao(submissao)
                .nota(nota)
                .justificativa("Classes coesas e baixo acoplamento")
                .evidencias(List.of("Arena depende da interface Jogador"))
                .dataHora(LocalDateTime.now())
                .build());
    }
}
