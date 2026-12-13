package br.edu.ufcg.psoftarena.Repository;

import br.edu.ufcg.psoftarena.Model.ModeloLlm;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ModeloLlmRepository extends JpaRepository<ModeloLlm, Long> {
}
