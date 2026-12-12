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
public class DesempenhoAtividadeEstudanteResponseDto {

    @JsonProperty("atividade")
    private AtividadeResumoDto atividade;

    @JsonProperty("quantidade_submissoes")
    private int quantidadeSubmissoes;

    @JsonProperty("situacao_ultima_submissao")
    private String situacaoUltimaSubmissao;

    @JsonProperty("nota")
    private Double nota;
}
