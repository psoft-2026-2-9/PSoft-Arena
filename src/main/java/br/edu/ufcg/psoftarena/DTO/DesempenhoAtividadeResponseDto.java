package br.edu.ufcg.psoftarena.DTO;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DesempenhoAtividadeResponseDto {

    @JsonProperty("quantidade_estudantes")
    private int quantidadeEstudantes;

    @JsonProperty("quantidade_estudantes_submeteram") // pode ser maior que quantidade de estudantes, 
                                                      // ja que estamos contanto estudantes que não fazem mais parte da turma
    private int quantidadeEstudantesSubmeteram;

    @JsonProperty("quantidade_avaliacoes_concluidas")
    private int quantidadeAvaliacoesConcluidas;

    @JsonProperty("media_notas")
    private Double mediaNotas;

    @JsonProperty("maior_nota")
    private Double maiorNota;

    @JsonProperty("menor_nota")
    private Double menorNota;

    @JsonProperty("estudantes")
    private List<DesempenhoEstudanteResponseDto> estudantes;
}
