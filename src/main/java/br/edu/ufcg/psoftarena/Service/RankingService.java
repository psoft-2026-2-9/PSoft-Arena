package br.edu.ufcg.psoftarena.Service;

import br.edu.ufcg.psoftarena.DTO.RankingResponseDto;

public interface RankingService {

    RankingResponseDto consultarRankingTurmaEstudante(Long estudanteId, Long turmaId);

    RankingResponseDto consultarRankingAtividadeEstudante(Long estudanteId, Long atividadeId);

    RankingResponseDto consultarRankingTurmaProfessor(Long professorId, Long turmaId);

    RankingResponseDto consultarRankingAtividadeProfessor(Long professorId, Long atividadeId);
}
