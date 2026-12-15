package br.edu.ufcg.psoftarena.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

import br.edu.ufcg.psoftarena.Model.Feedback;

@Repository
public interface FeedbackRepository extends JpaRepository<Feedback, Long> {
    
    @Query("""
        select f from Feedback f
        join fetch f.avaliacao a
        join fetch a.submissao s
        join fetch s.estudante
        join fetch s.atividade at
        where s.id = :submissaoId
          and s.estudante.id = :estudanteId
        order by f.dataHora desc, f.id desc
        """)
    List<Feedback> buscarDoEstudante(
            @Param("submissaoId") Long submissaoId,
            @Param("estudanteId") Long estudanteId);

    @Query("""
        select f from Feedback f
        join fetch f.avaliacao a
        join fetch a.submissao s
        join fetch s.estudante
        join fetch s.atividade at
        join fetch at.turma t
        where t.id = :turmaId
        order by f.dataHora desc, f.id desc
        """)
    List<Feedback> buscarDaTurma(@Param("turmaId") Long turmaId);
}
