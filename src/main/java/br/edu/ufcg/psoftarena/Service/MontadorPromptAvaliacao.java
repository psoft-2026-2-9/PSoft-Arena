package br.edu.ufcg.psoftarena.Service;

import br.edu.ufcg.psoftarena.ENUM.TipoEstrategia;
import br.edu.ufcg.psoftarena.Model.Submissao;
import br.edu.ufcg.psoftarena.Service.Avaliacao.SeletorEstrategiaAvaliacao;
import org.springframework.stereotype.Component;

@Component
public class MontadorPromptAvaliacao {

    private final SeletorEstrategiaAvaliacao seletorEstrategiaAvaliacao;

    public MontadorPromptAvaliacao(SeletorEstrategiaAvaliacao seletorEstrategiaAvaliacao) {
        this.seletorEstrategiaAvaliacao = seletorEstrategiaAvaliacao;
    }

    public String montar(Submissao submissao) {
        TipoEstrategia tipo = submissao.getAtividade().getEstrategia().getTipo();
        return seletorEstrategiaAvaliacao.selecionar(tipo).montarPrompt(submissao);
    }
}
