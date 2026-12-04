package br.edu.ufcg.psoftarena.Service;

import br.edu.ufcg.psoftarena.DTO.ResultadoAvaliacaoResponseDto;
import br.edu.ufcg.psoftarena.Exception.RecursoNaoEncontradoException;
import br.edu.ufcg.psoftarena.Model.Avaliacao;
import br.edu.ufcg.psoftarena.Model.ResultadoModelo;
import br.edu.ufcg.psoftarena.Model.State.Submissao.EstadoSubmissao;
import br.edu.ufcg.psoftarena.Model.Submissao;
import br.edu.ufcg.psoftarena.Repository.AvaliacaoRepository;
import br.edu.ufcg.psoftarena.Repository.ResultadoModeloRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Component
public class MontadorResultadoAvaliacao {

    @Autowired
    AvaliacaoRepository avaliacaoRepository;

    @Autowired
    ResultadoModeloRepository resultadoModeloRepository;

    public Optional<ResultadoAvaliacaoResponseDto> montar(Submissao submissao) {
        EstadoSubmissao estado = submissao.getEstadoSubmissao();

        if (!estado.possuiResultadoAvaliacao()) {
            return Optional.empty();
        }

        return Optional.of(estado.avaliacaoFalhou()
                ? montarFalha(submissao)
                : montarConcluida(submissao));
    }

    private ResultadoAvaliacaoResponseDto montarFalha(Submissao submissao) {
        List<ResultadoModelo> resultados = resultadoModeloRepository
                .findBySubmissaoIdOrderByIdAsc(submissao.getId());

        return ResultadoAvaliacaoResponseDto.builder()
                .submissaoId(submissao.getId())
                .evidencias(new ArrayList<>())
                .situacao(submissao.getEstadoSubmissao().getCodigo())
                .dataHoraAvaliacao(resultados.stream()
                        .map(ResultadoModelo::getDataHora)
                        .filter(Objects::nonNull)
                        .max(LocalDateTime::compareTo)
                        .orElse(null))
                .erros(resultados.stream()
                        .map(ResultadoModelo::getErro)
                        .filter(Objects::nonNull)
                        .toList())
                .build();
    }

    private ResultadoAvaliacaoResponseDto montarConcluida(Submissao submissao) {
        Avaliacao avaliacao = avaliacaoRepository.findBySubmissaoId(submissao.getId())
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Resultado da avaliação não encontrado"));

        return ResultadoAvaliacaoResponseDto.builder()
                .submissaoId(submissao.getId())
                .nota(avaliacao.getNota())
                .justificativa(avaliacao.getJustificativa())
                .evidencias(new ArrayList<>(avaliacao.getEvidencias()))
                .situacao(submissao.getEstadoSubmissao().getCodigo())
                .dataHoraAvaliacao(avaliacao.getDataHora())
                .erros(new ArrayList<>())
                .build();
    }
}
