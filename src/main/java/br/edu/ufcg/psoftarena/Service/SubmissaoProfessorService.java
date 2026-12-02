package br.edu.ufcg.psoftarena.Service;

import br.edu.ufcg.psoftarena.DTO.SubmissaoAtividadeDetalheResponseDto;
import br.edu.ufcg.psoftarena.DTO.SubmissaoAtividadeResponseDto;

import java.util.List;

public interface SubmissaoProfessorService {

    List<SubmissaoAtividadeResponseDto> listarSubmissoesDaAtividade(Long professorId, Long atividadeId, String status);

    SubmissaoAtividadeDetalheResponseDto consultarSubmissaoDaAtividade(
            Long professorId, Long atividadeId, Long submissaoId);
}
