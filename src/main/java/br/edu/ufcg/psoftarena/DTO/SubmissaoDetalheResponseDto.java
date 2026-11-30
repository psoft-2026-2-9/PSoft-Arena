package br.edu.ufcg.psoftarena.DTO;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonUnwrapped;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SubmissaoDetalheResponseDto {

    @JsonUnwrapped
    private HistoricoSubmissaoResponseDto historico;

    //esse dto leva os detalhes do codigo fonte da submissao
    @JsonProperty("codigo_fonte")
    private String codigoFonte;
}