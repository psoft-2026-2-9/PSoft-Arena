package br.edu.ufcg.psoftarena.Service;

import br.edu.ufcg.psoftarena.DTO.RankingResponseDto;
import br.edu.ufcg.psoftarena.Exception.ProfessorNaoResponsavelPelaTurmaException;
import br.edu.ufcg.psoftarena.Exception.RecursoNaoEncontradoException;
import br.edu.ufcg.psoftarena.Model.Atividade;
import br.edu.ufcg.psoftarena.Model.Turma;
import br.edu.ufcg.psoftarena.Repository.*;
import br.edu.ufcg.psoftarena.Service.Ranking.RankingAtividade;
import br.edu.ufcg.psoftarena.Service.Ranking.RankingTurma;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RankingPadraoService implements RankingService {

    private final TurmaRepository turmaRepository;
    private final AtividadeRepository atividadeRepository;
    private final ProfessorRepository professorRepository;
    private final EstudanteRepository estudanteRepository;
    private final TurmaCrudService turmaCrudService;
    private final RankingAtividade rankingAtividade;
    private final RankingTurma rankingTurma;

    @Override
    public RankingResponseDto consultarRankingTurmaEstudante(Long estudanteId, Long turmaId) {
        Turma turma = turmaRepository.findById(turmaId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Turma não encontrada"));
        validarEstudante(estudanteId, turma);
        return rankingTurma.gerarRanking(turma);
    }

    @Override
    public RankingResponseDto consultarRankingAtividadeEstudante(Long estudanteId, Long atividadeId) {
        Atividade atividade = atividadeRepository.findById(atividadeId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Atividade não encontrada"));
        validarEstudante(estudanteId, atividade.getTurma());
        return rankingAtividade.gerarRanking(atividade);
    }

    @Override
    public RankingResponseDto consultarRankingTurmaProfessor(Long professorId, Long turmaId) {
        Turma turma = turmaRepository.findById(turmaId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Turma não encontrada"));
        validarProfessor(professorId, turma);
        return rankingTurma.gerarRanking(turma);
    }

    @Override
    public RankingResponseDto consultarRankingAtividadeProfessor(Long professorId, Long atividadeId) {
        Atividade atividade = atividadeRepository.findById(atividadeId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Atividade não encontrada"));
        validarProfessor(professorId, atividade.getTurma());
        return rankingAtividade.gerarRanking(atividade);
    }

    private void validarEstudante(Long estudanteId, Turma turma) {
        if (!estudanteRepository.existsById(estudanteId)) {
            throw new RecursoNaoEncontradoException("Estudante não encontrado");
        }
        turmaCrudService.validarEstudantePertenceTurma(turma.getId(), estudanteId);
    }

    private void validarProfessor(Long professorId, Turma turma) {
        var professor = professorRepository.findById(professorId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Professor não encontrado"));
        if (!turma.temComoResponsavel(professor)) {
            throw new ProfessorNaoResponsavelPelaTurmaException();
        }
    }
}
