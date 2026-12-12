package br.edu.ufcg.psoftarena.Service;

import br.edu.ufcg.psoftarena.DTO.AtividadeResumoDto;
import br.edu.ufcg.psoftarena.DTO.DesempenhoAtividadeEstudanteResponseDto;
import br.edu.ufcg.psoftarena.DTO.DesempenhoEstudanteTurmaResponseDto;
import br.edu.ufcg.psoftarena.DTO.EstudanteResponseDto;
import br.edu.ufcg.psoftarena.DTO.ResultadoAvaliacaoResponseDto;
import br.edu.ufcg.psoftarena.DTO.TurmaResumoDto;
import br.edu.ufcg.psoftarena.Exception.RecursoNaoEncontradoException;
import br.edu.ufcg.psoftarena.Model.Atividade;
import br.edu.ufcg.psoftarena.Model.Estudante;
import br.edu.ufcg.psoftarena.Model.Submissao;
import br.edu.ufcg.psoftarena.Model.Turma;
import br.edu.ufcg.psoftarena.Repository.AtividadeRepository;
import br.edu.ufcg.psoftarena.Repository.EstudanteRepository;
import br.edu.ufcg.psoftarena.Repository.SubmissaoRepository;
import br.edu.ufcg.psoftarena.Repository.TurmaRepository;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.DoubleSummaryStatistics;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class DesempenhoEstudantePadraoService implements DesempenhoEstudanteService {

    @Autowired
    EstudanteRepository estudanteRepository;

    @Autowired
    TurmaRepository turmaRepository;

    @Autowired
    AtividadeRepository atividadeRepository;

    @Autowired
    SubmissaoRepository submissaoRepository;

    @Autowired
    TurmaCrudService turmaCrudService;

    @Autowired
    MontadorResultadoAvaliacao montadorResultadoAvaliacao;

    @Autowired
    ModelMapper modelMapper;

    @Override
    @Transactional(readOnly = true)
    public DesempenhoEstudanteTurmaResponseDto consultarDesempenho(Long estudanteId, Long turmaId) {
        Estudante estudante = buscarEstudante(estudanteId);
        Turma turma = buscarTurma(turmaId);
        turmaCrudService.validarEstudantePertenceTurma(turmaId, estudanteId);

        List<Atividade> atividades = atividadeRepository.findByTurmaIdOrderByPrazoAscIdAsc(turmaId);
        List<Submissao> submissoes = submissaoRepository
                .findByEstudanteIdAndAtividadeTurmaIdOrderByAtividadeIdAscVersaoDesc(estudanteId, turmaId);

        Map<Long, List<Submissao>> submissoesPorAtividade = submissoes.stream()
                .collect(Collectors.groupingBy(submissao -> submissao.getAtividade().getId()));

        List<DesempenhoAtividadeEstudanteResponseDto> desempenhos = atividades.stream()
                .map(atividade -> toDesempenho(
                        atividade, submissoesPorAtividade.getOrDefault(atividade.getId(), List.of())))
                .toList();

        List<Double> notas = desempenhos.stream()
                .map(DesempenhoAtividadeEstudanteResponseDto::getNota)
                .filter(Objects::nonNull)
                .toList();

        DoubleSummaryStatistics estatisticas = notas.stream()
                .mapToDouble(Double::doubleValue)
                .summaryStatistics();

        return DesempenhoEstudanteTurmaResponseDto.builder()
                .estudante(modelMapper.map(estudante, EstudanteResponseDto.class))
                .turma(modelMapper.map(turma, TurmaResumoDto.class))
                .quantidadeAtividadesAvaliadas(notas.size())
                .mediaNotas(notas.isEmpty() ? null : arredondar(estatisticas.getAverage()))
                .maiorNota(notas.isEmpty() ? null : estatisticas.getMax())
                .menorNota(notas.isEmpty() ? null : estatisticas.getMin())
                .atividades(desempenhos)
                .build();
    }

    private Estudante buscarEstudante(Long estudanteId) {
        return estudanteRepository.findById(estudanteId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Estudante não encontrado"));
    }

    private Turma buscarTurma(Long turmaId) {
        return turmaRepository.findById(turmaId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Turma não encontrada"));
    }

    private DesempenhoAtividadeEstudanteResponseDto toDesempenho(
            Atividade atividade, List<Submissao> submissoes) {
        Submissao ultimaSubmissao = submissoes.stream()
                .max(Comparator.comparingInt(Submissao::getVersao))
                .orElse(null);

        Submissao ultimaConcluida = submissoes.stream()
                .filter(submissao -> "CONCLUIDA".equals(submissao.getEstadoSubmissao().getCodigo()))
                .max(Comparator.comparingInt(Submissao::getVersao))
                .orElse(null);

        return DesempenhoAtividadeEstudanteResponseDto.builder()
                .atividade(AtividadeResumoDto.builder()
                        .id(atividade.getId())
                        .titulo(atividade.getTitulo())
                        .build())
                .quantidadeSubmissoes(submissoes.size())
                .situacaoUltimaSubmissao(ultimaSubmissao == null
                        ? null
                        : ultimaSubmissao.getEstadoSubmissao().getCodigo())
                .nota(notaDaSubmissao(ultimaConcluida))
                .build();
    }

    private Double notaDaSubmissao(Submissao submissao) {
        if (submissao == null) {
            return null;
        }

        try {
            return montadorResultadoAvaliacao.montar(submissao)
                    .filter(resultado -> "CONCLUIDA".equals(resultado.getSituacao()))
                    .map(ResultadoAvaliacaoResponseDto::getNota)
                    .orElse(null);
        } catch (RecursoNaoEncontradoException exception) {
            return null;
        }
    }

    private double arredondar(double valor) {
        return Math.round(valor * 100) / 100.0;
    }
}
