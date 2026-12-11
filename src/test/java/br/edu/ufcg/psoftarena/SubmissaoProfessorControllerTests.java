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
import br.edu.ufcg.psoftarena.Model.State.Submissao.EstadoSubmissao;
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
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@DisplayName("Classe de testes da consulta de submissões de uma atividade pelo professor")
public class SubmissaoProfessorControllerTests {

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
    Problema problema;
    Estrategia estrategia;
    Atividade atividade;
    Atividade outraAtividade;

    @BeforeEach
    void setUp() {
        professor = salvarProfessor();
        outroProfessor = salvarProfessor();
        turma = salvarTurma(professor);
        ana = salvarEstudante("Ana");
        bruno = salvarEstudante("Bruno");
        matricular(turma, ana);
        matricular(turma, bruno);

        problema = salvarProblema();
        estrategia = salvarEstrategia();
        atividade = salvarAtividade(turma, "Atividade A");
        outraAtividade = salvarAtividade(turma, "Atividade B");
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
                .codigo("TURMA-PROF-" + contador.incrementAndGet())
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

    void mudarEstado(Long submissaoId, EstadoSubmissao estado) {
        Submissao submissao = submissaoRepository.findById(submissaoId).orElseThrow();
        submissao.mudarEstado(estado);
        submissaoRepository.saveAndFlush(submissao);
    }

    void concluirComNota(Long submissaoId, double nota) {
        mudarEstado(submissaoId, new Concluida());
        avaliacaoRepository.saveAndFlush(Avaliacao.builder()
                .submissao(submissaoRepository.findById(submissaoId).orElseThrow())
                .nota(nota)
                .justificativa("Classes coesas e baixo acoplamento")
                .evidencias(List.of("Arena depende da interface Jogador"))
                .dataHora(LocalDateTime.now())
                .build());
    }

    void falharComErro(Long submissaoId, String erro) {
        mudarEstado(submissaoId, new Falha());
        resultadoModeloRepository.saveAndFlush(ResultadoModelo.builder()
                .submissao(submissaoRepository.findById(submissaoId).orElseThrow())
                .modelo("grok-2")
                .sucesso(false)
                .erro(erro)
                .dataHora(LocalDateTime.now())
                .build());
    }

    String uriSubmissoes(Long professorId, Long atividadeId) {
        return "/professores/" + professorId + "/atividades/" + atividadeId + "/submissoes";
    }

    String uriDetalhe(Long professorId, Long atividadeId, Long submissaoId) {
        return uriSubmissoes(professorId, atividadeId) + "/" + submissaoId;
    }

    @Test
    @DisplayName("Lista todas as versões dos estudantes com estudante, data/hora, versão, status e nota")
    void deveListarSubmissoesDaAtividade() throws Exception {
        SubmissaoResponseDto anaV1 = submeter(atividade, ana, "código ana v1");
        SubmissaoResponseDto brunoV1 = submeter(atividade, bruno, "código bruno v1");
        SubmissaoResponseDto anaV2 = submeter(atividade, ana, "código ana v2");
        concluirComNota(anaV1.getId(), 7.5);

        driver.perform(get(uriSubmissoes(professor.getId(), atividade.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[0].id").value(anaV2.getId()))
                .andExpect(jsonPath("$[0].estudante.id").value(ana.getId()))
                .andExpect(jsonPath("$[0].estudante.nome").value("Ana"))
                .andExpect(jsonPath("$[0].estudante.matricula").value(ana.getMatricula()))
                .andExpect(jsonPath("$[0].data_hora_submissao").exists())
                .andExpect(jsonPath("$[0].versao").value(2))
                .andExpect(jsonPath("$[0].status").value("EMFILA"))
                .andExpect(jsonPath("$[0].nota").value(nullValue()))
                .andExpect(jsonPath("$[0].codigo_fonte").doesNotExist())
                .andExpect(jsonPath("$[1].id").value(anaV1.getId()))
                .andExpect(jsonPath("$[1].versao").value(1))
                .andExpect(jsonPath("$[1].status").value("CONCLUIDA"))
                .andExpect(jsonPath("$[1].nota").value(7.5))
                .andExpect(jsonPath("$[2].id").value(brunoV1.getId()))
                .andExpect(jsonPath("$[2].estudante.nome").value("Bruno"));
    }

    @Test
    @DisplayName("Não lista submissões de outras atividades")
    void naoDeveListarSubmissoesDeOutraAtividade() throws Exception {
        SubmissaoResponseDto daAtividade = submeter(atividade, ana, CODIGO_FONTE);
        submeter(outraAtividade, ana, CODIGO_FONTE);

        driver.perform(get(uriSubmissoes(professor.getId(), atividade.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(daAtividade.getId()));
    }

    @Test
    @DisplayName("Retorna lista vazia quando a atividade não tem submissões")
    void deveRetornarListaVaziaSemSubmissoes() throws Exception {
        driver.perform(get(uriSubmissoes(professor.getId(), atividade.getId())))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }

    @Test
    @DisplayName("Filtra as submissões por status, sem diferenciar maiúsculas")
    void deveFiltrarPorStatus() throws Exception {
        SubmissaoResponseDto comFalha = submeter(atividade, ana, CODIGO_FONTE);
        SubmissaoResponseDto concluida = submeter(atividade, bruno, CODIGO_FONTE);
        falharComErro(comFalha.getId(), "Modelo não respondeu");
        concluirComNota(concluida.getId(), 9.0);

        driver.perform(get(uriSubmissoes(professor.getId(), atividade.getId())).param("status", "falha"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(comFalha.getId()))
                .andExpect(jsonPath("$[0].status").value("FALHA"))
                .andExpect(jsonPath("$[0].nota").value(nullValue()));

        driver.perform(get(uriSubmissoes(professor.getId(), atividade.getId())).param("status", "CONCLUIDA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(concluida.getId()))
                .andExpect(jsonPath("$[0].nota").value(9.0));
    }

    @Test
    @DisplayName("Retorna 400 para status inválido no filtro")
    void deveRetornar400ParaStatusInvalido() throws Exception {
        driver.perform(get(uriSubmissoes(professor.getId(), atividade.getId())).param("status", "APROVADA"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(
                        "Status inválido: APROVADA. Valores aceitos: SUBMETIDA, EMFILA, PROCESSANDO, CONCLUIDA, FALHA"));
    }

    @Test
    @DisplayName("Professor que não é responsável pela turma recebe 403 na lista e no detalhe")
    void deveRetornar403ParaProfessorDeOutraTurma() throws Exception {
        SubmissaoResponseDto submissao = submeter(atividade, ana, CODIGO_FONTE);

        driver.perform(get(uriSubmissoes(outroProfessor.getId(), atividade.getId())))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.detail").value("Professor não é responsável pela turma"));

        driver.perform(get(uriDetalhe(outroProfessor.getId(), atividade.getId(), submissao.getId())))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.detail").value("Professor não é responsável pela turma"));
    }

    @Test
    @DisplayName("Retorna 404 para professor ou atividade inexistentes")
    void deveRetornar404ParaProfessorOuAtividadeInexistentes() throws Exception {
        driver.perform(get(uriSubmissoes(999_999L, atividade.getId())))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Professor não encontrado"));

        driver.perform(get(uriSubmissoes(professor.getId(), 999_999L)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Atividade não encontrada"));
    }

    @Test
    @DisplayName("Continua listando submissões de estudante removido da turma")
    void deveListarSubmissoesDeEstudanteRemovido() throws Exception {
        SubmissaoResponseDto submissao = submeter(atividade, ana, CODIGO_FONTE);
        turma.getEstudantes().remove(ana);
        turmaRepository.saveAndFlush(turma);

        driver.perform(get(uriSubmissoes(professor.getId(), atividade.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(submissao.getId()));
    }

    @Test
    @DisplayName("Detalhe de submissão concluída traz código-fonte e resultado da avaliação")
    void deveRetornarDetalheComResultadoConcluido() throws Exception {
        SubmissaoResponseDto submissao = submeter(atividade, ana, "código detalhado");
        concluirComNota(submissao.getId(), 8.5);

        driver.perform(get(uriDetalhe(professor.getId(), atividade.getId(), submissao.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(submissao.getId()))
                .andExpect(jsonPath("$.estudante.nome").value("Ana"))
                .andExpect(jsonPath("$.versao").value(1))
                .andExpect(jsonPath("$.status").value("CONCLUIDA"))
                .andExpect(jsonPath("$.nota").value(8.5))
                .andExpect(jsonPath("$.codigo_fonte").value("código detalhado"))
                .andExpect(jsonPath("$.resultado.situacao").value("CONCLUIDA"))
                .andExpect(jsonPath("$.resultado.nota").value(8.5))
                .andExpect(jsonPath("$.resultado.justificativa").value("Classes coesas e baixo acoplamento"))
                .andExpect(jsonPath("$.resultado.evidencias[0]").value("Arena depende da interface Jogador"))
                .andExpect(jsonPath("$.resultado.erros").isEmpty());
    }

    @Test
    @DisplayName("Detalhe de submissão em FALHA traz os erros da avaliação")
    void deveRetornarDetalheComResultadoDeFalha() throws Exception {
        SubmissaoResponseDto submissao = submeter(atividade, ana, CODIGO_FONTE);
        falharComErro(submissao.getId(), "Falha na comunicação com o modelo grok-2");

        driver.perform(get(uriDetalhe(professor.getId(), atividade.getId(), submissao.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("FALHA"))
                .andExpect(jsonPath("$.nota").value(nullValue()))
                .andExpect(jsonPath("$.resultado.situacao").value("FALHA"))
                .andExpect(jsonPath("$.resultado.nota").value(nullValue()))
                .andExpect(jsonPath("$.resultado.erros[0]").value("Falha na comunicação com o modelo grok-2"));
    }

    @Test
    @DisplayName("Detalhe de submissão ainda não avaliada traz resultado nulo")
    void deveRetornarDetalheSemResultadoQuandoPendente() throws Exception {
        SubmissaoResponseDto submissao = submeter(atividade, ana, CODIGO_FONTE);

        driver.perform(get(uriDetalhe(professor.getId(), atividade.getId(), submissao.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("EMFILA"))
                .andExpect(jsonPath("$.codigo_fonte").value(CODIGO_FONTE))
                .andExpect(jsonPath("$.resultado").value(nullValue()));
    }

    @Test
    @DisplayName("Retorna 404 para submissão de outra atividade ou inexistente")
    void deveRetornar404ParaSubmissaoForaDaAtividade() throws Exception {
        SubmissaoResponseDto deOutraAtividade = submeter(outraAtividade, ana, CODIGO_FONTE);

        driver.perform(get(uriDetalhe(professor.getId(), atividade.getId(), deOutraAtividade.getId())))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Submissão não encontrada"));

        driver.perform(get(uriDetalhe(professor.getId(), atividade.getId(), 999_999L)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Submissão não encontrada"));
    }
}
