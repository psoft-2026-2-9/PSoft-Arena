package br.edu.ufcg.psoftarena;

import br.edu.ufcg.psoftarena.DTO.SubmissaoPostDto;
import br.edu.ufcg.psoftarena.DTO.SubmissaoResponseDto;
import br.edu.ufcg.psoftarena.ENUM.StatusProblema;
import br.edu.ufcg.psoftarena.ENUM.StatusTurma;
import br.edu.ufcg.psoftarena.ENUM.TipoEstrategia;
import br.edu.ufcg.psoftarena.Model.Atividade;
import br.edu.ufcg.psoftarena.Model.Avaliacao;
import br.edu.ufcg.psoftarena.Model.Estudante;
import br.edu.ufcg.psoftarena.Model.Estrategia;
import br.edu.ufcg.psoftarena.Model.Problema;
import br.edu.ufcg.psoftarena.Model.Professor;
import br.edu.ufcg.psoftarena.Model.ResultadoModelo;
import br.edu.ufcg.psoftarena.Model.State.Atividade.AtividadeAberta;
import br.edu.ufcg.psoftarena.Model.State.Atividade.AtividadeConcluida;
import br.edu.ufcg.psoftarena.Model.State.Atividade.EstadoAtividade;
import br.edu.ufcg.psoftarena.Model.State.Submissao.Concluida;
import br.edu.ufcg.psoftarena.Model.State.Submissao.EmFila;
import br.edu.ufcg.psoftarena.Model.State.Submissao.EstadoSubmissao;
import br.edu.ufcg.psoftarena.Model.State.Submissao.Falha;
import br.edu.ufcg.psoftarena.Model.State.Submissao.Processando;
import br.edu.ufcg.psoftarena.Model.State.Submissao.Submetida;
import br.edu.ufcg.psoftarena.Model.Submissao;
import br.edu.ufcg.psoftarena.Model.Turma;
import br.edu.ufcg.psoftarena.Repository.AtividadeRepository;
import br.edu.ufcg.psoftarena.Repository.AvaliacaoRepository;
import br.edu.ufcg.psoftarena.Repository.EstudanteRepository;
import br.edu.ufcg.psoftarena.Repository.EstrategiaRepository;
import br.edu.ufcg.psoftarena.Repository.HistoricoEstadoSubmissaoRepository;
import br.edu.ufcg.psoftarena.Repository.ProblemaRepository;
import br.edu.ufcg.psoftarena.Repository.ProfessorRepository;
import br.edu.ufcg.psoftarena.Repository.ResultadoModeloRepository;
import br.edu.ufcg.psoftarena.Repository.SubmissaoRepository;
import br.edu.ufcg.psoftarena.Repository.TurmaRepository;
import br.edu.ufcg.psoftarena.Service.EnfileiradorSubmissoes;
import jakarta.persistence.EntityManager;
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
import org.springframework.test.context.transaction.TestTransaction;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@DisplayName("Classe de testes de submissão")
public class SubmissaoControllerTests {

    final String CODIGO_FONTE = "public class Main { public static void main(String[] args) {} }";

    final AtomicLong matriculaCounter = new AtomicLong();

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
    EntityManager entityManager;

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
    Atividade atividade;

    @BeforeEach
    void setUp() {
        professor = salvarProfessor();
        turma = salvarTurma(StatusTurma.ATIVA);
        estudante = salvarEstudante();
        matricularEstudanteNaTurma(estudante);
        atividade = salvarAtividade(turma, new AtividadeAberta(), LocalDateTime.now().plusDays(7));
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
        return professorRepository.save(Professor.builder().nome("Professor A").build());
    }

    Turma salvarTurma(StatusTurma status) {
        return turmaRepository.save(Turma.builder()
                .nome("Turma A")
                .codigo("TURMA-A-" + matriculaCounter.incrementAndGet())
                .periodoLetivo("2026.2")
                .professor(professor)
                .status(status)
                .build());
    }

    Estudante salvarEstudante() {
        long contador = matriculaCounter.incrementAndGet();
        return estudanteRepository.save(Estudante.builder()
                .nome("Estudante " + contador)
                .matricula("2026" + contador)
                .email("estudante" + contador + "@ufcg.edu.br")
                .build());
    }

    void matricularEstudanteNaTurma(Estudante estudanteParaMatricular) {
        turma.getEstudantes().add(estudanteParaMatricular);
        turmaRepository.save(turma);
    }

