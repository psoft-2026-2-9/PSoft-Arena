package br.edu.ufcg.psoftarena.Controller;

import br.edu.ufcg.psoftarena.Service.ExportacaoResultadosAtividadeService;
import br.edu.ufcg.psoftarena.Service.ExportacaoResultadosTurmaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;

@RestController
@RequestMapping(value = "/professores/{professorId}", produces = "text/csv")
public class ExportacaoResultadosController {

    private static final MediaType CSV_UTF8 = MediaType.parseMediaType("text/csv;charset=UTF-8");

    @Autowired
    ExportacaoResultadosAtividadeService exportacaoResultadosAtividadeService;

    @Autowired
    ExportacaoResultadosTurmaService exportacaoResultadosTurmaService;

    @GetMapping("/atividades/{atividadeId}/resultados.csv")
    public ResponseEntity<byte[]> exportarResultadosDaAtividade(
            @PathVariable Long professorId,
            @PathVariable Long atividadeId) {
        String csv = exportacaoResultadosAtividadeService
                .exportar(professorId, atividadeId);

        return respostaCsv(csv, "resultados-atividade-" + atividadeId + ".csv");
    }

    @GetMapping("/turmas/{turmaId}/resultados.csv")
    public ResponseEntity<byte[]> exportarResultadosDaTurma(
            @PathVariable Long professorId,
            @PathVariable Long turmaId) {
        String csv = exportacaoResultadosTurmaService
                .exportar(professorId, turmaId);

        return respostaCsv(csv, "resultados-turma-" + turmaId + ".csv");
    }

    private ResponseEntity<byte[]> respostaCsv(String csv, String nomeArquivo) {
        return ResponseEntity.ok()
                .contentType(CSV_UTF8)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + nomeArquivo + "\"")
                .body(csv.getBytes(StandardCharsets.UTF_8));
    }
}
