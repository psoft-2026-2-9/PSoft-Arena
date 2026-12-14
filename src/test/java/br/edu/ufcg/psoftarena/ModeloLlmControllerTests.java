package br.edu.ufcg.psoftarena;

import br.edu.ufcg.psoftarena.DTO.ModeloLlmPostPutDto;
import br.edu.ufcg.psoftarena.ENUM.StatusProblema;
import br.edu.ufcg.psoftarena.ENUM.StatusTurma;
import br.edu.ufcg.psoftarena.ENUM.TipoEstrategia;
import br.edu.ufcg.psoftarena.Model.Atividade;
import br.edu.ufcg.psoftarena.Model.Estrategia;
import br.edu.ufcg.psoftarena.Model.ModeloLlm;
import br.edu.ufcg.psoftarena.Model.Problema;
import br.edu.ufcg.psoftarena.Model.Professor;
import br.edu.ufcg.psoftarena.Model.State.Atividade.AtividadeAberta;
import br.edu.ufcg.psoftarena.Model.Turma;
import br.edu.ufcg.psoftarena.Repository.AtividadeRepository;
import br.edu.ufcg.psoftarena.Repository.EstrategiaRepository;
import br.edu.ufcg.psoftarena.Repository.ModeloLlmRepository;
import br.edu.ufcg.psoftarena.Repository.ProblemaRepository;
import br.edu.ufcg.psoftarena.Repository.ProfessorRepository;
import br.edu.ufcg.psoftarena.Repository.TurmaRepository;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.encrypt.TextEncryptor;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@DisplayName("Classe de testes de cadastro e configuração de modelos de LLM (US18)")
class ModeloLlmControllerTests {

    @Autowired
    MockMvc driver;

    @Autowired
    ModeloLlmRepository modeloLlmRepository;

    @Autowired
    AtividadeRepository atividadeRepository;

    @Autowired
    TurmaRepository turmaRepository;

    @Autowired
    ProblemaRepository problemaRepository;

    @Autowired
    EstrategiaRepository estrategiaRepository;

    @Autowired
    ProfessorRepository professorRepository;

    @Autowired
    TextEncryptor textEncryptor;

    ObjectMapper objectMapper = new ObjectMapper();

    ModeloLlm salvarModelo(String nome, String urlApi, String chave) {
        return modeloLlmRepository.save(ModeloLlm.builder()
                .nome(nome)
                .urlApi(urlApi)
                .chaveApiCriptografada(textEncryptor.encrypt(chave))
                .build());
    }

    Atividade salvarAtividade(String titulo) {
        Professor professor = professorRepository.save(Professor.builder().nome("Prof").build());
        Turma turma = turmaRepository.save(Turma.builder()
                .nome("Turma " + titulo)
                .codigo("COD-" + titulo + "-" + System.nanoTime())
                .periodoLetivo("2026.2")
                .professor(professor)
                .status(StatusTurma.ATIVA)
                .build());
        Problema problema = problemaRepository.save(Problema.builder()
                .titulo("Problema " + titulo)
                .descricao("Descrição")
                .requisitosFuncionais(List.of("RF1"))
                .requisitosDeProjeto(List.of("RP1"))
                .status(StatusProblema.ATIVO)
                .build());
        Estrategia estrategia = estrategiaRepository.save(Estrategia.builder()
                .nome("Estratégia " + titulo)
                .tipo(TipoEstrategia.CODE_SMELLS)
                .descricao("Avalia code smells")
                .prompt("Analise o código.")
                .build());
        return atividadeRepository.save(Atividade.builder()
                .titulo(titulo)
                .descricao("Descrição " + titulo)
                .prazo(LocalDateTime.now().plusDays(7))
                .status(new AtividadeAberta())
                .turma(turma)
                .problema(problema)
                .estrategia(estrategia)
                .llmModelo("grok-2")
                .llmUrlApi("https://api.x.ai/v1")
                .llmChaveApiCriptografada(textEncryptor.encrypt("sk-padrao"))
                .build());
    }

