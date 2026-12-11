package br.edu.ufcg.psoftarena.DTO;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DesempenhoEstudanteResponseDto {

    @JsonProperty("estudante")
    private EstudanteResponseDto estudante;

    @JsonProperty("submissao_id")
    private Long submissaoId;

    @JsonProperty("versao")
    private Integer versao;

    @JsonProperty("status")
    private String status;

    @JsonProperty("nota")
    private Double nota;

    @JsonProperty("resultado")
    private ResultadoAvaliacaoResponseDto resultado;
}
