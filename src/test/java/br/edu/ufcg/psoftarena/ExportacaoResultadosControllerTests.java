package br.edu.ufcg.psoftarena;

import br.edu.ufcg.psoftarena.DTO.SubmissaoResponseDto;
import br.edu.ufcg.psoftarena.Model.Atividade;
import br.edu.ufcg.psoftarena.Model.Estudante;
import br.edu.ufcg.psoftarena.Model.Professor;
import br.edu.ufcg.psoftarena.Model.State.Submissao.Falha;
import br.edu.ufcg.psoftarena.Model.Submissao;
import br.edu.ufcg.psoftarena.Model.Turma;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;

import java.nio.charset.StandardCharsets;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DisplayName("Classe de testes da exportação de resultados em CSV")
public class ExportacaoResultadosControllerTests extends DesempenhoTestBase {

    String uriAtividade(Long professorId, Long atividadeId) {
        return "/professores/" + professorId + "/atividades/" + atividadeId + "/resultados.csv";
    }

    String uriTurma(Long professorId, Long turmaId) {
        return "/professores/" + professorId + "/turmas/" + turmaId + "/resultados.csv";
    }

    void falhar(Long submissaoId) {
        Submissao submissao = submissaoRepository.findById(submissaoId).orElseThrow();
        submissao.mudarEstado(new Falha());
        submissaoRepository.saveAndFlush(submissao);
    }

    String csv(MvcResult result) throws Exception {
        return result.getResponse().getContentAsString(StandardCharsets.UTF_8);
    }

