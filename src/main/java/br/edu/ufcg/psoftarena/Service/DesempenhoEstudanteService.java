package br.edu.ufcg.psoftarena.Service;

import br.edu.ufcg.psoftarena.DTO.DesempenhoEstudanteTurmaResponseDto;

public interface DesempenhoEstudanteService {

    DesempenhoEstudanteTurmaResponseDto consultarDesempenho(Long estudanteId, Long turmaId);
}
