package br.edu.ufcg.psoftarena.Controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.edu.ufcg.psoftarena.DTO.FeedbackResponseDto;
import br.edu.ufcg.psoftarena.Service.FeedbackService;

@RestController
@RequestMapping(
        value = "/professores/{professorId}/turmas/{turmaId}/feedbacks",
        produces = MediaType.APPLICATION_JSON_VALUE)
public class FeedbackProfessorController {

    @Autowired
    FeedbackService feedbackService;

    @GetMapping
    public ResponseEntity<List<FeedbackResponseDto>> listarFeedbacks(
            @PathVariable Long professorId,
            @PathVariable Long turmaId) {

        return ResponseEntity.ok(
                feedbackService.consultarFeedbacksDaTurma(professorId, turmaId));
    }
}