    Problema salvarProblema(StatusProblema status) {
        return problemaRepository.save(Problema.builder()
                .titulo("Arena")
                .descricao("Descrição do problema")
                .requisitosFuncionais(List.of("Cadastrar jogador"))
                .requisitosDeProjeto(List.of("Usar Spring"))
                .status(status)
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

    Atividade salvarAtividade(Turma turmaDaAtividade, EstadoAtividade estado, LocalDateTime prazo) {
        return atividadeRepository.save(Atividade.builder()
                .titulo("Atividade 1")
                .descricao("Implemente o problema X")
                .prazo(prazo)
                .status(estado)
                .turma(turmaDaAtividade)
                .problema(salvarProblema(StatusProblema.ATIVO))
                .estrategia(salvarEstrategia())
                .llmModelo("grok-2")
                .llmUrlApi("https://api.x.ai/v1")
                .llmChaveApiCriptografada(textEncryptor.encrypt("sk-test"))
                .build());
    }

    String corpoSubmissao(Long estudanteId, String codigoFonte) throws Exception {
        return objectMapper.writeValueAsString(SubmissaoPostDto.builder()
                .estudanteId(estudanteId)
                .codigoFonte(codigoFonte)
                .build());
    }

    String uriSubmissao(Long atividadeId) {
        return "/atividades/" + atividadeId + "/submissoes";
    }

    SubmissaoResponseDto submeterComSucesso(Long atividadeId, Long estudanteId) throws Exception {
        String responseJSONString = driver.perform(post(uriSubmissao(atividadeId))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpoSubmissao(estudanteId, CODIGO_FONTE)))
                .andExpect(status().isCreated())
                .andDo(print())
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readValue(responseJSONString, SubmissaoResponseDto.class);
    }

    String uriAvaliacao(Long atividadeId, Long submissaoId) {
        return uriSubmissao(atividadeId) + "/" + submissaoId + "/avaliacao";
    }

    @Test
    void reprocessaMesmaSubmissaoMesmoComAtividadeConcluidaEForaDoPrazo() throws Exception {
        Long id = submeterComSucesso(atividade.getId(), estudante.getId()).getId();
        mudarEstadoSubmissao(id, new Falha());
        atividade.concluir();
        atividade.setPrazo(LocalDateTime.now().minusDays(1));
        atividadeRepository.saveAndFlush(atividade);

        driver.perform(post(uriSubmissao(atividade.getId()) + "/" + id + "/reprocessar")
                        .param("professorId", Long.toString(professor.getId())))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.versao").value(1))
                .andExpect(jsonPath("$.status").value("EMFILA"));

        assertEquals(1, submissaoRepository.count());
        assertEquals(CODIGO_FONTE, submissaoRepository.findById(id).orElseThrow().getCodigoFonte());
        var historico = historicoRepository.findBySubmissaoIdOrderByDataHoraAscIdAsc(id);
        assertEquals(3, historico.size());
        assertEquals("FALHA", historico.getLast().getEstadoAnterior());
        assertEquals("EMFILA", historico.getLast().getEstadoNovo());
        verify(enfileiradorSubmissoes, times(2)).enfileirarAposCommit(id);
    }

    @Test
    void rejeitaReprocessamentoPorOutroProfessorOuDeSubmissaoSemFalha() throws Exception {
        Long id = submeterComSucesso(atividade.getId(), estudante.getId()).getId();
        mudarEstadoSubmissao(id, new Falha());
        Professor outroProfessor = salvarProfessor();
        String uri = uriSubmissao(atividade.getId()) + "/" + id + "/reprocessar";

        driver.perform(post(uri).param("professorId", Long.toString(outroProfessor.getId())))
                .andExpect(status().isForbidden());
        assertEquals("FALHA", submissaoRepository.findById(id).orElseThrow().getEstadoSubmissao().getCodigo());

        mudarEstadoSubmissao(id, new Submetida());
        driver.perform(post(uri).param("professorId", Long.toString(professor.getId())))
                .andExpect(status().isConflict());

        verify(enfileiradorSubmissoes).enfileirarAposCommit(id);
    }

    Submissao mudarEstadoSubmissao(Long submissaoId, EstadoSubmissao estado) {
        Submissao submissao = submissaoRepository.findById(submissaoId).orElseThrow();
        submissao.mudarEstado(estado);
        return submissaoRepository.saveAndFlush(submissao);
    }

    Avaliacao salvarAvaliacao(Long submissaoId) {
        Submissao submissao = submissaoRepository.findById(submissaoId).orElseThrow();
        return avaliacaoRepository.save(Avaliacao.builder()
                .submissao(submissao)
                .nota(8.5)
                .justificativa("Classes coesas e baixo acoplamento")
                .evidencias(List.of("Arena depende da interface Jogador"))
                .dataHora(LocalDateTime.now())
                .build());
    }

    ResultadoModelo salvarResultadoFalha(Long submissaoId, String erro) {
        Submissao submissao = submissaoRepository.findById(submissaoId).orElseThrow();
        return resultadoModeloRepository.save(ResultadoModelo.builder()
                .submissao(submissao)
                .modelo("grok-2")
                .sucesso(false)
                .erro(erro)
                .dataHora(LocalDateTime.now())
                .build());
    }

    @Test
    @DisplayName("Consulta lista apenas as versões do estudante e da atividade, da mais recente para a mais antiga")
    void testListarSubmissoesFiltraEstudanteEAtividade() throws Exception {
        var primeira = submeterComSucesso(atividade.getId(), estudante.getId());
        var segunda = submeterComSucesso(atividade.getId(), estudante.getId());
        Estudante outro = salvarEstudante();
        matricularEstudanteNaTurma(outro);
        submeterComSucesso(atividade.getId(), outro.getId());
        Atividade outraAtividade = salvarAtividade(turma, new AtividadeAberta(), LocalDateTime.now().plusDays(1));
        submeterComSucesso(outraAtividade.getId(), estudante.getId());

        driver.perform(get(uriSubmissao(atividade.getId())).param("estudanteId", estudante.getId().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(segunda.getId()))
                .andExpect(jsonPath("$[0].versao").value(2))
                .andExpect(jsonPath("$[0].status").value("EMFILA"))
                .andExpect(jsonPath("$[1].id").value(primeira.getId()));
    }

    @Test
    @DisplayName("Consulta sem submissões retorna lista vazia")
    void testListarSubmissoesVazias() throws Exception {
        driver.perform(get(uriSubmissao(atividade.getId())).param("estudanteId", estudante.getId().toString()))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }

    @Test
    @DisplayName("Consulta retorna o estado persistido sem alterar fila ou histórico, inclusive com atividade concluída")
    void testConsultarEstadoAtual() throws Exception {
        var resposta = submeterComSucesso(atividade.getId(), estudante.getId());
        var submissao = submissaoRepository.findById(resposta.getId()).orElseThrow();
        submissao.mudarEstado(new Processando());
        submissaoRepository.saveAndFlush(submissao);
        atividade.concluir();
        atividadeRepository.saveAndFlush(atividade);
        entityManager.clear();
        long registros = historicoRepository.count();

        driver.perform(get(uriSubmissao(atividade.getId()) + "/" + resposta.getId())
                        .param("estudanteId", estudante.getId().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(resposta.getId()))
                .andExpect(jsonPath("$.estudante_id").value(estudante.getId()))
                .andExpect(jsonPath("$.atividade_id").value(atividade.getId()))
                .andExpect(jsonPath("$.status").value("PROCESSANDO"));

        assertEquals(registros, historicoRepository.count());
        verify(enfileiradorSubmissoes).enfileirarAposCommit(resposta.getId());
    }

    @Test
    @DisplayName("Consulta não retorna submissão de outro estudante")
    void testConsultarSubmissaoDeOutroEstudante() throws Exception {
        var submissao = submeterComSucesso(atividade.getId(), estudante.getId());
        Estudante outro = salvarEstudante();
        matricularEstudanteNaTurma(outro);
        driver.perform(get(uriSubmissao(atividade.getId()) + "/" + submissao.getId())
                        .param("estudanteId", outro.getId().toString()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Submissão não encontrada"));
    }

    @Test
    @DisplayName("Estudante fora da turma não pode listar ou consultar submissões")
    void testConsultasEstudanteForaDaTurma() throws Exception {
        var submissao = submeterComSucesso(atividade.getId(), estudante.getId());
        Estudante outro = salvarEstudante();

        for (String sufixo : List.of("", "/" + submissao.getId())) {
            driver.perform(get(uriSubmissao(atividade.getId()) + sufixo)
                            .param("estudanteId", outro.getId().toString()))
                    .andExpect(status().isForbidden())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.status").value(403))
                    .andExpect(jsonPath("$.detail").value("Estudante não pertence à turma"));
        }
    }

    @Test
    @DisplayName("Estudante removido da turma não pode consultar suas submissões anteriores")
    void testConsultasAposRemocaoDaTurma() throws Exception {
        var submissao = submeterComSucesso(atividade.getId(), estudante.getId());
        turma.getEstudantes().remove(estudante);
        turmaRepository.saveAndFlush(turma);
        entityManager.clear();

        for (String sufixo : List.of("", "/" + submissao.getId())) {
            driver.perform(get(uriSubmissao(atividade.getId()) + sufixo)
                            .param("estudanteId", estudante.getId().toString()))
                    .andExpect(status().isForbidden())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.status").value(403))
                    .andExpect(jsonPath("$.detail").value("Estudante não pertence à turma"));
        }
    }

    @Test
    @DisplayName("Consulta não retorna submissão de outra atividade")
    void testConsultarSubmissaoDeOutraAtividade() throws Exception {
        var submissao = submeterComSucesso(atividade.getId(), estudante.getId());
        Atividade outra = salvarAtividade(turma, new AtividadeAberta(), LocalDateTime.now().plusDays(1));
        driver.perform(get(uriSubmissao(outra.getId()) + "/" + submissao.getId())
                        .param("estudanteId", estudante.getId().toString()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Submissão não encontrada"));
    }

    @Test
    @DisplayName("Consulta de submissão inexistente retorna 404")
    void testConsultarSubmissaoInexistente() throws Exception {
        driver.perform(get(uriSubmissao(atividade.getId()) + "/999")
                        .param("estudanteId", estudante.getId().toString()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Submissão não encontrada"));
    }

    @Test
    @DisplayName("Listagem e consulta validam a existência da atividade e do estudante")
    void testConsultasComRecursosInexistentes() throws Exception {
        for (String sufixo : List.of("", "/999")) {
            driver.perform(get(uriSubmissao(999L) + sufixo)
                            .param("estudanteId", estudante.getId().toString()))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.detail").value("Atividade não encontrada"));
            driver.perform(get(uriSubmissao(atividade.getId()) + sufixo).param("estudanteId", "999"))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.detail").value("Estudante não encontrado"));
        }
    }

    @Test
    @DisplayName("Listagem e consulta exigem identificação do estudante")
    void testConsultasSemEstudante() throws Exception {
        for (String sufixo : List.of("", "/999")) {
            driver.perform(get(uriSubmissao(atividade.getId()) + sufixo))
                    .andExpect(status().isBadRequest());
        }
    }

    @Test
    @DisplayName("Estudante da turma submete solução para atividade aberta")
    void testQuandoEstudanteDaTurmaSubmeteSolucao() throws Exception {
        String responseJSONString = driver.perform(post(uriSubmissao(atividade.getId()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpoSubmissao(estudante.getId(), CODIGO_FONTE)))
                .andExpect(status().isCreated())
                .andDo(print())
                .andReturn().getResponse().getContentAsString();

        SubmissaoResponseDto resultado = objectMapper.readValue(responseJSONString, SubmissaoResponseDto.class);

        assertEquals(estudante.getId(), resultado.getEstudanteId());
        assertEquals(atividade.getId(), resultado.getAtividadeId());
        assertEquals(1, resultado.getVersao());
        assertEquals("EMFILA", resultado.getStatus());
        verify(enfileiradorSubmissoes).enfileirarAposCommit(resultado.getId());
        assertNotNull(resultado.getDataHoraSubmissao());
        assertEquals(1, submissaoRepository.findAll().size());

        entityManager.flush();
        entityManager.clear();
        var historico = historicoRepository.findBySubmissaoIdOrderByDataHoraAscIdAsc(resultado.getId());
        assertEquals(2, historico.size());
        assertNull(historico.getFirst().getEstadoAnterior());
        assertEquals("SUBMETIDA", historico.getFirst().getEstadoNovo());
        assertEquals("SUBMETIDA", historico.get(1).getEstadoAnterior());
        assertEquals("EMFILA", historico.get(1).getEstadoNovo());
        assertEquals(resultado.getId(), historico.getFirst().getSubmissao().getId());
        assertEquals(submissaoRepository.findById(resultado.getId()).orElseThrow().getDataHoraSubmissao(),
                historico.getFirst().getDataHora());
    }

    @Test
    @DisplayName("Reenvio do mesmo estudante registra nova versão")
    void testQuandoReenvioRegistraNovaVersao() throws Exception {
        SubmissaoResponseDto primeira = submeterComSucesso(atividade.getId(), estudante.getId());
        SubmissaoResponseDto segunda = submeterComSucesso(atividade.getId(), estudante.getId());

        assertEquals(1, primeira.getVersao());
        assertEquals(2, segunda.getVersao());
        assertNotEquals(primeira.getId(), segunda.getId());
        assertEquals(2, submissaoRepository.findAll().size());
        assertEquals(2, historicoRepository.findBySubmissaoIdOrderByDataHoraAscIdAsc(primeira.getId()).size());
        assertEquals(2, historicoRepository.findBySubmissaoIdOrderByDataHoraAscIdAsc(segunda.getId()).size());
        verify(enfileiradorSubmissoes).enfileirarAposCommit(primeira.getId());
        verify(enfileiradorSubmissoes).enfileirarAposCommit(segunda.getId());
    }

    @Test
    @DisplayName("Envio encaminha uma única vez e persiste histórico em ordem")
    void testQuandoEncaminhamosRegistraMudancaDeEstado() throws Exception {
        SubmissaoResponseDto submissao = submeterComSucesso(atividade.getId(), estudante.getId());

        entityManager.flush();
        entityManager.clear();

        var historico = historicoRepository.findBySubmissaoIdOrderByDataHoraAscIdAsc(submissao.getId());
        assertEquals(2, historico.size());
        assertEquals("SUBMETIDA", historico.get(0).getEstadoNovo());
        assertEquals("SUBMETIDA", historico.get(1).getEstadoAnterior());
        assertEquals("EMFILA", historico.get(1).getEstadoNovo());
        assertFalse(historico.get(1).getDataHora().isBefore(historico.get(0).getDataHora()));
        assertEquals("EMFILA", submissaoRepository.findById(submissao.getId()).orElseThrow()
                .getEstadoSubmissao().getCodigo());

        verify(enfileiradorSubmissoes).enfileirarAposCommit(submissao.getId());
    }

    @Test
    @DisplayName("Rollback da criação desfaz a submissão e seu histórico")
    void testQuandoCriacaoDesfeitaNaoPersisteHistorico() throws Exception {
        SubmissaoResponseDto submissao = submeterComSucesso(atividade.getId(), estudante.getId());
        entityManager.flush();
        var historico = historicoRepository.findBySubmissaoIdOrderByDataHoraAscIdAsc(submissao.getId());
        assertEquals(2, historico.size());
        var historicoIds = historico.stream().map(registro -> registro.getId()).toList();

        TestTransaction.flagForRollback();
        TestTransaction.end();
        TestTransaction.start();

        assertTrue(submissaoRepository.findById(submissao.getId()).isEmpty());
        assertTrue(historicoRepository.findAllById(historicoIds).isEmpty());
    }

    @Test
    @DisplayName("Estudante de outra turma não pode submeter")
    void testQuandoEstudanteForaDaTurmaSubmete() throws Exception {
        Estudante estudanteFora = salvarEstudante();

        driver.perform(post(uriSubmissao(atividade.getId()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpoSubmissao(estudanteFora.getId(), CODIGO_FONTE)))
                .andExpect(status().isForbidden())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.status").value(403))
                    .andExpect(jsonPath("$.detail").value("Estudante não pertence à turma"))
                .andDo(print());

        assertEquals(0, submissaoRepository.findAll().size());
        assertEquals(0, historicoRepository.count());
    }

    @Test
    @DisplayName("Atividade concluída não aceita submissões")
    void testQuandoAtividadeConcluida() throws Exception {
        Atividade atividadeConcluida = salvarAtividade(turma, new AtividadeConcluida(),
                LocalDateTime.now().plusDays(7));

        driver.perform(post(uriSubmissao(atividadeConcluida.getId()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpoSubmissao(estudante.getId(), CODIGO_FONTE)))
                .andExpect(status().isConflict())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.detail").value("Atividade concluída não aceita novas submissões"))
                .andDo(print());

        assertEquals(0, submissaoRepository.findAll().size());
    }

    @Test
    @DisplayName("Prazo expirado não aceita submissões")
    void testQuandoPrazoExpirado() throws Exception {
        Atividade atividadeAtrasada = salvarAtividade(turma, new AtividadeAberta(),
                LocalDateTime.now().minusDays(1));

        driver.perform(post(uriSubmissao(atividadeAtrasada.getId()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpoSubmissao(estudante.getId(), CODIGO_FONTE)))
                .andExpect(status().isConflict())
                .andDo(print());

        assertEquals(0, submissaoRepository.findAll().size());
    }

    @Test
    @DisplayName("Atividade inexistente retorna 404")
    void testQuandoAtividadeInexistente() throws Exception {
        driver.perform(post(uriSubmissao(999L))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpoSubmissao(estudante.getId(), CODIGO_FONTE)))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail").value("Atividade não encontrada"))
                .andDo(print());
    }

    @Test
    @DisplayName("Estudante inexistente retorna 404")
    void testQuandoEstudanteInexistente() throws Exception {
        driver.perform(post(uriSubmissao(atividade.getId()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpoSubmissao(999L, CODIGO_FONTE)))
                .andExpect(status().isNotFound())
                .andDo(print());
    }

    @Test
    @DisplayName("Código-fonte em branco retorna 400")
    void testQuandoCodigoFonteEmBranco() throws Exception {
        driver.perform(post(uriSubmissao(atividade.getId()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpoSubmissao(estudante.getId(), "")))
                .andExpect(status().isBadRequest())
                .andDo(print());

        assertEquals(0, submissaoRepository.findAll().size());
    }

    @Test
    @DisplayName("Estudante com submissões registradas não pode ser removido")
    void testQuandoRemovemosEstudanteComSubmissoes() throws Exception {
        submeterComSucesso(atividade.getId(), estudante.getId());

        turma.getEstudantes().remove(estudante);
        turmaRepository.save(turma);

        driver.perform(delete("/v1/estudantes/" + estudante.getId()))
                .andExpect(status().isConflict())
                .andDo(print());

        assertEquals(1, submissaoRepository.findAll().size());
    }

    @Test
    @DisplayName("Estudantes diferentes na mesma atividade iniciam na versão 1")
    void testQuandoEstudantesDiferentesSubmetem() throws Exception {
        Estudante estudanteB = salvarEstudante();
        matricularEstudanteNaTurma(estudanteB);

        SubmissaoResponseDto primeira = submeterComSucesso(atividade.getId(), estudante.getId());
        SubmissaoResponseDto segunda = submeterComSucesso(atividade.getId(), estudanteB.getId());

        assertEquals(1, primeira.getVersao());
        assertEquals(1, segunda.getVersao());
        assertEquals(2, submissaoRepository.findAll().size());
    }

    @Test
    @DisplayName("Estudante consulta resultado de submissão concluída")
    void testConsultarResultadoConcluido() throws Exception {
        SubmissaoResponseDto submissao = submeterComSucesso(atividade.getId(), estudante.getId());
        mudarEstadoSubmissao(submissao.getId(), new Concluida());
        salvarAvaliacao(submissao.getId());

        driver.perform(get(uriAvaliacao(atividade.getId(), submissao.getId()))
                        .param("estudanteId", estudante.getId().toString()))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.submissao_id").value(submissao.getId()))
                .andExpect(jsonPath("$.nota").value(8.5))
                .andExpect(jsonPath("$.justificativa").value("Classes coesas e baixo acoplamento"))
                .andExpect(jsonPath("$.evidencias[0]").value("Arena depende da interface Jogador"))
                .andExpect(jsonPath("$.situacao").value("CONCLUIDA"))
                .andExpect(jsonPath("$.data_hora_avaliacao").exists())
                .andExpect(jsonPath("$.erros").isEmpty())
                .andDo(print());
    }

    @Test
    @DisplayName("Estudante consulta resultado de submissão com falha na avaliação")
    void testConsultarResultadoComFalha() throws Exception {
        SubmissaoResponseDto submissao = submeterComSucesso(atividade.getId(), estudante.getId());
        mudarEstadoSubmissao(submissao.getId(), new Falha());
        salvarResultadoFalha(submissao.getId(), "Falha na comunicação com o modelo grok-2");

        driver.perform(get(uriAvaliacao(atividade.getId(), submissao.getId()))
                        .param("estudanteId", estudante.getId().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.submissao_id").value(submissao.getId()))
                .andExpect(jsonPath("$.nota").isEmpty())
                .andExpect(jsonPath("$.justificativa").isEmpty())
                .andExpect(jsonPath("$.evidencias").isEmpty())
                .andExpect(jsonPath("$.situacao").value("FALHA"))
                .andExpect(jsonPath("$.erros[0]").value("Falha na comunicação com o modelo grok-2"))
                .andExpect(jsonPath("$.data_hora_avaliacao").exists())
                .andDo(print());
    }

    @Test
    @DisplayName("Estudante não consulta resultado de submissão de outro estudante")
    void testConsultarResultadoDeOutroEstudante() throws Exception {
        Estudante outro = salvarEstudante();
        matricularEstudanteNaTurma(outro);
        SubmissaoResponseDto submissao = submeterComSucesso(atividade.getId(), outro.getId());
        mudarEstadoSubmissao(submissao.getId(), new Concluida());
        salvarAvaliacao(submissao.getId());

        driver.perform(get(uriAvaliacao(atividade.getId(), submissao.getId()))
                        .param("estudanteId", estudante.getId().toString()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Submissão não encontrada"))
                .andDo(print());
    }

    @Test
    @DisplayName("Estudante fora da turma não consulta resultado")
    void testConsultarResultadoComEstudanteForaDaTurma() throws Exception {
        SubmissaoResponseDto submissao = submeterComSucesso(atividade.getId(), estudante.getId());
        mudarEstadoSubmissao(submissao.getId(), new Concluida());
        salvarAvaliacao(submissao.getId());
        Estudante estudanteFora = salvarEstudante();

        driver.perform(get(uriAvaliacao(atividade.getId(), submissao.getId()))
                        .param("estudanteId", estudanteFora.getId().toString()))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.detail").value("Estudante não pertence à turma"))
                .andDo(print());
    }

    @Test
    @DisplayName("Resultado indisponível enquanto a avaliação não estiver concluída")
    void testConsultarResultadoEnquantoNaoConcluida() throws Exception {
        SubmissaoResponseDto submissao = submeterComSucesso(atividade.getId(), estudante.getId());

        for (EstadoSubmissao estado : List.of(new Submetida(), new EmFila(), new Processando())) {
            mudarEstadoSubmissao(submissao.getId(), estado);

            driver.perform(get(uriAvaliacao(atividade.getId(), submissao.getId()))
                            .param("estudanteId", estudante.getId().toString()))
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.detail").value("Avaliação ainda não concluída"))
                    .andDo(print());
        }
    }

    @Test
    @DisplayName("Consulta de resultado com atividade, estudante ou submissão inexistente retorna 404")
    void testConsultarResultadoComRecursosInexistentes() throws Exception {
        SubmissaoResponseDto submissao = submeterComSucesso(atividade.getId(), estudante.getId());

        driver.perform(get(uriAvaliacao(999L, submissao.getId()))
                        .param("estudanteId", estudante.getId().toString()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Atividade não encontrada"))
                .andDo(print());

        driver.perform(get(uriAvaliacao(atividade.getId(), submissao.getId()))
                        .param("estudanteId", "999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Estudante não encontrado"))
                .andDo(print());

        driver.perform(get(uriAvaliacao(atividade.getId(), 999L))
                        .param("estudanteId", estudante.getId().toString()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Submissão não encontrada"))
                .andDo(print());
    }

    @Test
    @DisplayName("Consulta de resultado sem estudanteId retorna 400")
    void testConsultarResultadoSemEstudanteId() throws Exception {
        SubmissaoResponseDto submissao = submeterComSucesso(atividade.getId(), estudante.getId());

        driver.perform(get(uriAvaliacao(atividade.getId(), submissao.getId())))
                .andExpect(status().isBadRequest())
                .andDo(print());
    }

    @Test
    @DisplayName("Submissão concluída sem avaliação persistida retorna 404")
    void testConsultarResultadoConcluidoSemAvaliacao() throws Exception {
        SubmissaoResponseDto submissao = submeterComSucesso(atividade.getId(), estudante.getId());
        mudarEstadoSubmissao(submissao.getId(), new Concluida());

        driver.perform(get(uriAvaliacao(atividade.getId(), submissao.getId()))
                        .param("estudanteId", estudante.getId().toString()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Resultado da avaliação não encontrado"))
                .andDo(print());
    }
}
