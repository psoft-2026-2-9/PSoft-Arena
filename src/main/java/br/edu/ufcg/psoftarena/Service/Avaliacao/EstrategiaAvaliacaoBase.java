package br.edu.ufcg.psoftarena.Service.Avaliacao;

import br.edu.ufcg.psoftarena.Model.Atividade;
import br.edu.ufcg.psoftarena.Model.Estrategia;
import br.edu.ufcg.psoftarena.Model.Problema;
import br.edu.ufcg.psoftarena.Model.Submissao;

import java.util.List;
import java.util.stream.Collectors;

public abstract class EstrategiaAvaliacaoBase implements EstrategiaAvaliacao {

    private static final String MODELO_PROMPT = """
            Você é um avaliador de soluções de problemas de projeto de software orientado a objetos.
            Avalie a solução em Java abaixo apenas por análise estática do código-fonte, sem executá-la.

            Critérios da estratégia de avaliação "%s":
            %s

            Ênfase do tipo de estratégia %s:
            %s

            Problema: %s
            %s

            Requisitos funcionais:
            %s

            Requisitos de projeto:
            %s

            Código-fonte submetido:
            ```java
            %s
            ```

            Responda somente com um objeto JSON, sem texto adicional, no formato:
            {"nota": <número de 0 a 10>, "justificativa": "<justificativa da nota>", "evidencias": ["<trecho ou observação do código que sustenta a avaliação>"]}
            """;

    @Override
    public final String montarPrompt(Submissao submissao) {
        Atividade atividade = submissao.getAtividade();
        Problema problema = atividade.getProblema();
        Estrategia estrategia = atividade.getEstrategia();

        return MODELO_PROMPT.formatted(
                estrategia.getNome(),
                estrategia.getPrompt(),
                estrategia.getTipo(),
                orientacaoEspecifica(),
                problema.getTitulo(),
                problema.getDescricao(),
                listar(problema.getRequisitosFuncionais()),
                listar(problema.getRequisitosDeProjeto()),
                submissao.getCodigoFonte());
    }

    protected abstract String orientacaoEspecifica();

    private String listar(List<String> itens) {
        if (itens == null || itens.isEmpty()) {
            return "- Nenhum";
        }
        return itens.stream().map(item -> "- " + item).collect(Collectors.joining("\n"));
    }
}
