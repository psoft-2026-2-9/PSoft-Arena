package br.edu.ufcg.psoftarena.Service;

import br.edu.ufcg.psoftarena.Exception.RecursoNaoEncontradoException;
import br.edu.ufcg.psoftarena.Model.Atividade;
import br.edu.ufcg.psoftarena.Model.Submissao;
import br.edu.ufcg.psoftarena.Repository.AtividadeRepository;
import br.edu.ufcg.psoftarena.Repository.SubmissaoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ExportacaoResultadosAtividadeService extends ExportacaoResultadosTemplate {

    @Autowired
    AtividadeRepository atividadeRepository;

    @Autowired
    SubmissaoRepository submissaoRepository;

    @Override
    protected DadosExportacao carregarDados(Long atividadeId) {
        Atividade atividade = atividadeRepository.findById(atividadeId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Atividade não encontrada"));

        List<Submissao> submissoes = submissaoRepository
                .findByAtividadeIdOrderByEstudanteNomeAscEstudanteIdAscVersaoDesc(atividadeId);

        return new DadosExportacao(
                atividade.getTurma(),
                List.of(atividade),
                submissoes);
    }
}