    @Test
    @DisplayName("Exporta os resultados de uma atividade em CSV")
    void deveExportarResultadosDaAtividade() throws Exception {
        SubmissaoResponseDto anaV1 = submeter(atividade, ana, "código ana v1");
        SubmissaoResponseDto anaV2 = submeter(atividade, ana, "código ana v2");
        SubmissaoResponseDto brunoV1 = submeter(atividade, bruno, "código bruno v1");
        concluirComNota(anaV1.getId(), 6.0);
        concluirComNota(anaV2.getId(), 8.5);
        concluirComNota(brunoV1.getId(), 7.0);

        MvcResult result = driver.perform(get(uriAtividade(professor.getId(), atividade.getId())))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.parseMediaType("text/csv")))
                .andExpect(header().string(
                        HttpHeaders.CONTENT_DISPOSITION,
                        containsString("resultados-atividade-" + atividade.getId() + ".csv")))
                .andReturn();

        String csv = csv(result);
        String[] linhas = csv.split("\\R");

        assertEquals("estudante,matricula,atividade,quantidade_submissoes,ultima_submissao,status,nota",
                linhas[0]);
        assertTrue(csv.contains("Ana," + ana.getMatricula()
                + ",Atividade A,2,2,CONCLUIDA,8.5"));
        assertTrue(csv.contains("Bruno," + bruno.getMatricula()
                + ",Atividade A,1,1,CONCLUIDA,7.0"));
        assertTrue(csv.contains("Carla," + carla.getMatricula()
                + ",Atividade A,0,,,"));
        assertEquals(4, linhas.length);
    }

    @Test
    @DisplayName("Usa o status da última submissão e a nota da última concluída")
    void deveUsarNotaDaUltimaConcluidaComStatusDaUltimaSubmissao() throws Exception {
        SubmissaoResponseDto v1 = submeter(atividade, ana, "código v1");
        concluirComNota(v1.getId(), 7.0);
        SubmissaoResponseDto v2 = submeter(atividade, ana, "código v2");
        falhar(v2.getId());

        String csv = csv(driver.perform(get(uriAtividade(professor.getId(), atividade.getId())))
                .andExpect(status().isOk())
                .andReturn());

        assertTrue(csv.contains("Ana," + ana.getMatricula()
                + ",Atividade A,2,2,FALHA,7.0"));
    }

    @Test
    @DisplayName("Exporta os resultados de todas as atividades da turma")
    void deveExportarResultadosDaTurma() throws Exception {
        Atividade atividadeB = salvarAtividade(turma, "Atividade B");
        SubmissaoResponseDto anaA = submeter(atividade, ana, "código ana A");
        SubmissaoResponseDto brunoB = submeter(atividadeB, bruno, "código bruno B");
        concluirComNota(anaA.getId(), 8.0);
        concluirComNota(brunoB.getId(), 9.0);

        MvcResult result = driver.perform(get(uriTurma(professor.getId(), turma.getId())))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.parseMediaType("text/csv")))
                .andExpect(header().string(
                        HttpHeaders.CONTENT_DISPOSITION,
                        containsString("resultados-turma-" + turma.getId() + ".csv")))
                .andReturn();

        String csv = csv(result);
        String[] linhas = csv.split("\\R");

        assertEquals(7, linhas.length);
        assertTrue(csv.contains("Ana," + ana.getMatricula()
                + ",Atividade A,1,1,CONCLUIDA,8.0"));
        assertTrue(csv.contains("Ana," + ana.getMatricula()
                + ",Atividade B,0,,,"));
        assertTrue(csv.contains("Bruno," + bruno.getMatricula()
                + ",Atividade A,0,,,"));
        assertTrue(csv.contains("Bruno," + bruno.getMatricula()
                + ",Atividade B,1,1,CONCLUIDA,9.0"));
        assertTrue(csv.contains("Carla," + carla.getMatricula()
                + ",Atividade A,0,,,"));
        assertTrue(csv.contains("Carla," + carla.getMatricula()
                + ",Atividade B,0,,,"));
    }

    @Test
    @DisplayName("Mantém estudante removido que possui submissão")
    void deveIncluirEstudanteRemovidoComSubmissao() throws Exception {
        SubmissaoResponseDto submissao = submeter(atividade, ana, "código ana");
        concluirComNota(submissao.getId(), 8.0);

        turma.getEstudantes().remove(ana);
        turmaRepository.saveAndFlush(turma);

        String csv = csv(driver.perform(get(uriAtividade(professor.getId(), atividade.getId())))
                .andExpect(status().isOk())
                .andReturn());

        assertTrue(csv.contains("Ana," + ana.getMatricula()
                + ",Atividade A,1,1,CONCLUIDA,8.0"));
    }

    @Test
    @DisplayName("Escapa campos com vírgula e aspas")
    void deveEscaparCamposDoCsv() throws Exception {
        Estudante estudante = salvarEstudante("Ana, \"A\"");
        matricular(turma, estudante);
        Atividade atividadeEspecial = salvarAtividade(turma, "Atividade, \"B\"");
        SubmissaoResponseDto submissao = submeter(atividadeEspecial, estudante, "código");
        concluirComNota(submissao.getId(), 8.0);

        String csv = csv(driver.perform(get(uriAtividade(professor.getId(), atividadeEspecial.getId())))
                .andExpect(status().isOk())
                .andReturn());

        assertTrue(csv.contains("\"Ana, \"\"A\"\"\"," + estudante.getMatricula()
                + ",\"Atividade, \"\"B\"\"\",1,1,CONCLUIDA,8.0"));
    }

    @Test
    @DisplayName("Retorna 403 quando o professor não é responsável pela turma")
    void deveRetornar403ParaProfessorNaoResponsavel() throws Exception {
        Professor outroProfessor = salvarProfessor();

        driver.perform(get(uriAtividade(outroProfessor.getId(), atividade.getId())))
                .andExpect(status().isForbidden());

        driver.perform(get(uriTurma(outroProfessor.getId(), turma.getId())))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Retorna 404 para professor, atividade ou turma inexistentes")
    void deveRetornar404ParaRecursosInexistentes() throws Exception {
        driver.perform(get(uriAtividade(999_999L, atividade.getId())))
                .andExpect(status().isNotFound());

        driver.perform(get(uriAtividade(professor.getId(), 999_999L)))
                .andExpect(status().isNotFound());

        driver.perform(get(uriTurma(999_999L, turma.getId())))
                .andExpect(status().isNotFound());

        driver.perform(get(uriTurma(professor.getId(), 999_999L)))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Exporta apenas o cabeçalho quando a turma não tem atividades")
    void deveExportarApenasCabecalhoSemAtividades() throws Exception {
        Turma turmaVazia = salvarTurma(professor);

        String csv = csv(driver.perform(get(uriTurma(professor.getId(), turmaVazia.getId())))
                .andExpect(status().isOk())
                .andReturn());

        assertEquals("estudante,matricula,atividade,quantidade_submissoes,"
                + "ultima_submissao,status,nota\n", csv);
    }
}
