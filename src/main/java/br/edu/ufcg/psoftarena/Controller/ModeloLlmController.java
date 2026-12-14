package br.edu.ufcg.psoftarena.Controller;

import br.edu.ufcg.psoftarena.DTO.ModeloLlmPostPutDto;
import br.edu.ufcg.psoftarena.DTO.ModeloLlmResponseDto;
import br.edu.ufcg.psoftarena.Service.ModeloLlmService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping(value = "/modelos-llm", produces = MediaType.APPLICATION_JSON_VALUE)
public class ModeloLlmController {

    private final ModeloLlmService modeloLlmService;

    @PostMapping
    public ResponseEntity<ModeloLlmResponseDto> criarModelo(@RequestBody @Valid ModeloLlmPostPutDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(modeloLlmService.criarModelo(dto));
    }

    @GetMapping
    public ResponseEntity<List<ModeloLlmResponseDto>> listarModelos() {
        return ResponseEntity.ok(modeloLlmService.listarModelos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ModeloLlmResponseDto> consultarModelo(@PathVariable Long id) {
        return ResponseEntity.ok(modeloLlmService.consultarModelo(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ModeloLlmResponseDto> editarModelo(
            @PathVariable Long id,
            @RequestBody @Valid ModeloLlmPostPutDto dto) {
        return ResponseEntity.ok(modeloLlmService.editarModelo(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> removerModelo(@PathVariable Long id) {
        modeloLlmService.removerModelo(id);
        return ResponseEntity.noContent().build();
    }
}
