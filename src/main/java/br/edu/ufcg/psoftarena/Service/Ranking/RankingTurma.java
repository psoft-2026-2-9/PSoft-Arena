package br.edu.ufcg.psoftarena.Service.Ranking;

import br.edu.ufcg.psoftarena.Model.Turma;
import br.edu.ufcg.psoftarena.Repository.SubmissaoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class RankingTurma extends RankingTemplate<Turma> {

    private final SubmissaoRepository submissaoRepository;

    @Override
    protected Dados buscarDados(Turma turma) {
        var submissoes = submissaoRepository.findByAtividadeTurmaId(turma.getId());
        return new Dados(turma.getId(), null, turma.getEstudantes(), submissoes);
    }

    @Override
    protected double calcularPontuacao(List<Double> notas) {
        return notas.stream().mapToDouble(Double::doubleValue).average().orElseThrow();
    }
}
