package br.edu.ufcg.psoftarena.Repository;

import br.edu.ufcg.psoftarena.Model.Avaliacao;
import br.edu.ufcg.psoftarena.Model.Submissao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
public interface AvaliacaoRepository extends JpaRepository<Avaliacao, Long> {

    Optional<Avaliacao> findBySubmissaoId(Long submissaoId);

    List<Avaliacao> findBySubmissaoIdIn(Collection<Long> submissaoIds);

    default Map<Long, Double> buscarNotas(List<Submissao> submissoes) {
        if (submissoes.isEmpty()) {
            return Map.of();
        }

        List<Long> submissaoIds = submissoes.stream().map(Submissao::getId).toList();
        return findBySubmissaoIdIn(submissaoIds).stream()
                .collect(Collectors.toMap(avaliacao -> avaliacao.getSubmissao().getId(), Avaliacao::getNota));
    }
}
