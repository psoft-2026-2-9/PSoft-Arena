package br.edu.ufcg.psoftarena.DTO;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ModeloLlmPostPutDto {

    @JsonProperty("nome")
    @NotBlank(message = "Nome do modelo é obrigatório")
    private String nome;

    @JsonProperty("url_api")
    @NotBlank(message = "URL da API é obrigatória")
    private String urlApi;

    @JsonProperty("chave_api")
    @NotBlank(message = "Chave de acesso à API é obrigatória")
    private String chaveApi;
}
