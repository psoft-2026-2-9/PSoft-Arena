package br.edu.ufcg.psoftarena.Service.Avaliacao;

import br.edu.ufcg.psoftarena.ENUM.TipoEstrategia;
import org.springframework.stereotype.Component;

@Component
public class EstrategiaCodeSmells extends EstrategiaAvaliacaoBase {

    @Override
    public TipoEstrategia getTipo() {
        return TipoEstrategia.CODE_SMELLS;
    }

    @Override
    protected String orientacaoEspecifica() {
        return "Concentre a análise na identificação de code smells, como duplicação de código, "
                + "métodos ou classes longas, nomes pouco expressivos, baixa coesão, acoplamento "
                + "excessivo e complexidade desnecessária. Relacione cada achado às evidências no código.";
    }
}
