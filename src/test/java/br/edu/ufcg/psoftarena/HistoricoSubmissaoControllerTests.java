package br.edu.ufcg.psoftarena;

import br.edu.ufcg.psoftarena.DTO.SubmissaoPostDto;
import br.edu.ufcg.psoftarena.DTO.SubmissaoResponseDto;
import br.edu.ufcg.psoftarena.ENUM.StatusProblema;
import br.edu.ufcg.psoftarena.ENUM.StatusTurma;
import br.edu.ufcg.psoftarena.ENUM.TipoEstrategia;
import br.edu.ufcg.psoftarena.Model.Avaliacao;
import br.edu.ufcg.psoftarena.Model.Atividade;
import br.edu.ufcg.psoftarena.Model.Estrategia;
import br.edu.ufcg.psoftarena.Model.Estudante;
import br.edu.ufcg.psoftarena.Model.Problema;
import br.edu.ufcg.psoftarena.Model.Professor;
import br.edu.ufcg.psoftarena.Model.Submissao;
import br.edu.ufcg.psoftarena.Model.Turma;
import br.edu.ufcg.psoftarena.Model.State.Atividade.AtividadeAberta;
import br.edu.ufcg.psoftarena.Model.State.Submissao.Concluida;
import br.edu.ufcg.psoftarena.Model.State.Submissao.EstadoSubmissao;
import br.edu.ufcg.psoftarena.Model.State.Submissao.Falha;
import br.edu.ufcg.psoftarena.Repository.AtividadeRepository;
import br.edu.ufcg.psoftarena.Repository.AvaliacaoRepository;
import br.edu.ufcg.psoftarena.Repository.EstrategiaRepository;
import br.edu.ufcg.psoftarena.Repository.EstudanteRepository;
import br.edu.ufcg.psoftarena.Repository.HistoricoEstadoSubmissaoRepository;
import br.edu.ufcg.psoftarena.Repository.ProblemaRepository;
import br.edu.ufcg.psoftarena.Repository.ProfessorRepository;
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
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@DisplayName("Classe de testes do histórico de submissões")
public class HistoricoSubmissaoControllerTests {

    final String CODIGO_FONTE = "public class Main { public static void main(String[] args) {} }";

    final AtomicLong contador = new AtomicLong();

    @Autowired
    MockMvc driver;

    @Autowired
    SubmissaoRepository submissaoRepository;

    @Autowired
    AvaliacaoRepository avaliacaoRepository;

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
    Estudante estudante;
    Estudante outroEstudante;
    Atividade atividadeA;
    Atividade atividadeB;
    Problema problema;
    Estrategia estrategia;

    @BeforeEach
    void setUp() {
        professor = salvarProfessor();
        turma = salvarTurma();
        estudante = salvarEstudante();
        outroEstudante = salvarEstudante();
        matricular(estudante);
        matricular(outroEstudante);

        problema = salvarProblema();
        estrategia = salvarEstrategia();
        atividadeA = salvarAtividade(turma, problema, estrategia, "Atividade A");
        atividadeB = salvarAtividade(turma, problema, estrategia, "Atividade B");
    }

