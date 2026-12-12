package br.edu.ufcg.psoftarena.DTO;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public record RankingResponseDto(
        @JsonProperty("turma_id") Long turmaId,
        @JsonProperty("atividade_id") Long atividadeId,
        List<Posicao> ranking) {

    public record Posicao(int posicao, Participante estudante, double pontuacao) {}

    public record Participante(Long id, String nome) {}
}
