package br.edu.ufcg.psoftarena.DTO;

import com.fasterxml.jackson.annotation.JsonProperty;

import br.edu.ufcg.psoftarena.ENUM.ConcordanciaFeedback;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FeedbackPostDto {

    @JsonProperty("comentario")
    @NotBlank(message = "Comentário é obrigatório")
    private String comentario;  

    @JsonProperty("concordancia")
    @NotNull(message = "Concordância é obrigatória")
    private ConcordanciaFeedback concordancia;
}
