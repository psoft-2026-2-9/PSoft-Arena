package br.edu.ufcg.psoftarena.Controller;

import br.edu.ufcg.psoftarena.DTO.DesempenhoAtividadeResponseDto;
import br.edu.ufcg.psoftarena.Service.DesempenhoAtividadeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value = "/professores/{professorId}/atividades/{atividadeId}/desempenho",
        produces = MediaType.APPLICATION_JSON_VALUE)
public class DesempenhoAtividadeController {

    @Autowired
    DesempenhoAtividadeService desempenhoAtividadeService;

    @GetMapping
    public ResponseEntity<DesempenhoAtividadeResponseDto> consultarDesempenho(
            @PathVariable Long professorId, @PathVariable Long atividadeId) {
        return ResponseEntity.ok(desempenhoAtividadeService.consultarDesempenho(professorId, atividadeId));
    }
}
