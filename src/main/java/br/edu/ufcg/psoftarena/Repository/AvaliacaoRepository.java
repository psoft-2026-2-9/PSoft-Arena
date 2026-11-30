package br.edu.ufcg.psoftarena.Repository;

import br.edu.ufcg.psoftarena.Model.Avaliacao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.Collection;
import java.util.List;

@Repository
public interface AvaliacaoRepository extends JpaRepository<Avaliacao, Long> {

    Optional<Avaliacao> findBySubmissaoId(Long submissaoId);

    List<Avaliacao> findBySubmissaoIdIn(Collection<Long> submissaoIds);
}
