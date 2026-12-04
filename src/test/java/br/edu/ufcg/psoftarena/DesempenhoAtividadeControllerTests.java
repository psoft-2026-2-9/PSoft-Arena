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
import br.edu.ufcg.psoftarena.Model.State.Submissao.Falha;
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

import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@DisplayName("Classe de testes da consulta de desempenho de uma atividade")
public class DesempenhoAtividadeControllerTests {

    final String CODIGO_FONTE = "public class Main { public static void main(String[] args) {} }";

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
    Professor outroProfessor;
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
        outroProfessor = salvarProfessor();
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
                .codigo("TURMA-DESEMPENHO-" + contador.incrementAndGet())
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
        return atividadeRepository.save(Atividade.builder()
                .titulo(titulo)
                .descricao("Descrição da " + titulo)
                .prazo(LocalDateTime.now().plusDays(7))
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

    void concluirAtividade() {
        atividade.concluir();
        atividadeRepository.saveAndFlush(atividade);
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

    void falharComErro(Long submissaoId, String erro) {
        Submissao submissao = submissaoRepository.findById(submissaoId).orElseThrow();
        submissao.mudarEstado(new Falha());
        submissaoRepository.saveAndFlush(submissao);

        resultadoModeloRepository.saveAndFlush(ResultadoModelo.builder()
                .submissao(submissao)
                .modelo("grok-2")
                .sucesso(false)
                .erro(erro)
                .dataHora(LocalDateTime.now())
                .build());
    }

    String uriDesempenho(Long professorId, Long atividadeId) {
        return "/professores/" + professorId + "/atividades/" + atividadeId + "/desempenho";
    }

    @Test
    @DisplayName("Consulta o desempenho de uma atividade concluída")
    void deveConsultarDesempenhoDaAtividadeConcluida() throws Exception {
        SubmissaoResponseDto anaV1 = submeter(atividade, ana, "código ana v1");
        SubmissaoResponseDto anaV2 = submeter(atividade, ana, "código ana v2");
        SubmissaoResponseDto brunoV1 = submeter(atividade, bruno, "código bruno v1");
        concluirComNota(anaV1.getId(), 6.0);
        concluirComNota(anaV2.getId(), 8.5);
        concluirComNota(brunoV1.getId(), 7.5);
        submeter(atividade, ana, "código ana v3");
        concluirAtividade();

        driver.perform(get(uriDesempenho(professor.getId(), atividade.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantidade_estudantes").value(3))
                .andExpect(jsonPath("$.quantidade_estudantes_submeteram").value(2))
                .andExpect(jsonPath("$.quantidade_avaliacoes_concluidas").value(2))
                .andExpect(jsonPath("$.media_notas").value(8.0))
                .andExpect(jsonPath("$.maior_nota").value(8.5))
                .andExpect(jsonPath("$.menor_nota").value(7.5))
                .andExpect(jsonPath("$.estudantes.length()").value(3))
                .andExpect(jsonPath("$.estudantes[0].estudante.nome").value("Ana"))
                .andExpect(jsonPath("$.estudantes[0].submissao_id").value(anaV2.getId()))
                .andExpect(jsonPath("$.estudantes[0].versao").value(2))
                .andExpect(jsonPath("$.estudantes[0].status").value("CONCLUIDA"))
                .andExpect(jsonPath("$.estudantes[0].nota").value(8.5))
                .andExpect(jsonPath("$.estudantes[0].resultado.situacao").value("CONCLUIDA"))
                .andExpect(jsonPath("$.estudantes[0].resultado.justificativa")
                        .value("Classes coesas e baixo acoplamento"))
                .andExpect(jsonPath("$.estudantes[0].resultado.evidencias[0]")
                        .value("Arena depende da interface Jogador"))
                .andExpect(jsonPath("$.estudantes[1].estudante.nome").value("Bruno"))
                .andExpect(jsonPath("$.estudantes[1].submissao_id").value(brunoV1.getId()))
                .andExpect(jsonPath("$.estudantes[1].nota").value(7.5))
                .andExpect(jsonPath("$.estudantes[2].estudante.nome").value("Carla"))
                .andExpect(jsonPath("$.estudantes[2].submissao_id").value(nullValue()))
                .andExpect(jsonPath("$.estudantes[2].status").value(nullValue()))
                .andExpect(jsonPath("$.estudantes[2].nota").value(nullValue()))
                .andExpect(jsonPath("$.estudantes[2].resultado").value(nullValue()));
    }

    @Test
    @DisplayName("Não consulta desempenho de atividade ainda aberta")
    void naoDeveConsultarDesempenhoDeAtividadeAberta() throws Exception {
        driver.perform(get(uriDesempenho(professor.getId(), atividade.getId())))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail")
                        .value("Somente atividades concluídas podem ter o desempenho consultado"));
    }

    @Test
    @DisplayName("Retorna 403 para professor que não é responsável pela turma")
    void deveRetornar403ParaProfessorNaoResponsavel() throws Exception {
        driver.perform(get(uriDesempenho(outroProfessor.getId(), atividade.getId())))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.detail").value("Professor não é responsável pela turma"));
    }

    @Test
    @DisplayName("Retorna 404 para professor ou atividade inexistentes")
    void deveRetornar404ParaProfessorOuAtividadeInexistentes() throws Exception {
        driver.perform(get(uriDesempenho(999_999L, atividade.getId())))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Professor não encontrado"));

        driver.perform(get(uriDesempenho(professor.getId(), 999_999L)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Atividade não encontrada"));
    }

    @Test
    @DisplayName("Retorna métricas nulas quando a atividade não tem submissões")
    void deveRetornarMetricasNulasSemSubmissoes() throws Exception {
        concluirAtividade();

        driver.perform(get(uriDesempenho(professor.getId(), atividade.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantidade_estudantes").value(3))
                .andExpect(jsonPath("$.quantidade_estudantes_submeteram").value(0))
                .andExpect(jsonPath("$.quantidade_avaliacoes_concluidas").value(0))
                .andExpect(jsonPath("$.media_notas").value(nullValue()))
                .andExpect(jsonPath("$.maior_nota").value(nullValue()))
                .andExpect(jsonPath("$.menor_nota").value(nullValue()))
                .andExpect(jsonPath("$.estudantes.length()").value(3));
    }

    @Test
    @DisplayName("Mantém estudante removido da turma no desempenho da atividade")
    void deveManterEstudanteRemovidoNoDesempenho() throws Exception {
        Estudante davi = salvarEstudante("Davi");
        matricular(turma, davi);

        SubmissaoResponseDto anaV1 = submeter(atividade, ana, "código ana v1");
        SubmissaoResponseDto daviV1 = submeter(atividade, davi, "código davi v1");
        concluirComNota(anaV1.getId(), 7.0);
        concluirComNota(daviV1.getId(), 9.0);

        turma.getEstudantes().remove(davi);
        turmaRepository.saveAndFlush(turma);
        concluirAtividade();

        driver.perform(get(uriDesempenho(professor.getId(), atividade.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantidade_estudantes").value(4))
                .andExpect(jsonPath("$.quantidade_estudantes_submeteram").value(2))
                .andExpect(jsonPath("$.quantidade_avaliacoes_concluidas").value(2))
                .andExpect(jsonPath("$.media_notas").value(8.0))
                .andExpect(jsonPath("$.maior_nota").value(9.0))
                .andExpect(jsonPath("$.menor_nota").value(7.0))
                .andExpect(jsonPath("$.estudantes[3].estudante.nome").value("Davi"))
                .andExpect(jsonPath("$.estudantes[3].nota").value(9.0));
    }

    @Test
    @DisplayName("Usa a última submissão concluída e ignora falhas posteriores")
    void deveUsarUltimaSubmissaoConcluida() throws Exception {
        SubmissaoResponseDto anaV1 = submeter(atividade, ana, "código ana v1");
        SubmissaoResponseDto anaV2 = submeter(atividade, ana, "código ana v2");
        SubmissaoResponseDto brunoV1 = submeter(atividade, bruno, "código bruno v1");
        SubmissaoResponseDto carlaV1 = submeter(atividade, carla, "código carla v1");
        concluirComNota(anaV1.getId(), 6.0);
        falharComErro(anaV2.getId(), "Falha na comunicação com o modelo grok-2");
        concluirComNota(brunoV1.getId(), 8.0);
        falharComErro(carlaV1.getId(), "Modelo não respondeu");
        concluirAtividade();

        driver.perform(get(uriDesempenho(professor.getId(), atividade.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantidade_estudantes_submeteram").value(3))
                .andExpect(jsonPath("$.quantidade_avaliacoes_concluidas").value(2))
                .andExpect(jsonPath("$.media_notas").value(7.0))
                .andExpect(jsonPath("$.maior_nota").value(8.0))
                .andExpect(jsonPath("$.menor_nota").value(6.0))
                .andExpect(jsonPath("$.estudantes[0].estudante.nome").value("Ana"))
                .andExpect(jsonPath("$.estudantes[0].submissao_id").value(anaV1.getId()))
                .andExpect(jsonPath("$.estudantes[0].versao").value(1))
                .andExpect(jsonPath("$.estudantes[0].status").value("CONCLUIDA"))
                .andExpect(jsonPath("$.estudantes[0].nota").value(6.0))
                .andExpect(jsonPath("$.estudantes[2].estudante.nome").value("Carla"))
                .andExpect(jsonPath("$.estudantes[2].status").value("FALHA"))
                .andExpect(jsonPath("$.estudantes[2].nota").value(nullValue()))
                .andExpect(jsonPath("$.estudantes[2].resultado.situacao").value("FALHA"))
                .andExpect(jsonPath("$.estudantes[2].resultado.erros[0]").value("Modelo não respondeu"));
    }
}
