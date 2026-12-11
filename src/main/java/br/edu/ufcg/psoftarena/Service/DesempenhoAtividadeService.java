package br.edu.ufcg.psoftarena.Service;

import br.edu.ufcg.psoftarena.DTO.DesempenhoAtividadeResponseDto;

public interface DesempenhoAtividadeService {

    DesempenhoAtividadeResponseDto consultarDesempenho(Long professorId, Long atividadeId);
}
