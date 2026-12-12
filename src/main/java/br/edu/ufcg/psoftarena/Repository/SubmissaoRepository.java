package br.edu.ufcg.psoftarena.Repository;

import br.edu.ufcg.psoftarena.Model.State.Submissao.EstadoSubmissao;
import br.edu.ufcg.psoftarena.Model.Submissao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.EntityGraph;

import java.util.Optional;
import java.util.List;

@Repository
public interface SubmissaoRepository extends JpaRepository<Submissao, Long> {

    Optional<Submissao> findFirstByAtividadeIdAndEstudanteIdOrderByVersaoDesc(Long atividadeId, Long estudanteId);

    boolean existsByEstudanteId(Long estudanteId);

    List<Submissao> findByAtividadeIdAndEstudanteIdOrderByVersaoDesc(Long atividadeId, Long estudanteId);

    Optional<Submissao> findByIdAndAtividadeIdAndEstudanteId(Long id, Long atividadeId, Long estudanteId);

    Optional<Submissao> findByIdAndAtividadeId(Long id, Long atividadeId);

    List<Submissao> findAllByEstadoSubmissao(EstadoSubmissao estadoSubmissao);

    @EntityGraph(attributePaths = {"atividade", "atividade.turma"})
    List<Submissao> findByEstudanteIdOrderByDataHoraSubmissaoDescIdDesc(Long estudanteId);

    @EntityGraph(attributePaths = {"atividade", "atividade.turma"})
    Optional<Submissao> findByIdAndEstudanteId(Long id, Long estudanteId);

    @EntityGraph(attributePaths = {"atividade"})
    List<Submissao> findByEstudanteIdAndAtividadeTurmaIdOrderByAtividadeIdAscVersaoDesc(
            Long estudanteId, Long turmaId);

    @EntityGraph(attributePaths = {"estudante"})
    List<Submissao> findByAtividadeIdOrderByEstudanteNomeAscEstudanteIdAscVersaoDesc(Long atividadeId);

    @EntityGraph(attributePaths = {"estudante"})
    List<Submissao> findByAtividadeIdAndEstadoSubmissaoOrderByEstudanteNomeAscEstudanteIdAscVersaoDesc(
            Long atividadeId, EstadoSubmissao estadoSubmissao);

    @EntityGraph(attributePaths = {"estudante", "atividade"})
    List<Submissao> findByAtividadeTurmaId(Long turmaId);
}
