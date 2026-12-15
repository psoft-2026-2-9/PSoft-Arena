package br.edu.ufcg.psoftarena.Model.State.Submissao;

public class Concluida implements EstadoSubmissao {

    @Override
    public String getCodigo() {
        return "CONCLUIDA";
    }

    @Override
    public boolean possuiResultadoAvaliacao() {
        return true;
    }

    @Override
    public boolean permiteFeedback() {
        return true;
    }
}
