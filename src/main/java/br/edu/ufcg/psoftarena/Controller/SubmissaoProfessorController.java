package br.edu.ufcg.psoftarena.Controller;

import br.edu.ufcg.psoftarena.DTO.SubmissaoAtividadeDetalheResponseDto;
import br.edu.ufcg.psoftarena.DTO.SubmissaoAtividadeResponseDto;
import br.edu.ufcg.psoftarena.Service.SubmissaoProfessorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping(value = "/professores/{professorId}/atividades/{atividadeId}/submissoes",
        produces = MediaType.APPLICATION_JSON_VALUE)
public class SubmissaoProfessorController {

    @Autowired
    SubmissaoProfessorService submissaoProfessorService;

    @GetMapping
    public ResponseEntity<List<SubmissaoAtividadeResponseDto>> listarSubmissoes(
            @PathVariable Long professorId, @PathVariable Long atividadeId,
            @RequestParam(required = false) String status) {
        return ResponseEntity.ok(submissaoProfessorService.listarSubmissoesDaAtividade(professorId, atividadeId, status));
    }

    @GetMapping("/{submissaoId}")
    public ResponseEntity<SubmissaoAtividadeDetalheResponseDto> consultarSubmissao(
            @PathVariable Long professorId, @PathVariable Long atividadeId, @PathVariable Long submissaoId) {
        return ResponseEntity.ok(
                submissaoProfessorService.consultarSubmissaoDaAtividade(professorId, atividadeId, submissaoId));
    }
}
