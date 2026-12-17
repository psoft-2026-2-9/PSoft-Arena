package br.edu.ufcg.psoftarena.Service;

import br.edu.ufcg.psoftarena.Exception.ProfessorNaoResponsavelPelaTurmaException;
import br.edu.ufcg.psoftarena.Exception.RecursoNaoEncontradoException;
import br.edu.ufcg.psoftarena.Model.Atividade;
import br.edu.ufcg.psoftarena.Model.Estudante;
import br.edu.ufcg.psoftarena.Model.Professor;
import br.edu.ufcg.psoftarena.Model.State.Submissao.Concluida;
import br.edu.ufcg.psoftarena.Model.Submissao;
import br.edu.ufcg.psoftarena.Model.Turma;
import br.edu.ufcg.psoftarena.Repository.AvaliacaoRepository;
import br.edu.ufcg.psoftarena.Repository.ProfessorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public abstract class ExportacaoResultadosTemplate implements ExportacaoResultadosService {

    private static final String CABECALHO =
            "estudante,matricula,atividade,quantidade_submissoes,ultima_submissao,status,nota";

    @Autowired
    protected ProfessorRepository professorRepository;

    @Autowired
    protected AvaliacaoRepository avaliacaoRepository;

    @Override
    @Transactional(readOnly = true)
    public String exportar(Long professorId, Long recursoId) {
        Professor professor = buscarProfessor(professorId);
        DadosExportacao dados = carregarDados(recursoId);
        validarProfessorResponsavel(professor, dados.turma());

        return gerarCsv(
                montarLinhas(dados),
                avaliacaoRepository.buscarNotas(dados.submissoes()));
    }

    protected abstract DadosExportacao carregarDados(Long recursoId);

    protected List<LinhaExportacao> montarLinhas(DadosExportacao dados) {
        Map<Long, Map<Long, List<Submissao>>> submissoesPorAtividadeEEstudante = dados.submissoes().stream()
                .collect(Collectors.groupingBy(
                        submissao -> submissao.getAtividade().getId(),
                        Collectors.groupingBy(submissao -> submissao.getEstudante().getId())));

        List<LinhaExportacao> linhas = new ArrayList<>();
        for (Atividade atividade : dados.atividades()) {
            Map<Long, List<Submissao>> submissoesPorEstudante = submissoesPorAtividadeEEstudante
                    .getOrDefault(atividade.getId(), Map.of());

            Map<Long, Estudante> estudantes = new HashMap<>();
            dados.turma().getEstudantes()
                    .forEach(estudante -> estudantes.put(estudante.getId(), estudante));
            submissoesPorEstudante.values().stream()
                    .flatMap(List::stream)
                    .forEach(submissao -> estudantes.put(
                            submissao.getEstudante().getId(), submissao.getEstudante()));

            estudantes.values().stream()
                    .sorted(Comparator.comparing(Estudante::getNome).thenComparing(Estudante::getId))
                    .map(estudante -> new LinhaExportacao(
                            estudante,
                            atividade,
                            submissoesPorEstudante.getOrDefault(estudante.getId(), List.of())))
                    .forEach(linhas::add);
        }
        return linhas;
    }

    protected String gerarCsv(List<LinhaExportacao> linhas, Map<Long, Double> notasPorSubmissao) {
        StringBuilder csv = new StringBuilder(CABECALHO).append('\n');

        for (LinhaExportacao linha : linhas) {
            Submissao ultimaSubmissao = linha.submissoes().stream()
                    .max(Comparator.comparingInt(Submissao::getVersao))
                    .orElse(null);
            Submissao ultimaConcluida = linha.submissoes().stream()
                    .filter(submissao -> submissao.getEstadoSubmissao() instanceof Concluida)
                    .max(Comparator.comparingInt(Submissao::getVersao))
                    .orElse(null);
            Double nota = ultimaConcluida == null
                    ? null
                    : notasPorSubmissao.get(ultimaConcluida.getId());

            csv.append(escapar(linha.estudante().getNome())).append(',')
                    .append(escapar(linha.estudante().getMatricula())).append(',')
                    .append(escapar(linha.atividade().getTitulo())).append(',')
                    .append(linha.submissoes().size()).append(',')
                    .append(ultimaSubmissao == null ? "" : ultimaSubmissao.getVersao()).append(',')
                    .append(ultimaSubmissao == null
                            ? ""
                            : escapar(ultimaSubmissao.getEstadoSubmissao().getCodigo())).append(',')
                    .append(nota == null ? "" : nota).append('\n');
        }

        return csv.toString();
    }

    private void validarProfessorResponsavel(Professor professor, Turma turma) {
        if (!turma.temComoResponsavel(professor)) {
            throw new ProfessorNaoResponsavelPelaTurmaException();
        }
    }

    private Professor buscarProfessor(Long professorId) {
        return professorRepository.findById(professorId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Professor não encontrado"));
    }

    private String escapar(String valor) {
        if (valor == null) {
            return "";
        }
        if (!valor.contains(",") && !valor.contains("\"")
                && !valor.contains("\n") && !valor.contains("\r")) {
            return valor;
        }
        return "\"" + valor.replace("\"", "\"\"") + "\"";
    }

    protected record DadosExportacao(
            Turma turma,
            List<Atividade> atividades,
            List<Submissao> submissoes) {
    }

    protected record LinhaExportacao(
            Estudante estudante,
            Atividade atividade,
            List<Submissao> submissoes) {
    }
}