    @AfterEach
    void tearDown() {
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

    Turma salvarTurma() {
        return salvarTurma("Turma A");
    }

    Turma salvarTurma(String nome) {
        return turmaRepository.save(Turma.builder()
                .nome(nome)
                .codigo("TURMA-HIST-" + contador.incrementAndGet())
                .periodoLetivo("2026.2")
                .professor(professor)
                .status(StatusTurma.ATIVA)
                .build());
    }

    Estudante salvarEstudante() {
        long numero = contador.incrementAndGet();
        return estudanteRepository.save(Estudante.builder()
                .nome("Estudante " + numero)
                .matricula("2026" + numero)
                .email("estudante" + numero + "@ufcg.edu.br")
                .build());
    }

    void matricular(Estudante estudanteParaMatricular) {
        matricular(turma, estudanteParaMatricular);
    }

    void matricular(Turma turmaDaMatricula, Estudante estudanteParaMatricular) {
        turmaDaMatricula.getEstudantes().add(estudanteParaMatricular);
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

    Atividade salvarAtividade(Turma turmaDaAtividade, Problema problema, Estrategia estrategia, String titulo) {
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

    SubmissaoResponseDto submeter(Atividade atividade, Estudante estudanteDaSubmissao, String codigoFonte)
            throws Exception {
        String corpo = objectMapper.writeValueAsString(SubmissaoPostDto.builder()
                .estudanteId(estudanteDaSubmissao.getId())
                .codigoFonte(codigoFonte)
                .build());

        String resposta = driver.perform(post("/atividades/" + atividade.getId() + "/submissoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        return objectMapper.readValue(resposta, SubmissaoResponseDto.class);
    }

    Avaliacao salvarAvaliacao(Long submissaoId, double nota) {
        Submissao submissao = submissaoRepository.findById(submissaoId).orElseThrow();
        submissao.mudarEstado(new Concluida());
        submissaoRepository.saveAndFlush(submissao);

        return avaliacaoRepository.saveAndFlush(Avaliacao.builder()
                .submissao(submissao)
                .nota(nota)
                .justificativa("Avaliação de teste")
                .dataHora(LocalDateTime.now())
                .build());
    }

    String uriHistorico(Long estudanteId) {
        return "/estudantes/" + estudanteId + "/submissoes";
    }

    String uriDetalhe(Long estudanteId, Long submissaoId) {
        return uriHistorico(estudanteId) + "/" + submissaoId;
    }

    Submissao mudarEstado(Long submissaoId, EstadoSubmissao estado) {
        Submissao submissao = submissaoRepository.findById(submissaoId).orElseThrow();
        submissao.mudarEstado(estado);
        return submissaoRepository.saveAndFlush(submissao);
    }

    void reprocessar(Atividade atividade, Long submissaoId, Long professorId) throws Exception {
        driver.perform(post("/atividades/" + atividade.getId() + "/submissoes/" + submissaoId + "/reprocessar")
                        .param("professorId", professorId.toString()))
                .andExpect(status().isAccepted());
    }

    @Test
    @DisplayName("Lista todas as submissões do estudante com atividade, turma, versão, status e nota")
    void deveListarHistoricoCompletoDoEstudante() throws Exception {
        SubmissaoResponseDto primeiraA = submeter(atividadeA, estudante, "código A v1");
        SubmissaoResponseDto primeiraB = submeter(atividadeB, estudante, "código B v1");
        SubmissaoResponseDto segundaA = submeter(atividadeA, estudante, "código A v2");
        salvarAvaliacao(primeiraA.getId(), 7.0);

        driver.perform(get(uriHistorico(estudante.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[0].id").value(segundaA.getId()))
                .andExpect(jsonPath("$[0].atividade.id").value(atividadeA.getId()))
                .andExpect(jsonPath("$[0].atividade.titulo").value("Atividade A"))
                .andExpect(jsonPath("$[0].turma.id").value(turma.getId()))
                .andExpect(jsonPath("$[0].turma.nome").value("Turma A"))
                .andExpect(jsonPath("$[0].versao").value(2))
                .andExpect(jsonPath("$[0].status").value("EMFILA"))
                .andExpect(jsonPath("$[0].data_hora_submissao").exists())
                .andExpect(jsonPath("$[0].codigo_fonte").doesNotExist())
                .andExpect(jsonPath("$[1].id").value(primeiraB.getId()))
                .andExpect(jsonPath("$[2].id").value(primeiraA.getId()))
                .andExpect(jsonPath("$[2].nota").value(7.0));
    }

    @Test
    @DisplayName("Lista somente as submissões do estudante consultado")
    void deveListarSomenteSubmissoesDoEstudante() throws Exception {
        SubmissaoResponseDto minhaSubmissao = submeter(atividadeA, estudante, CODIGO_FONTE);
        submeter(atividadeA, outroEstudante, "código do outro estudante");

        driver.perform(get(uriHistorico(estudante.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(minhaSubmissao.getId()));
    }

    @Test
    @DisplayName("Retorna a nota quando existe avaliação")
    void deveRetornarNotaQuandoAvaliacaoExistir() throws Exception {
        SubmissaoResponseDto submissao = submeter(atividadeA, estudante, CODIGO_FONTE);
        salvarAvaliacao(submissao.getId(), 9.25);

        driver.perform(get(uriHistorico(estudante.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nota").value(9.25))
                .andExpect(jsonPath("$[0].status").value("CONCLUIDA"));
    }

    @Test
    @DisplayName("Retorna nota nula quando não existe avaliação")
    void deveRetornarNotaNulaQuandoNaoHouverAvaliacao() throws Exception {
        SubmissaoResponseDto submissao = submeter(atividadeA, estudante, CODIGO_FONTE);

        driver.perform(get(uriHistorico(estudante.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nota").value(nullValue()));

        driver.perform(get(uriDetalhe(estudante.getId(), submissao.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nota").value(nullValue()));
    }

    @Test
    @DisplayName("Retorna lista vazia para estudante sem submissões")
    void deveRetornarListaVaziaParaEstudanteSemSubmissoes() throws Exception {
        driver.perform(get(uriHistorico(estudante.getId())))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }

    @Test
    @DisplayName("Retorna 404 para estudante inexistente")
    void deveRetornar404ParaEstudanteInexistente() throws Exception {
        driver.perform(get(uriHistorico(999L)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Estudante não encontrado"));

        driver.perform(get(uriDetalhe(999L, 999L)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Estudante não encontrado"));
    }

    @Test
    @DisplayName("Retorna detalhe com código-fonte, nota e metadados")
    void deveRetornarDetalheComCodigoFonteENota() throws Exception {
        SubmissaoResponseDto submissao = submeter(atividadeA, estudante, "código detalhado");
        salvarAvaliacao(submissao.getId(), 8.5);

        driver.perform(get(uriDetalhe(estudante.getId(), submissao.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(submissao.getId()))
                .andExpect(jsonPath("$.atividade.id").value(atividadeA.getId()))
                .andExpect(jsonPath("$.atividade.titulo").value("Atividade A"))
                .andExpect(jsonPath("$.turma.id").value(turma.getId()))
                .andExpect(jsonPath("$.turma.nome").value("Turma A"))
                .andExpect(jsonPath("$.data_hora_submissao").exists())
                .andExpect(jsonPath("$.versao").value(1))
                .andExpect(jsonPath("$.status").value("CONCLUIDA"))
                .andExpect(jsonPath("$.nota").value(8.5))
                .andExpect(jsonPath("$.codigo_fonte").value("código detalhado"));
    }

    @Test
    @DisplayName("Não retorna detalhe de submissão de outro estudante")
    void naoDeveRetornarDetalheDeOutroEstudante() throws Exception {
        SubmissaoResponseDto submissao = submeter(atividadeA, estudante, CODIGO_FONTE);

        driver.perform(get(uriDetalhe(outroEstudante.getId(), submissao.getId())))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Submissão não encontrada"));
    }

    @Test
    @DisplayName("Retorna 404 para submissão inexistente")
    void deveRetornar404ParaSubmissaoInexistente() throws Exception {
        driver.perform(get(uriDetalhe(estudante.getId(), 999L)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Submissão não encontrada"));
    }

    @Test
    @DisplayName("Preserva versões antigas no histórico e no detalhe")
    void devePreservarVersaoAntigaNoHistorico() throws Exception {
        SubmissaoResponseDto versao1 = submeter(atividadeA, estudante, "código v1");
        SubmissaoResponseDto versao2 = submeter(atividadeA, estudante, "código v2");

        driver.perform(get(uriHistorico(estudante.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(versao2.getId()))
                .andExpect(jsonPath("$[0].versao").value(2))
                .andExpect(jsonPath("$[1].id").value(versao1.getId()))
                .andExpect(jsonPath("$[1].versao").value(1));

        driver.perform(get(uriDetalhe(estudante.getId(), versao1.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.versao").value(1))
                .andExpect(jsonPath("$.codigo_fonte").value("código v1"));
    }

    @Test
    @DisplayName("Lista submissões de atividades de duas turmas do estudante")
    void deveListarSubmissoesDeDuasTurmas() throws Exception {
        Turma turmaB = salvarTurma("Turma B");
        matricular(turmaB, estudante);
        Atividade atividadeC = salvarAtividade(turmaB, problema, estrategia, "Atividade C");

        SubmissaoResponseDto submissaoA = submeter(atividadeA, estudante, "código turma A");
        SubmissaoResponseDto submissaoC = submeter(atividadeC, estudante, "código turma B");

        driver.perform(get(uriHistorico(estudante.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(submissaoC.getId()))
                .andExpect(jsonPath("$[0].atividade.titulo").value("Atividade C"))
                .andExpect(jsonPath("$[0].turma.id").value(turmaB.getId()))
                .andExpect(jsonPath("$[1].id").value(submissaoA.getId()))
                .andExpect(jsonPath("$[1].atividade.titulo").value("Atividade A"))
                .andExpect(jsonPath("$[1].turma.id").value(turma.getId()));
    }

    @Test
    @DisplayName("Retorna submissão em FALHA com nota nula")
    void deveRetornarSubmissaoEmFalhaComNotaNula() throws Exception {
        SubmissaoResponseDto submissao = submeter(atividadeA, estudante, CODIGO_FONTE);
        mudarEstado(submissao.getId(), new Falha());

        driver.perform(get(uriHistorico(estudante.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].status").value("FALHA"))
                .andExpect(jsonPath("$[0].nota").value(nullValue()));

        driver.perform(get(uriDetalhe(estudante.getId(), submissao.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("FALHA"))
                .andExpect(jsonPath("$.nota").value(nullValue()))
                .andExpect(jsonPath("$.codigo_fonte").value(CODIGO_FONTE));
    }

    @Test
    @DisplayName("Estudante removido da turma continua vendo o próprio histórico")
    void deveManterHistoricoAposRemocaoDaTurma() throws Exception {
        SubmissaoResponseDto submissao = submeter(atividadeA, estudante, CODIGO_FONTE);
        turma.getEstudantes().remove(estudante);
        turmaRepository.saveAndFlush(turma);

        driver.perform(get(uriHistorico(estudante.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(submissao.getId()));

        driver.perform(get(uriDetalhe(estudante.getId(), submissao.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(submissao.getId()))
                .andExpect(jsonPath("$.codigo_fonte").value(CODIGO_FONTE));
    }

    @Test
    @DisplayName("Submissão reprocessada continua como uma única entrada no histórico")
    void deveManterSubmissaoReprocessadaComoUnicaEntrada() throws Exception {
        SubmissaoResponseDto submissao = submeter(atividadeA, estudante, CODIGO_FONTE);
        mudarEstado(submissao.getId(), new Falha());

        reprocessar(atividadeA, submissao.getId(), professor.getId());

        driver.perform(get(uriHistorico(estudante.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(submissao.getId()))
                .andExpect(jsonPath("$[0].versao").value(1))
                .andExpect(jsonPath("$[0].status").value("EMFILA"));
    }

    @Test
    @DisplayName("Histórico permanece acessível com turma encerrada")
    void deveManterHistoricoComTurmaEncerrada() throws Exception {
        SubmissaoResponseDto submissao = submeter(atividadeA, estudante, CODIGO_FONTE);
        turma.setStatus(StatusTurma.ENCERRADA);
        turmaRepository.saveAndFlush(turma);

        driver.perform(get(uriHistorico(estudante.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].turma.status").value("ENCERRADA"));

        driver.perform(get(uriDetalhe(estudante.getId(), submissao.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(submissao.getId()))
                .andExpect(jsonPath("$.turma.status").value("ENCERRADA"));
    }
}
