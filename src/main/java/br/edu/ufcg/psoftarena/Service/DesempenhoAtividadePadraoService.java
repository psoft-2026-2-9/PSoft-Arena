package br.edu.ufcg.psoftarena.Service;

import br.edu.ufcg.psoftarena.DTO.DesempenhoAtividadeResponseDto;
import br.edu.ufcg.psoftarena.DTO.DesempenhoEstudanteResponseDto;
import br.edu.ufcg.psoftarena.DTO.EstudanteResponseDto;
import br.edu.ufcg.psoftarena.DTO.ResultadoAvaliacaoResponseDto;
import br.edu.ufcg.psoftarena.Exception.ProfessorNaoResponsavelPelaTurmaException;
import br.edu.ufcg.psoftarena.Exception.RecursoNaoEncontradoException;
import br.edu.ufcg.psoftarena.Exception.RegraNegocioException;
import br.edu.ufcg.psoftarena.Model.Atividade;
import br.edu.ufcg.psoftarena.Model.Estudante;
import br.edu.ufcg.psoftarena.Model.Professor;
import br.edu.ufcg.psoftarena.Model.Submissao;
import br.edu.ufcg.psoftarena.Repository.AtividadeRepository;
import br.edu.ufcg.psoftarena.Repository.ProfessorRepository;
import br.edu.ufcg.psoftarena.Repository.SubmissaoRepository;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.DoubleSummaryStatistics;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class DesempenhoAtividadePadraoService implements DesempenhoAtividadeService {

    @Autowired
    SubmissaoRepository submissaoRepository;

    @Autowired
    AtividadeRepository atividadeRepository;

    @Autowired
    ProfessorRepository professorRepository;

    @Autowired
    MontadorResultadoAvaliacao montadorResultadoAvaliacao;

    @Autowired
    ModelMapper modelMapper;

    @Override
    @Transactional(readOnly = true)
    public DesempenhoAtividadeResponseDto consultarDesempenho(Long professorId, Long atividadeId) {
        Atividade atividade = buscarAtividadeDoProfessor(professorId, atividadeId);

        if (!atividade.estaConcluida()) {
            throw new RegraNegocioException("Somente atividades concluídas podem ter o desempenho consultado");
        }

        List<Submissao> submissoes = submissaoRepository
                .findByAtividadeIdOrderByEstudanteNomeAscEstudanteIdAscVersaoDesc(atividadeId);

        Map<Long, List<Submissao>> submissoesPorEstudante = submissoes.stream()
                .collect(Collectors.groupingBy(submissao -> submissao.getEstudante().getId()));

        Map<Long, Estudante> estudantes = new HashMap<>();
        atividade.getTurma().getEstudantes()
                .forEach(estudante -> estudantes.put(estudante.getId(), estudante));
        submissoes.forEach(submissao -> estudantes.put(
                submissao.getEstudante().getId(), submissao.getEstudante()));

        List<DesempenhoEstudanteResponseDto> desempenhos = estudantes.values().stream()
                .sorted(Comparator.comparing(Estudante::getNome).thenComparing(Estudante::getId))
                .map(estudante -> toDesempenho(
                        estudante, submissoesPorEstudante.getOrDefault(estudante.getId(), List.of())))
                .toList();

        List<Double> notas = desempenhos.stream()
                .map(DesempenhoEstudanteResponseDto::getNota)
                .filter(Objects::nonNull)
                .toList();

        DoubleSummaryStatistics estatisticas = notas.stream()
                .mapToDouble(Double::doubleValue)
                .summaryStatistics();

        return DesempenhoAtividadeResponseDto.builder()
                .quantidadeEstudantes(estudantes.size())
                .quantidadeEstudantesSubmeteram(submissoesPorEstudante.size())
                .quantidadeAvaliacoesConcluidas((int) desempenhos.stream()
                        .filter(desempenho -> "CONCLUIDA".equals(desempenho.getStatus()))
                        .count())
                .mediaNotas(notas.isEmpty() ? null : arredondar(estatisticas.getAverage()))
                .maiorNota(notas.isEmpty() ? null : estatisticas.getMax())
                .menorNota(notas.isEmpty() ? null : estatisticas.getMin())
                .estudantes(desempenhos)
                .build();
    }

    private Atividade buscarAtividadeDoProfessor(Long professorId, Long atividadeId) {
        Professor professor = professorRepository.findById(professorId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Professor não encontrado"));
        Atividade atividade = atividadeRepository.findById(atividadeId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Atividade não encontrada"));

        if (!atividade.getTurma().temComoResponsavel(professor)) {
            throw new ProfessorNaoResponsavelPelaTurmaException();
        }

        return atividade;
    }

    private DesempenhoEstudanteResponseDto toDesempenho(Estudante estudante, List<Submissao> submissoes) {
        Submissao submissao = escolherSubmissao(submissoes);
        ResultadoAvaliacaoResponseDto resultado = submissao == null
                ? null
                : montadorResultadoAvaliacao.montar(submissao).orElse(null);

        return DesempenhoEstudanteResponseDto.builder()
                .estudante(modelMapper.map(estudante, EstudanteResponseDto.class))
                .submissaoId(submissao == null ? null : submissao.getId())
                .versao(submissao == null ? null : submissao.getVersao())
                .status(submissao == null ? null : submissao.getEstadoSubmissao().getCodigo())
                .nota(resultado == null ? null : resultado.getNota())
                .resultado(resultado)
                .build();
    }

    private Submissao escolherSubmissao(List<Submissao> submissoes) {
        Optional<Submissao> concluida = submissoes.stream()
                .filter(submissao -> "CONCLUIDA".equals(submissao.getEstadoSubmissao().getCodigo()))
                .max(Comparator.comparingInt(Submissao::getVersao));

        return concluida.orElseGet(() -> submissoes.stream()
                .max(Comparator.comparingInt(Submissao::getVersao))
                .orElse(null));
    }

    private double arredondar(double valor) {
        return Math.round(valor * 100) / 100.0;
    }
}
