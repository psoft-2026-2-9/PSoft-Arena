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
@DisplayName("Classe de testes da consulta de desempenho do estudante em uma turma")
public class DesempenhoEstudanteControllerTests {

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

    void concluirSemAvaliacao(Long submissaoId) {
        Submissao submissao = submissaoRepository.findById(submissaoId).orElseThrow();
        submissao.mudarEstado(new Concluida());
        submissaoRepository.saveAndFlush(submissao);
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

    String uriDesempenho(Long estudanteId, Long turmaId) {
        return "/estudantes/" + estudanteId + "/turmas/" + turmaId + "/desempenho";
    }

    @Test
    @DisplayName("Consulta o desempenho completo do estudante na turma")
    void deveConsultarDesempenhoCompleto() throws Exception {
        Atividade atividadeB = salvarAtividade(turma, "Atividade B");
        Atividade atividadeC = salvarAtividade(turma, "Atividade C");

        SubmissaoResponseDto anaV1 = submeter(atividade, ana, "código ana v1");
        SubmissaoResponseDto anaV2 = submeter(atividade, ana, "código ana v2");
        SubmissaoResponseDto anaB = submeter(atividadeB, ana, "código ana B");
        concluirComNota(anaV1.getId(), 7.0);
        concluirComNota(anaV2.getId(), 8.5);
        concluirComNota(anaB.getId(), 6.0);

        driver.perform(get(uriDesempenho(ana.getId(), turma.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estudante.id").value(ana.getId()))
                .andExpect(jsonPath("$.estudante.nome").value("Ana"))
                .andExpect(jsonPath("$.estudante.matricula").value(ana.getMatricula()))
                .andExpect(jsonPath("$.turma.id").value(turma.getId()))
                .andExpect(jsonPath("$.turma.nome").value("Turma A"))
                .andExpect(jsonPath("$.turma.codigo").value(turma.getCodigo()))
                .andExpect(jsonPath("$.turma.periodo_letivo").value("2026.2"))
                .andExpect(jsonPath("$.turma.status").value("ATIVA"))
                .andExpect(jsonPath("$.quantidade_atividades_avaliadas").value(2))
                .andExpect(jsonPath("$.media_notas").value(7.25))
                .andExpect(jsonPath("$.maior_nota").value(8.5))
                .andExpect(jsonPath("$.menor_nota").value(6.0))
                .andExpect(jsonPath("$.atividades.length()").value(3))
                .andExpect(jsonPath("$.atividades[0].atividade.id").value(atividade.getId()))
                .andExpect(jsonPath("$.atividades[0].atividade.titulo").value("Atividade A"))
                .andExpect(jsonPath("$.atividades[0].quantidade_submissoes").value(2))
                .andExpect(jsonPath("$.atividades[0].situacao_ultima_submissao").value("CONCLUIDA"))
                .andExpect(jsonPath("$.atividades[0].nota").value(8.5))
                .andExpect(jsonPath("$.atividades[1].atividade.id").value(atividadeB.getId()))
                .andExpect(jsonPath("$.atividades[1].quantidade_submissoes").value(1))
                .andExpect(jsonPath("$.atividades[1].situacao_ultima_submissao").value("CONCLUIDA"))
                .andExpect(jsonPath("$.atividades[1].nota").value(6.0))
                .andExpect(jsonPath("$.atividades[2].atividade.id").value(atividadeC.getId()))
                .andExpect(jsonPath("$.atividades[2].quantidade_submissoes").value(0))
                .andExpect(jsonPath("$.atividades[2].situacao_ultima_submissao").value(nullValue()))
                .andExpect(jsonPath("$.atividades[2].nota").value(nullValue()));
    }

    @Test
    @DisplayName("Usa a nota da última submissão concluída quando há múltiplas versões")
    void deveUsarNotaDaUltimaVersaoConcluida() throws Exception {
        SubmissaoResponseDto v1 = submeter(atividade, ana, "código v1");
        SubmissaoResponseDto v2 = submeter(atividade, ana, "código v2");
        concluirComNota(v1.getId(), 6.0);
        concluirComNota(v2.getId(), 8.5);

        driver.perform(get(uriDesempenho(ana.getId(), turma.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantidade_atividades_avaliadas").value(1))
                .andExpect(jsonPath("$.media_notas").value(8.5))
                .andExpect(jsonPath("$.maior_nota").value(8.5))
                .andExpect(jsonPath("$.menor_nota").value(8.5))
                .andExpect(jsonPath("$.atividades[0].quantidade_submissoes").value(2))
                .andExpect(jsonPath("$.atividades[0].situacao_ultima_submissao").value("CONCLUIDA"))
                .andExpect(jsonPath("$.atividades[0].nota").value(8.5));
    }

    @Test
    @DisplayName("Mantém a nota da última concluída e sinaliza falha posterior")
    void deveManterNotaDaConcluidaQuandoUltimaSubmissaoFalhar() throws Exception {
        SubmissaoResponseDto v1 = submeter(atividade, ana, "código v1");
        SubmissaoResponseDto v2 = submeter(atividade, ana, "código v2");
        concluirComNota(v1.getId(), 7.0);
        falharComErro(v2.getId(), "Falha na comunicação com o modelo grok-2");

        driver.perform(get(uriDesempenho(ana.getId(), turma.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantidade_atividades_avaliadas").value(1))
                .andExpect(jsonPath("$.media_notas").value(7.0))
                .andExpect(jsonPath("$.atividades[0].quantidade_submissoes").value(2))
                .andExpect(jsonPath("$.atividades[0].situacao_ultima_submissao").value("FALHA"))
                .andExpect(jsonPath("$.atividades[0].nota").value(7.0));
    }

    @Test
    @DisplayName("Mantém a nota da última concluída quando há nova versão em andamento")
    void deveManterNotaDaConcluidaQuandoNovaVersaoEstaEmAndamento() throws Exception {
        SubmissaoResponseDto v1 = submeter(atividade, ana, "código v1");
        concluirComNota(v1.getId(), 8.0);
        SubmissaoResponseDto v2 = submeter(atividade, ana, "código v2");

        driver.perform(get(uriDesempenho(ana.getId(), turma.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantidade_atividades_avaliadas").value(1))
                .andExpect(jsonPath("$.media_notas").value(8.0))
                .andExpect(jsonPath("$.atividades[0].quantidade_submissoes").value(2))
                .andExpect(jsonPath("$.atividades[0].situacao_ultima_submissao").value("EMFILA"))
                .andExpect(jsonPath("$.atividades[0].nota").value(8.0));
    }

    @Test
    @DisplayName("Retorna nota nula para submissão concluída sem avaliação persistida")
    void deveRetornarNotaNulaParaConcluidaSemAvaliacao() throws Exception {
        SubmissaoResponseDto v1 = submeter(atividade, ana, "código v1");
        concluirSemAvaliacao(v1.getId());

        driver.perform(get(uriDesempenho(ana.getId(), turma.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantidade_atividades_avaliadas").value(0))
                .andExpect(jsonPath("$.media_notas").value(nullValue()))
                .andExpect(jsonPath("$.maior_nota").value(nullValue()))
                .andExpect(jsonPath("$.menor_nota").value(nullValue()))
                .andExpect(jsonPath("$.atividades[0].quantidade_submissoes").value(1))
                .andExpect(jsonPath("$.atividades[0].situacao_ultima_submissao").value("CONCLUIDA"))
                .andExpect(jsonPath("$.atividades[0].nota").value(nullValue()));
    }

    @Test
    @DisplayName("Retorna situação e nota nulas para atividade sem submissões do estudante")
    void deveRetornarNulosParaAtividadeSemSubmissoes() throws Exception {
        driver.perform(get(uriDesempenho(ana.getId(), turma.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantidade_atividades_avaliadas").value(0))
                .andExpect(jsonPath("$.media_notas").value(nullValue()))
                .andExpect(jsonPath("$.maior_nota").value(nullValue()))
                .andExpect(jsonPath("$.menor_nota").value(nullValue()))
                .andExpect(jsonPath("$.atividades.length()").value(1))
                .andExpect(jsonPath("$.atividades[0].atividade.id").value(atividade.getId()))
                .andExpect(jsonPath("$.atividades[0].quantidade_submissoes").value(0))
                .andExpect(jsonPath("$.atividades[0].situacao_ultima_submissao").value(nullValue()))
                .andExpect(jsonPath("$.atividades[0].nota").value(nullValue()));
    }

    @Test
    @DisplayName("Retorna lista vazia e indicadores nulos para turma sem atividades")
    void deveRetornarListaVaziaParaTurmaSemAtividades() throws Exception {
        Turma turmaSemAtividades = salvarTurma(professor);
        matricular(turmaSemAtividades, ana);

        driver.perform(get(uriDesempenho(ana.getId(), turmaSemAtividades.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.atividades.length()").value(0))
                .andExpect(jsonPath("$.quantidade_atividades_avaliadas").value(0))
                .andExpect(jsonPath("$.media_notas").value(nullValue()))
                .andExpect(jsonPath("$.maior_nota").value(nullValue()))
                .andExpect(jsonPath("$.menor_nota").value(nullValue()));
    }

    @Test
    @DisplayName("Retorna indicadores nulos quando nenhuma atividade possui nota")
    void deveRetornarIndicadoresNulosQuandoNenhumaAtividadeTemNota() throws Exception {
        SubmissaoResponseDto emFila = submeter(atividade, ana, "código em fila");
        SubmissaoResponseDto falha = submeter(atividade, ana, "código com falha");
        falharComErro(falha.getId(), "Modelo não respondeu");

        driver.perform(get(uriDesempenho(ana.getId(), turma.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantidade_atividades_avaliadas").value(0))
                .andExpect(jsonPath("$.media_notas").value(nullValue()))
                .andExpect(jsonPath("$.maior_nota").value(nullValue()))
                .andExpect(jsonPath("$.menor_nota").value(nullValue()))
                .andExpect(jsonPath("$.atividades[0].quantidade_submissoes").value(2))
                .andExpect(jsonPath("$.atividades[0].situacao_ultima_submissao").value("FALHA"))
                .andExpect(jsonPath("$.atividades[0].nota").value(nullValue()));
    }

    @Test
    @DisplayName("Isola o desempenho por estudante")
    void deveIsolarDesempenhoPorEstudante() throws Exception {
        SubmissaoResponseDto anaV1 = submeter(atividade, ana, "código ana");
        SubmissaoResponseDto brunoV1 = submeter(atividade, bruno, "código bruno");
        concluirComNota(anaV1.getId(), 8.0);
        concluirComNota(brunoV1.getId(), 5.0);

        driver.perform(get(uriDesempenho(ana.getId(), turma.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estudante.nome").value("Ana"))
                .andExpect(jsonPath("$.atividades[0].quantidade_submissoes").value(1))
                .andExpect(jsonPath("$.atividades[0].nota").value(8.0))
                .andExpect(jsonPath("$.media_notas").value(8.0));

        driver.perform(get(uriDesempenho(bruno.getId(), turma.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estudante.nome").value("Bruno"))
                .andExpect(jsonPath("$.atividades[0].quantidade_submissoes").value(1))
                .andExpect(jsonPath("$.atividades[0].nota").value(5.0))
                .andExpect(jsonPath("$.media_notas").value(5.0));
    }

    @Test
    @DisplayName("Isola o desempenho por turma")
    void deveIsolarDesempenhoPorTurma() throws Exception {
        Turma outraTurma = salvarTurma(professor);
        matricular(outraTurma, ana);
        Atividade outraAtividade = salvarAtividade(outraTurma, "Atividade de outra turma");

        SubmissaoResponseDto anaNaTurma = submeter(atividade, ana, "código na turma A");
        SubmissaoResponseDto anaNaOutraTurma = submeter(outraAtividade, ana, "código na turma B");
        concluirComNota(anaNaTurma.getId(), 8.0);
        concluirComNota(anaNaOutraTurma.getId(), 4.0);

        driver.perform(get(uriDesempenho(ana.getId(), turma.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.atividades.length()").value(1))
                .andExpect(jsonPath("$.atividades[0].atividade.id").value(atividade.getId()))
                .andExpect(jsonPath("$.atividades[0].quantidade_submissoes").value(1))
                .andExpect(jsonPath("$.atividades[0].nota").value(8.0))
                .andExpect(jsonPath("$.media_notas").value(8.0));

        driver.perform(get(uriDesempenho(ana.getId(), outraTurma.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.atividades.length()").value(1))
                .andExpect(jsonPath("$.atividades[0].atividade.id").value(outraAtividade.getId()))
                .andExpect(jsonPath("$.atividades[0].quantidade_submissoes").value(1))
                .andExpect(jsonPath("$.atividades[0].nota").value(4.0))
                .andExpect(jsonPath("$.media_notas").value(4.0));
    }

    @Test
    @DisplayName("Retorna 403 para estudante que não pertence à turma")
    void deveRetornar403ParaEstudanteForaDaTurma() throws Exception {
        Estudante davi = salvarEstudante("Davi");

        driver.perform(get(uriDesempenho(davi.getId(), turma.getId())))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.detail").value("Estudante não pertence à turma"));
    }

    @Test
    @DisplayName("Retorna 403 para estudante removido da turma")
    void deveRetornar403ParaEstudanteRemovidoDaTurma() throws Exception {
        Estudante davi = salvarEstudante("Davi");
        matricular(turma, davi);
        turma.getEstudantes().remove(davi);
        turmaRepository.saveAndFlush(turma);

        driver.perform(get(uriDesempenho(davi.getId(), turma.getId())))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.detail").value("Estudante não pertence à turma"));
    }

    @Test
    @DisplayName("Retorna 404 para estudante ou turma inexistentes")
    void deveRetornar404ParaEstudanteOuTurmaInexistentes() throws Exception {
        driver.perform(get(uriDesempenho(999_999L, turma.getId())))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Estudante não encontrado"));

        driver.perform(get(uriDesempenho(ana.getId(), 999_999L)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Turma não encontrada"));
    }

    @Test
    @DisplayName("Ordena as atividades por prazo e depois por id")
    void deveOrdenarAtividadesPorPrazoEId() throws Exception {
        Atividade atividadeB = salvarAtividade(turma, "Atividade B", LocalDateTime.now().plusDays(1));
        Atividade atividadeC = salvarAtividade(turma, "Atividade C", LocalDateTime.now().plusDays(5));

        driver.perform(get(uriDesempenho(ana.getId(), turma.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.atividades.length()").value(3))
                .andExpect(jsonPath("$.atividades[0].atividade.id").value(atividadeB.getId()))
                .andExpect(jsonPath("$.atividades[1].atividade.id").value(atividadeC.getId()))
                .andExpect(jsonPath("$.atividades[2].atividade.id").value(atividade.getId()));
    }
}
