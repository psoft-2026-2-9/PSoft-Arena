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
public class DesempenhoEstudanteTurmaResponseDto {

    @JsonProperty("estudante")
    private EstudanteResponseDto estudante;

    @JsonProperty("turma")
    private TurmaResumoDto turma;

    @JsonProperty("quantidade_atividades_avaliadas")
    private int quantidadeAtividadesAvaliadas;

    @JsonProperty("media_notas")
    private Double mediaNotas;

    @JsonProperty("maior_nota")
    private Double maiorNota;

    @JsonProperty("menor_nota")
    private Double menorNota;

    @JsonProperty("atividades")
    private List<DesempenhoAtividadeEstudanteResponseDto> atividades;
}
