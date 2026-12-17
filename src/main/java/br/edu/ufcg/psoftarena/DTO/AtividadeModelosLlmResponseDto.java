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
public class AtividadeModelosLlmResponseDto {

    @JsonProperty("atividade_id")
    private Long atividadeId;

    @JsonProperty("llm_padrao")
    private LlmPadraoDto llmPadrao;

    @JsonProperty("modelos_adicionais")
    private List<ModeloLlmResponseDto> modelosAdicionais;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class LlmPadraoDto {

        @JsonProperty("modelo")
        private String modelo;

        @JsonProperty("url_api")
        private String urlApi;
    }
}
