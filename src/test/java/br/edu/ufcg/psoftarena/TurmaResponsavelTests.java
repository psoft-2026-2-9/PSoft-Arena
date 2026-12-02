package br.edu.ufcg.psoftarena;

import br.edu.ufcg.psoftarena.Model.Professor;
import br.edu.ufcg.psoftarena.Model.Turma;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Testes da regra de professor responsável pela turma")
class TurmaResponsavelTests {

    @Test
    @DisplayName("Professor da turma é responsável")
    void professorDaTurmaEhResponsavel() {
        Turma turma = Turma.builder().professor(Professor.builder().id(1000L).build()).build();

        assertTrue(turma.temComoResponsavel(Professor.builder().id(1000L).build()));
    }

    @Test
    @DisplayName("Outro professor não é responsável")
    void outroProfessorNaoEhResponsavel() {
        Turma turma = Turma.builder().professor(Professor.builder().id(1L).build()).build();

        assertFalse(turma.temComoResponsavel(Professor.builder().id(2L).build()));
    }

    @Test
    @DisplayName("Turma sem professor não tem responsável")
    void turmaSemProfessorNaoTemResponsavel() {
        Turma turma = Turma.builder().build();

        assertFalse(turma.temComoResponsavel(Professor.builder().id(1L).build()));
    }
}
