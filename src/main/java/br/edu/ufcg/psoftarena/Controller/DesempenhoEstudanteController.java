package br.edu.ufcg.psoftarena.Controller;

import br.edu.ufcg.psoftarena.DTO.DesempenhoEstudanteTurmaResponseDto;
import br.edu.ufcg.psoftarena.Service.DesempenhoEstudanteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value = "/estudantes/{estudanteId}/turmas/{turmaId}/desempenho",
        produces = MediaType.APPLICATION_JSON_VALUE)
public class DesempenhoEstudanteController {

    @Autowired
    DesempenhoEstudanteService desempenhoEstudanteService;

    @GetMapping
    public ResponseEntity<DesempenhoEstudanteTurmaResponseDto> consultarDesempenho(
            @PathVariable Long estudanteId, @PathVariable Long turmaId) {
        return ResponseEntity.ok(desempenhoEstudanteService.consultarDesempenho(estudanteId, turmaId));
    }
}
