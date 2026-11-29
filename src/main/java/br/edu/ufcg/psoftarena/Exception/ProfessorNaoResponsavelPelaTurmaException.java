package br.edu.ufcg.psoftarena.Exception;

public class ProfessorNaoResponsavelPelaTurmaException extends RuntimeException {

    public ProfessorNaoResponsavelPelaTurmaException() {
        super("Professor não é responsável pela turma");
    }
}
