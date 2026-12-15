package br.edu.ufcg.psoftarena.Service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.edu.ufcg.psoftarena.DTO.AtividadeResumoDto;
import br.edu.ufcg.psoftarena.DTO.EstudanteResponseDto;
import br.edu.ufcg.psoftarena.DTO.FeedbackPostDto;
import br.edu.ufcg.psoftarena.DTO.FeedbackResponseDto;
import br.edu.ufcg.psoftarena.Exception.ProfessorNaoResponsavelPelaTurmaException;
import br.edu.ufcg.psoftarena.Exception.RecursoNaoEncontradoException;
import br.edu.ufcg.psoftarena.Exception.RegraNegocioException;
import br.edu.ufcg.psoftarena.Model.Atividade;
import br.edu.ufcg.psoftarena.Model.Avaliacao;
import br.edu.ufcg.psoftarena.Model.Feedback;
import br.edu.ufcg.psoftarena.Model.Professor;
import br.edu.ufcg.psoftarena.Model.Submissao;
import br.edu.ufcg.psoftarena.Model.Turma;
import br.edu.ufcg.psoftarena.Repository.AtividadeRepository;
import br.edu.ufcg.psoftarena.Repository.AvaliacaoRepository;
import br.edu.ufcg.psoftarena.Repository.EstudanteRepository;
import br.edu.ufcg.psoftarena.Repository.FeedbackRepository;
import br.edu.ufcg.psoftarena.Repository.ProfessorRepository;
import br.edu.ufcg.psoftarena.Repository.SubmissaoRepository;
import br.edu.ufcg.psoftarena.Repository.TurmaRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class FeedbackPadraoService implements FeedbackService {

    private final FeedbackRepository feedbackRepository;
    private final SubmissaoRepository submissaoRepository;
    private final AvaliacaoRepository avaliacaoRepository;
    private final AtividadeRepository atividadeRepository;
    private final EstudanteRepository estudanteRepository;
    private final ProfessorRepository professorRepository;
    private final TurmaRepository turmaRepository;
    private final TurmaCrudService turmaCrudService;

    @Override
    @Transactional
    public FeedbackResponseDto enviarFeedback(
            Long atividadeId,
            Long submissaoId,
            Long estudanteId,
            FeedbackPostDto dto) {

        Atividade atividade = getExistingAtividade(atividadeId);
        validarEstudanteDaAtividade(atividade, estudanteId);

        Submissao submissao = getExistingSubmissao(atividadeId, submissaoId, estudanteId);

        if (!submissao.getEstadoSubmissao().permiteFeedback()) {
            throw new RegraNegocioException(
                    "Feedback só pode ser enviado após a conclusão da avaliação");
        }

        Avaliacao avaliacao = getExistingAvaliacao(submissaoId);

        Feedback feedback = Feedback.builder()
                .avaliacao(avaliacao)
                .comentario(dto.getComentario())
                .concordancia(dto.getConcordancia())
                .dataHora(LocalDateTime.now())
                .build();

        return toResponse(feedbackRepository.save(feedback));
    }

    @Override
    @Transactional(readOnly = true)
    public List<FeedbackResponseDto> consultarFeedbacksDoEstudante(Long atividadeId, Long submissaoId, Long estudanteId) {

        Atividade atividade = getExistingAtividade(atividadeId);
        validarEstudanteDaAtividade(atividade, estudanteId);
        getExistingSubmissao(atividadeId, submissaoId, estudanteId);

        return feedbackRepository.buscarDoEstudante(submissaoId, estudanteId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<FeedbackResponseDto> consultarFeedbacksDaTurma(
            Long professorId,
            Long turmaId) {

        Professor professor = getExistingProfessor(professorId);
        Turma turma = getExistingTurma(turmaId);

        if (!turma.temComoResponsavel(professor)) {
            throw new ProfessorNaoResponsavelPelaTurmaException();
        }

        return feedbackRepository.buscarDaTurma(turmaId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private void validarEstudanteDaAtividade(Atividade atividade, Long estudanteId) {
        getExistingEstudante(estudanteId);
        turmaCrudService.validarEstudantePertenceTurma(
                atividade.getTurma().getId(), estudanteId);
    }

    private Submissao getExistingSubmissao(
            Long atividadeId,
            Long submissaoId,
            Long estudanteId) {

        return submissaoRepository
                .findByIdAndAtividadeIdAndEstudanteId(
                        submissaoId, atividadeId, estudanteId)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Submissão não encontrada"));
    }

    private Avaliacao getExistingAvaliacao(Long submissaoId) {
        return avaliacaoRepository.findBySubmissaoId(submissaoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Avaliação não encontrada"));
    }

    private Atividade getExistingAtividade(Long id) {
        return atividadeRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Atividade não encontrada"));
    }

    private br.edu.ufcg.psoftarena.Model.Estudante getExistingEstudante(Long id) {
        return estudanteRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Estudante não encontrado"));
    }

    private Professor getExistingProfessor(Long id) {
        return professorRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Professor não encontrado"));
    }

    private Turma getExistingTurma(Long id) {
        return turmaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Turma não encontrada"));
    }

    private FeedbackResponseDto toResponse(Feedback feedback) {
        Avaliacao avaliacao = feedback.getAvaliacao();
        Submissao submissao = avaliacao.getSubmissao();

        return FeedbackResponseDto.builder()
                .id(feedback.getId())
                .avaliacaoId(avaliacao.getId())
                .submissaoId(submissao.getId())
                .estudante(EstudanteResponseDto.builder()
                        .id(submissao.getEstudante().getId())
                        .nome(submissao.getEstudante().getNome())
                        .matricula(submissao.getEstudante().getMatricula())
                        .email(submissao.getEstudante().getEmail())
                        .build())
                .atividade(AtividadeResumoDto.builder()
                        .id(submissao.getAtividade().getId())
                        .titulo(submissao.getAtividade().getTitulo())
                        .build())
                .comentario(feedback.getComentario())
                .concordancia(feedback.getConcordancia())
                .dataHora(feedback.getDataHora())
                .build();
    }

}
