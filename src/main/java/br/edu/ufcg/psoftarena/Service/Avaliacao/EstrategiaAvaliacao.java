package br.edu.ufcg.psoftarena.Service.Avaliacao;

import br.edu.ufcg.psoftarena.ENUM.TipoEstrategia;
import br.edu.ufcg.psoftarena.Model.Submissao;

public interface EstrategiaAvaliacao {

    TipoEstrategia getTipo();

    String montarPrompt(Submissao submissao);
}
