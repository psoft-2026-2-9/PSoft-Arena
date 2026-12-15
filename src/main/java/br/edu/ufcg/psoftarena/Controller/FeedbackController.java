package br.edu.ufcg.psoftarena.Controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import br.edu.ufcg.psoftarena.DTO.FeedbackPostDto;
import br.edu.ufcg.psoftarena.DTO.FeedbackResponseDto;
import br.edu.ufcg.psoftarena.Service.FeedbackService;
import jakarta.validation.Valid;

@RestController
@RequestMapping(
        value = "/atividades/{atividadeId}/submissoes/{submissaoId}/avaliacao/feedbacks",
        produces = MediaType.APPLICATION_JSON_VALUE)
public class FeedbackController {
    
    @Autowired
    FeedbackService feedbackService;

    @PostMapping
    public ResponseEntity<FeedbackResponseDto> enviarFeedback(
            @PathVariable Long atividadeId,
            @PathVariable Long submissaoId,
            @RequestParam Long estudanteId,
            @RequestBody @Valid FeedbackPostDto dto) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(feedbackService.enviarFeedback(
                        atividadeId, submissaoId, estudanteId, dto));
    }

    @GetMapping
    public ResponseEntity<List<FeedbackResponseDto>> consultarFeedbacks(
            @PathVariable Long atividadeId,
            @PathVariable Long submissaoId,
            @RequestParam Long estudanteId) {

        return ResponseEntity.ok(feedbackService.consultarFeedbacksDoEstudante(
                atividadeId, submissaoId, estudanteId));
    }
}
