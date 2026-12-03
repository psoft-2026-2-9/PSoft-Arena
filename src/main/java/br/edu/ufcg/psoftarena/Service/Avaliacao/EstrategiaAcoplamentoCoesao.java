package br.edu.ufcg.psoftarena.Service.Avaliacao;

import br.edu.ufcg.psoftarena.ENUM.TipoEstrategia;
import org.springframework.stereotype.Component;

@Component
public class EstrategiaAcoplamentoCoesao extends EstrategiaAvaliacaoBase {

    @Override
    public TipoEstrategia getTipo() {
        return TipoEstrategia.BAIXO_ACOPLAMENTO_ALTA_COESAO_PRINCIPIOS;
    }

    @Override
    protected String orientacaoEspecifica() {
        return "Concentre a análise em baixo acoplamento, alta coesão e princípios de projeto, "
                + "incluindo programação para interface, uso moderado de herança e princípios SOLID. "
                + "Relacione cada achado às evidências no código.";
    }
}
