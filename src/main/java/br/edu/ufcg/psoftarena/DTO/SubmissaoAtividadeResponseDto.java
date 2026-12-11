package br.edu.ufcg.psoftarena.DTO;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SubmissaoAtividadeResponseDto {

    @JsonProperty("id")
    private Long id;

    @JsonProperty("estudante")
    private EstudanteResponseDto estudante;

    @JsonProperty("data_hora_submissao")
    private LocalDateTime dataHoraSubmissao;

    @JsonProperty("versao")
    private int versao;

    @JsonProperty("status")
    private String status;

    @JsonProperty("nota")
    private Double nota;
}
