package br.edu.ufcg.psoftarena.Service.Ranking;

import br.edu.ufcg.psoftarena.Model.Atividade;
import br.edu.ufcg.psoftarena.Model.Submissao;
import br.edu.ufcg.psoftarena.Repository.SubmissaoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class RankingAtividade extends RankingTemplate<Atividade> {

    private final SubmissaoRepository submissaoRepository;

    @Override
    protected Dados buscarDados(Atividade atividade) {
        var submissoes = submissaoRepository
                .findByAtividadeIdOrderByEstudanteNomeAscEstudanteIdAscVersaoDesc(atividade.getId());
        var participantes = submissoes.stream().map(Submissao::getEstudante).distinct().toList();
        return new Dados(atividade.getTurma().getId(), atividade.getId(), participantes, submissoes);
    }

    @Override
    protected double calcularPontuacao(List<Double> notas) {
        return notas.get(0);
    }
}
