package br.edu.ufcg.psoftarena.Service;

import br.edu.ufcg.psoftarena.DTO.FeedbackPostDto;
import br.edu.ufcg.psoftarena.DTO.FeedbackResponseDto;
import java.util.List;

public interface FeedbackService {
    
    FeedbackResponseDto enviarFeedback(Long atividadeId, Long submissaoId, Long estudanteId, FeedbackPostDto dto);

    List<FeedbackResponseDto> consultarFeedbacksDoEstudante(Long atividadeId, Long submissaoId, Long estudanteId);

    List<FeedbackResponseDto> consultarFeedbacksDaTurma(Long professorId, Long turmaId);
}