    @Test
    void deveCadastrarConsultarEditarERemoverModeloSemExporChaveApi() throws Exception {
        String corpo = objectMapper.writeValueAsString(ModeloLlmPostPutDto.builder()
                .nome("grok-3")
                .urlApi("https://api.x.ai/v1")
                .chaveApi("sk-secreta-123")
                .build());

        String criadoJson = driver.perform(post("/modelos-llm")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nome").value("grok-3"))
                .andExpect(jsonPath("$.url_api").value("https://api.x.ai/v1"))
                .andExpect(jsonPath("$.chave_api").doesNotExist())
                .andExpect(jsonPath("$.chaveApiCriptografada").doesNotExist())
                .andReturn().getResponse().getContentAsString();

        Long id = objectMapper.readTree(criadoJson).get("id").asLong();
        ModeloLlm salvo = modeloLlmRepository.findById(id).orElseThrow();
        assertNotEquals("sk-secreta-123", salvo.getChaveApiCriptografada());
        assertEquals("sk-secreta-123", textEncryptor.decrypt(salvo.getChaveApiCriptografada()));

        driver.perform(get("/modelos-llm"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nome").value("grok-3"))
                .andExpect(jsonPath("$[0].chave_api").doesNotExist());

        driver.perform(get("/modelos-llm/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("grok-3"))
                .andExpect(jsonPath("$.chave_api").doesNotExist());

        String edicao = objectMapper.writeValueAsString(ModeloLlmPostPutDto.builder()
                .nome("grok-3-mini")
                .urlApi("https://api.x.ai/v2")
                .chaveApi("sk-nova-456")
                .build());

        driver.perform(put("/modelos-llm/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(edicao))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("grok-3-mini"))
                .andExpect(jsonPath("$.url_api").value("https://api.x.ai/v2"))
                .andExpect(jsonPath("$.chave_api").doesNotExist());

        ModeloLlm atualizado = modeloLlmRepository.findById(id).orElseThrow();
        assertEquals("sk-nova-456", textEncryptor.decrypt(atualizado.getChaveApiCriptografada()));

        driver.perform(delete("/modelos-llm/{id}", id))
                .andExpect(status().isNoContent());

        assertFalse(modeloLlmRepository.existsById(id));
    }

    @Test
    void deveValidarCamposObrigatoriosERecursosInexistentes() throws Exception {
        String invalido = objectMapper.writeValueAsString(ModeloLlmPostPutDto.builder()
                .nome(" ")
                .urlApi("")
                .chaveApi("")
                .build());

        driver.perform(post("/modelos-llm")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalido))
                .andExpect(status().isBadRequest());

        driver.perform(get("/modelos-llm/{id}", 9999L))
                .andExpect(status().isNotFound());
        driver.perform(delete("/modelos-llm/{id}", 9999L))
                .andExpect(status().isNotFound());
    }

    @Test
    void deveAssociarERemoverModelosAdicionaisNaAtividadeMantendoLlmPadraoECadastro() throws Exception {
        ModeloLlm modelo = salvarModelo("claude-sonnet", "https://api.anthropic.com/v1", "sk-ant");
        Atividade atividade1 = salvarAtividade("Atividade 1");
        Atividade atividade2 = salvarAtividade("Atividade 2");

        driver.perform(post("/atividades/{atividadeId}/modelos-llm/{modeloId}", atividade1.getId(), modelo.getId()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.atividade_id").value(atividade1.getId()))
                .andExpect(jsonPath("$.llm_padrao.modelo").value("grok-2"))
                .andExpect(jsonPath("$.llm_padrao.url_api").value("https://api.x.ai/v1"))
                .andExpect(jsonPath("$.modelos_adicionais.length()").value(1))
                .andExpect(jsonPath("$.modelos_adicionais[0].nome").value("claude-sonnet"))
                .andExpect(jsonPath("$.modelos_adicionais[0].chave_api").doesNotExist());

        // Mesmo modelo pode ser utilizado em várias atividades
        driver.perform(post("/atividades/{atividadeId}/modelos-llm/{modeloId}", atividade2.getId(), modelo.getId()))
                .andExpect(status().isCreated());

        // Não permite duplicar o mesmo modelo adicional na mesma atividade
        driver.perform(post("/atividades/{atividadeId}/modelos-llm/{modeloId}", atividade1.getId(), modelo.getId()))
                .andExpect(status().isConflict());

        driver.perform(get("/atividades/{atividadeId}/modelos-llm", atividade1.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.llm_padrao.modelo").value("grok-2"))
                .andExpect(jsonPath("$.modelos_adicionais.length()").value(1));

        // Remove da atividade sem remover do cadastro do sistema
        driver.perform(delete("/atividades/{atividadeId}/modelos-llm/{modeloId}", atividade1.getId(), modelo.getId()))
                .andExpect(status().isNoContent());

        assertTrue(modeloLlmRepository.existsById(modelo.getId()));

        driver.perform(get("/atividades/{atividadeId}/modelos-llm", atividade1.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.llm_padrao.modelo").value("grok-2"))
                .andExpect(jsonPath("$.modelos_adicionais").isEmpty());
    }

    @Test
    void deveDesvincularModeloDasAtividadesAoRemoverDoCadastro() throws Exception {
        ModeloLlm modelo = salvarModelo("claude-sonnet", "https://api.anthropic.com/v1", "sk-ant");
        Atividade atividade1 = salvarAtividade("Atividade 1");
        Atividade atividade2 = salvarAtividade("Atividade 2");

        driver.perform(post("/atividades/{atividadeId}/modelos-llm/{modeloId}", atividade1.getId(), modelo.getId()))
                .andExpect(status().isCreated());
        driver.perform(post("/atividades/{atividadeId}/modelos-llm/{modeloId}", atividade2.getId(), modelo.getId()))
                .andExpect(status().isCreated());

        driver.perform(delete("/modelos-llm/{id}", modelo.getId()))
                .andExpect(status().isNoContent());

        assertFalse(modeloLlmRepository.existsById(modelo.getId()));

        driver.perform(get("/atividades/{atividadeId}/modelos-llm", atividade1.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.llm_padrao.modelo").value("grok-2"))
                .andExpect(jsonPath("$.modelos_adicionais").isEmpty());

        driver.perform(get("/atividades/{atividadeId}/modelos-llm", atividade2.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.llm_padrao.modelo").value("grok-2"))
                .andExpect(jsonPath("$.modelos_adicionais").isEmpty());
    }
}
