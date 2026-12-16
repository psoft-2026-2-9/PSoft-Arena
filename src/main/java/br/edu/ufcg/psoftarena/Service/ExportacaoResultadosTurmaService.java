package br.edu.ufcg.psoftarena.Service;

import br.edu.ufcg.psoftarena.Exception.RecursoNaoEncontradoException;
import br.edu.ufcg.psoftarena.Model.Atividade;
import br.edu.ufcg.psoftarena.Model.Submissao;
import br.edu.ufcg.psoftarena.Model.Turma;
import br.edu.ufcg.psoftarena.Repository.AtividadeRepository;
import br.edu.ufcg.psoftarena.Repository.SubmissaoRepository;
import br.edu.ufcg.psoftarena.Repository.TurmaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ExportacaoResultadosTurmaService extends ExportacaoResultadosTemplate {

    @Autowired
    TurmaRepository turmaRepository;

    @Autowired
    AtividadeRepository atividadeRepository;

    @Autowired
    SubmissaoRepository submissaoRepository;

    @Override
    protected DadosExportacao carregarDados(Long turmaId) {
        Turma turma = turmaRepository.findById(turmaId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Turma não encontrada"));

        List<Atividade> atividades = atividadeRepository
                .findByTurmaIdOrderByPrazoAscIdAsc(turmaId);

        List<Submissao> submissoes = submissaoRepository.findByAtividadeTurmaId(turmaId);

        return new DadosExportacao(turma, atividades, submissoes);
    }
}
