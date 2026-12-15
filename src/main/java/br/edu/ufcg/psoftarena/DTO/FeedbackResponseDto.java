package br.edu.ufcg.psoftarena.DTO;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import br.edu.ufcg.psoftarena.ENUM.ConcordanciaFeedback;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FeedbackResponseDto {
    @JsonProperty("id")
    private Long id;

    @JsonProperty("avaliacao_id")
    private Long avaliacaoId;

    @JsonProperty("submissao_id")
    private Long submissaoId;

    @JsonProperty("estudante")
    private EstudanteResponseDto estudante;

    @JsonProperty("atividade")
    private AtividadeResumoDto atividade;

    @JsonProperty("comentario")
    private String comentario;

    @JsonProperty("concordancia")
    private ConcordanciaFeedback concordancia;

    @JsonProperty("data_hora")
    private LocalDateTime dataHora;
}
