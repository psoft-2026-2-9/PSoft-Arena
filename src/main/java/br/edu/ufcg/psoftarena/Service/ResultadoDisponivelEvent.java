package br.edu.ufcg.psoftarena.Service;

import br.edu.ufcg.psoftarena.Model.Estudante;
import lombok.Value;

@Value
public class ResultadoDisponivelEvent {
    Long submissaoId;
    Estudante estudante;
    boolean falha;
}
