package br.edu.ufcg.psoftarena.Controller;

import br.edu.ufcg.psoftarena.DTO.RankingResponseDto;
import br.edu.ufcg.psoftarena.Service.RankingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(produces = MediaType.APPLICATION_JSON_VALUE)
public class RankingController {

    @Autowired
    RankingService rankingService;

    @GetMapping("/estudantes/{estudanteId}/turmas/{turmaId}/ranking")
    public ResponseEntity<RankingResponseDto> consultarRankingTurmaEstudante(
            @PathVariable Long estudanteId, @PathVariable Long turmaId) {
        return ResponseEntity.ok(rankingService.consultarRankingTurmaEstudante(estudanteId, turmaId));
    }

    @GetMapping("/estudantes/{estudanteId}/atividades/{atividadeId}/ranking")
    public ResponseEntity<RankingResponseDto> consultarRankingAtividadeEstudante(
            @PathVariable Long estudanteId, @PathVariable Long atividadeId) {
        return ResponseEntity.ok(rankingService.consultarRankingAtividadeEstudante(estudanteId, atividadeId));
    }

    @GetMapping("/professores/{professorId}/turmas/{turmaId}/ranking")
    public ResponseEntity<RankingResponseDto> consultarRankingTurmaProfessor(
            @PathVariable Long professorId, @PathVariable Long turmaId) {
        return ResponseEntity.ok(rankingService.consultarRankingTurmaProfessor(professorId, turmaId));
    }

    @GetMapping("/professores/{professorId}/atividades/{atividadeId}/ranking")
    public ResponseEntity<RankingResponseDto> consultarRankingAtividadeProfessor(
            @PathVariable Long professorId, @PathVariable Long atividadeId) {
        return ResponseEntity.ok(rankingService.consultarRankingAtividadeProfessor(professorId, atividadeId));
    }
}
