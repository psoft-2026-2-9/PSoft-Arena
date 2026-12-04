package br.edu.ufcg.psoftarena.Model.State.Submissao;

import br.edu.ufcg.psoftarena.Model.FilaSubmissoes;
import br.edu.ufcg.psoftarena.Model.Submissao;

public class Falha implements EstadoSubmissao {

    @Override
    public String getCodigo() {
        return "FALHA";
    }

    @Override
    public boolean possuiResultadoAvaliacao() {
        return true;
    }

    @Override
    public boolean avaliacaoFalhou() {
        return true;
    }

    @Override
    public boolean enfileirar(Submissao submissao) {
        submissao.mudarEstado(new EmFila());
        return true;
    }
}
