package br.edu.ufcg.psoftarena.Service;

import br.edu.ufcg.psoftarena.DTO.EstudanteResponseDto;
import br.edu.ufcg.psoftarena.DTO.SubmissaoAtividadeDetalheResponseDto;
import br.edu.ufcg.psoftarena.DTO.SubmissaoAtividadeResponseDto;
import br.edu.ufcg.psoftarena.Exception.ProfessorNaoResponsavelPelaTurmaException;
import br.edu.ufcg.psoftarena.Exception.RecursoNaoEncontradoException;
import br.edu.ufcg.psoftarena.Exception.RequisicaoInvalidaException;
import br.edu.ufcg.psoftarena.Model.Atividade;
import br.edu.ufcg.psoftarena.Model.Avaliacao;
import br.edu.ufcg.psoftarena.Model.Professor;
import br.edu.ufcg.psoftarena.Model.State.Submissao.EstadoSubmissao;
import br.edu.ufcg.psoftarena.Model.State.Submissao.EstadoSubmissaoConverter;
import br.edu.ufcg.psoftarena.Model.Submissao;
import br.edu.ufcg.psoftarena.Repository.AtividadeRepository;
import br.edu.ufcg.psoftarena.Repository.AvaliacaoRepository;
import br.edu.ufcg.psoftarena.Repository.ProfessorRepository;
import br.edu.ufcg.psoftarena.Repository.SubmissaoRepository;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class SubmissaoProfessorPadraoService implements SubmissaoProfessorService {

    @Autowired
    SubmissaoRepository submissaoRepository;

    @Autowired
    AtividadeRepository atividadeRepository;

    @Autowired
    ProfessorRepository professorRepository;

    @Autowired
    AvaliacaoRepository avaliacaoRepository;

    @Autowired
    MontadorResultadoAvaliacao montadorResultadoAvaliacao;

    @Autowired
    ModelMapper modelMapper;

    @Override
    @Transactional(readOnly = true)
    public List<SubmissaoAtividadeResponseDto> listarSubmissoesDaAtividade(
            Long professorId, Long atividadeId, String status) {
        validarProfessorResponsavel(professorId, atividadeId);

        List<Submissao> submissoes = status == null || status.isBlank()
                ? submissaoRepository.findByAtividadeIdOrderByEstudanteNomeAscEstudanteIdAscVersaoDesc(atividadeId)
                : submissaoRepository.findByAtividadeIdAndEstadoSubmissaoOrderByEstudanteNomeAscEstudanteIdAscVersaoDesc(
                        atividadeId, converterStatus(status));

        Map<Long, Double> notasPorSubmissao = buscarNotas(submissoes);

        return submissoes.stream()
                .map(submissao -> toResponse(submissao, notasPorSubmissao.get(submissao.getId())))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public SubmissaoAtividadeDetalheResponseDto consultarSubmissaoDaAtividade(
            Long professorId, Long atividadeId, Long submissaoId) {
        validarProfessorResponsavel(professorId, atividadeId);

        Submissao submissao = submissaoRepository.findByIdAndAtividadeId(submissaoId, atividadeId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Submissão não encontrada"));

        Double nota = avaliacaoRepository.findBySubmissaoId(submissaoId)
                .map(Avaliacao::getNota)
                .orElse(null);

        return SubmissaoAtividadeDetalheResponseDto.builder()
                .submissao(toResponse(submissao, nota))
                .codigoFonte(submissao.getCodigoFonte())
                .resultado(montadorResultadoAvaliacao.montar(submissao).orElse(null))
                .build();
    }

    private void validarProfessorResponsavel(Long professorId, Long atividadeId) {
        Professor professor = professorRepository.findById(professorId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Professor não encontrado"));
        Atividade atividade = atividadeRepository.findById(atividadeId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Atividade não encontrada"));

        if (!atividade.getTurma().temComoResponsavel(professor)) {
            throw new ProfessorNaoResponsavelPelaTurmaException();
        }
    }

    private EstadoSubmissao converterStatus(String status) {
        return EstadoSubmissaoConverter.buscarPorCodigo(status.trim().toUpperCase(Locale.ROOT))
                .orElseThrow(() -> new RequisicaoInvalidaException("Status inválido: " + status
                        + ". Valores aceitos: " + String.join(", ", EstadoSubmissaoConverter.codigosValidos())));
    }

    private Map<Long, Double> buscarNotas(List<Submissao> submissoes) {
        if (submissoes.isEmpty()) {
            return Map.of();
        }

        List<Long> submissaoIds = submissoes.stream().map(Submissao::getId).toList();
        return avaliacaoRepository.findBySubmissaoIdIn(submissaoIds).stream()
                .collect(Collectors.toMap(avaliacao -> avaliacao.getSubmissao().getId(), Avaliacao::getNota));
    }

    private SubmissaoAtividadeResponseDto toResponse(Submissao submissao, Double nota) {
        return SubmissaoAtividadeResponseDto.builder()
                .id(submissao.getId())
                .estudante(modelMapper.map(submissao.getEstudante(), EstudanteResponseDto.class))
                .dataHoraSubmissao(submissao.getDataHoraSubmissao())
                .versao(submissao.getVersao())
                .status(submissao.getEstadoSubmissao().getCodigo())
                .nota(nota)
                .build();
    }
}
