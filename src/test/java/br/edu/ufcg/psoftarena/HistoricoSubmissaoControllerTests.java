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

    @BeforeEach
    void setUp() {
        professor = salvarProfessor();
        turma = salvarTurma();
        estudante = salvarEstudante();
        outroEstudante = salvarEstudante();
        matricular(estudante);
        matricular(outroEstudante);

        Problema problema = salvarProblema();
        Estrategia estrategia = salvarEstrategia();
        atividadeA = salvarAtividade(problema, estrategia, "Atividade A");
        atividadeB = salvarAtividade(problema, estrategia, "Atividade B");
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
        return turmaRepository.save(Turma.builder()
                .nome("Turma A")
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
        turma.getEstudantes().add(estudanteParaMatricular);
        turmaRepository.saveAndFlush(turma);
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

    Atividade salvarAtividade(Problema problema, Estrategia estrategia, String titulo) {
        return atividadeRepository.save(Atividade.builder()
                .titulo(titulo)
                .descricao("Descrição da " + titulo)
                .prazo(LocalDateTime.now().plusDays(7))
                .status(new AtividadeAberta())
                .turma(turma)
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
        return "/submissoes/estudante/" + estudanteId;
    }

    String uriDetalhe(Long submissaoId, Long estudanteId) {
        return "/submissoes/" + submissaoId + "/estudante/" + estudanteId;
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

        driver.perform(get(uriDetalhe(submissao.getId(), estudante.getId())))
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

        driver.perform(get(uriDetalhe(submissao.getId(), estudante.getId())))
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

        driver.perform(get(uriDetalhe(submissao.getId(), outroEstudante.getId())))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Submissão não encontrada"));
    }

    @Test
    @DisplayName("Retorna 404 para submissão inexistente")
    void deveRetornar404ParaSubmissaoInexistente() throws Exception {
        driver.perform(get(uriDetalhe(999L, estudante.getId())))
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

        driver.perform(get(uriDetalhe(versao1.getId(), estudante.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.versao").value(1))
                .andExpect(jsonPath("$.codigo_fonte").value("código v1"));
    }
}
