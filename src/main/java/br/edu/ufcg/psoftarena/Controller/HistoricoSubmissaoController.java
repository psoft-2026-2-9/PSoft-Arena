package br.edu.ufcg.psoftarena.Controller;

import br.edu.ufcg.psoftarena.DTO.HistoricoSubmissaoResponseDto;
import br.edu.ufcg.psoftarena.DTO.SubmissaoDetalheResponseDto;
import br.edu.ufcg.psoftarena.Service.SubmissaoCrudService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import org.springframework.web.bind.annotation.RequestParam;


@RestController
@RequestMapping(value = "/submissoes", produces = MediaType.APPLICATION_JSON_VALUE)
public class HistoricoSubmissaoController {
   
    @Autowired 
    SubmissaoCrudService submissaoCrudService;

    @GetMapping("/estudante/{estudanteId}")
     public ResponseEntity<List<HistoricoSubmissaoResponseDto>> listarHistorico(
            @PathVariable Long estudanteId) {
        return ResponseEntity.ok(submissaoCrudService.listarHistoricoSubmissoes(estudanteId));
    }

    @GetMapping("/{submissaoId}/estudante/{estudanteId}")
    public ResponseEntity<SubmissaoDetalheResponseDto> consultarDetalhe(
            @PathVariable Long submissaoId, @PathVariable Long estudanteId) {
        return ResponseEntity.ok(submissaoCrudService.consultarDetalheSubmissao(submissaoId, estudanteId));
    }
    
}
