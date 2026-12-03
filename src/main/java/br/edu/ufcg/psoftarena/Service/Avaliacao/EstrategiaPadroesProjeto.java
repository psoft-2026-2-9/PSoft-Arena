package br.edu.ufcg.psoftarena.Service.Avaliacao;

import br.edu.ufcg.psoftarena.ENUM.TipoEstrategia;
import org.springframework.stereotype.Component;

@Component
public class EstrategiaPadroesProjeto extends EstrategiaAvaliacaoBase {

    @Override
    public TipoEstrategia getTipo() {
        return TipoEstrategia.APLICACAO_PADROES_PROJETO;
    }

    @Override
    protected String orientacaoEspecifica() {
        return "Concentre a análise na aplicação de padrões de projeto, verificando se os padrões "
                + "usados são adequados, se seus participantes e colaborações estão corretos e se há "
                + "uso desnecessário ou incorreto de padrões. Relacione cada achado às evidências no código.";
    }
}
