package br.edu.ufcg.psoftarena;

import org.junit.jupiter.api.Test;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class RankingControllerTests extends DesempenhoTestBase {

    @Test
    void atividadeConsideraSomenteParticipantesEAvancaPosicaoAposEmpate() throws Exception {
        concluirComNota(submeter(atividade, bruno, "B").getId(), 9);
        concluirComNota(submeter(atividade, ana, "A").getId(), 9);
        submeter(atividade, carla, "C");
        matricular(turma, salvarEstudante("Daniel"));

        driver.perform(get("/estudantes/{id}/atividades/{atividade}/ranking", ana.getId(), atividade.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ranking.length()").value(3))
                .andExpect(jsonPath("$.ranking[0].estudante.nome").value("Ana"))
                .andExpect(jsonPath("$.ranking[0].estudante.email").doesNotExist())
                .andExpect(jsonPath("$.ranking[0].posicao").value(1))
                .andExpect(jsonPath("$.ranking[1].posicao").value(1))
                .andExpect(jsonPath("$.ranking[2].posicao").value(3))
                .andExpect(jsonPath("$.ranking[2].pontuacao").value(0.0));
    }

    @Test
    void turmaUsaUltimaNotaConcluidaPorAtividadeEIncluiQuemNaoSubmeteu() throws Exception {
        concluirComNota(submeter(atividade, ana, "A1").getId(), 10);
        concluirComNota(submeter(atividade, ana, "A2").getId(), 6);
        submeter(atividade, ana, "A3");
        concluirComNota(submeter(salvarAtividade(turma, "B"), ana, "B").getId(), 8);
        concluirComNota(submeter(atividade, bruno, "B1").getId(), 8);

        driver.perform(get("/professores/{id}/turmas/{turma}/ranking", professor.getId(), turma.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ranking[0].estudante.nome").value("Bruno"))
                .andExpect(jsonPath("$.ranking[0].pontuacao").value(8.0))
                .andExpect(jsonPath("$.ranking[1].pontuacao").value(7.0))
                .andExpect(jsonPath("$.ranking[2].pontuacao").value(0.0));
    }

    @Test
    void semEntregasAtividadeFicaVaziaETurmaEmpataEmZero() throws Exception {
        driver.perform(get("/professores/{id}/atividades/{atividade}/ranking", professor.getId(), atividade.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ranking").isEmpty());
        driver.perform(get("/estudantes/{id}/turmas/{turma}/ranking", ana.getId(), turma.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ranking[2].posicao").value(1));
    }

    @Test
    void bloqueiaConsultasSemVinculo() throws Exception {
        Long externo = salvarEstudante("Externo").getId();
        long outro = salvarProfessor().getId();
        driver.perform(get("/estudantes/{id}/turmas/{turma}/ranking", externo, turma.getId()))
                .andExpect(status().isForbidden());
        driver.perform(get("/estudantes/{id}/atividades/{atividade}/ranking", externo, atividade.getId()))
                .andExpect(status().isForbidden());
        driver.perform(get("/professores/{id}/turmas/{turma}/ranking", outro, turma.getId()))
                .andExpect(status().isForbidden());
        driver.perform(get("/professores/{id}/atividades/{atividade}/ranking", outro, atividade.getId()))
                .andExpect(status().isForbidden());
    }
}
