package br.edu.ufcg.psoftarena.Service.Ranking;

import br.edu.ufcg.psoftarena.DTO.RankingResponseDto;
import br.edu.ufcg.psoftarena.DTO.RankingResponseDto.Participante;
import br.edu.ufcg.psoftarena.DTO.RankingResponseDto.Posicao;
import br.edu.ufcg.psoftarena.Model.Estudante;
import br.edu.ufcg.psoftarena.Model.State.Submissao.Concluida;
import br.edu.ufcg.psoftarena.Model.Submissao;
import br.edu.ufcg.psoftarena.Repository.AvaliacaoRepository;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.stream.Collectors;

public abstract class RankingTemplate<T> {

    @Autowired
    private AvaliacaoRepository avaliacaoRepository;

    protected record Dados(Long turmaId, Long atividadeId, Collection<Estudante> participantes,
                           List<Submissao> submissoes) {}

    private record Entrega(Long estudanteId, Long atividadeId) {}

    public final RankingResponseDto gerarRanking(T contexto) {
        Dados dados = buscarDados(contexto);
        Map<Long, List<Double>> notas = notasPorEstudante(dados.submissoes());
        Map<Long, Double> pontos = new HashMap<>();
        for (Estudante estudante : dados.participantes()) {
            List<Double> avaliadas = notas.getOrDefault(estudante.getId(), List.of());
            double valor = avaliadas.isEmpty() ? 0 : calcularPontuacao(avaliadas);
            pontos.put(estudante.getId(), Math.round(valor * 100) / 100.0);
        }

        List<Estudante> ordem = dados.participantes().stream()
                .sorted(Comparator.comparingDouble((Estudante e) -> pontos.get(e.getId())).reversed()
                        .thenComparing(Estudante::getNome)
                        .thenComparing(Estudante::getId))
                .toList();

        return new RankingResponseDto(dados.turmaId(), dados.atividadeId(), atribuirPosicoes(ordem, pontos));
    }

    protected abstract Dados buscarDados(T contexto);

    protected abstract double calcularPontuacao(List<Double> notas);

    private Map<Long, List<Double>> notasPorEstudante(List<Submissao> submissoes) {
        var ultimas = submissoes.stream()
                .filter(s -> s.getEstadoSubmissao() instanceof Concluida)
                .collect(Collectors.toMap(
                        s -> new Entrega(s.getEstudante().getId(), s.getAtividade().getId()),
                        s -> s,
                        java.util.function.BinaryOperator.maxBy(Comparator.comparingInt(Submissao::getVersao))));
        var notas = avaliacaoRepository.buscarNotas(List.copyOf(ultimas.values()));
        return ultimas.values().stream()
                .filter(s -> notas.containsKey(s.getId()))
                .collect(Collectors.groupingBy(s -> s.getEstudante().getId(),
                        Collectors.mapping(s -> notas.get(s.getId()), Collectors.toList())));
    }

    private List<Posicao> atribuirPosicoes(List<Estudante> ordem, Map<Long, Double> pontos) {
        List<Posicao> ranking = new ArrayList<>();
        int posicao = 0;
        for (Estudante estudante : ordem) {
            double nota = pontos.get(estudante.getId());
            if (ranking.isEmpty() || nota != ranking.get(ranking.size() - 1).pontuacao()) {
                posicao = ranking.size() + 1;
            }
            Participante participante = new Participante(estudante.getId(), estudante.getNome());
            ranking.add(new Posicao(posicao, participante, nota));
        }
        return ranking;
    }
}
