package br.edu.ufcg.psoftarena.Service;

import br.edu.ufcg.psoftarena.Client.ClienteLlm;
import br.edu.ufcg.psoftarena.Client.ConfiguracaoLlm;
import br.edu.ufcg.psoftarena.DTO.ResultadoAvaliacaoResponseDto;
import br.edu.ufcg.psoftarena.DTO.RespostaLlmDto;
import br.edu.ufcg.psoftarena.Exception.FalhaAvaliacaoException;
import br.edu.ufcg.psoftarena.Exception.RecursoNaoEncontradoException;
import br.edu.ufcg.psoftarena.Exception.RegraNegocioException;
import br.edu.ufcg.psoftarena.Model.Atividade;
import br.edu.ufcg.psoftarena.Model.Avaliacao;
import br.edu.ufcg.psoftarena.Model.ModeloLlm;
import br.edu.ufcg.psoftarena.Model.ResultadoModelo;
import br.edu.ufcg.psoftarena.Model.Submissao;
import br.edu.ufcg.psoftarena.Repository.AvaliacaoRepository;
import br.edu.ufcg.psoftarena.Repository.ResultadoModeloRepository;
import br.edu.ufcg.psoftarena.Repository.SubmissaoRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.crypto.encrypt.TextEncryptor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
public class AvaliacaoPadraoService implements AvaliacaoService {

    @Autowired
    SubmissaoRepository submissaoRepository;

    @Autowired
    AvaliacaoRepository avaliacaoRepository;

    @Autowired
    ResultadoModeloRepository resultadoModeloRepository;

    @Autowired
    EstadoSubmissaoService estadoSubmissaoService;

    @Autowired
    ClienteLlm clienteLlm;

    @Autowired
    MontadorPromptAvaliacao montadorPromptAvaliacao;

    @Autowired
    InterpretadorRespostaLlm interpretadorRespostaLlm;

    @Autowired
    TextEncryptor textEncryptor;

    @Autowired
    TransactionTemplate transactionTemplate;

    @Autowired
    SubmissaoCrudService submissaoCrudService;

    @Autowired
    ApplicationEventPublisher eventPublisher;

    @Autowired
    MontadorResultadoAvaliacao montadorResultadoAvaliacao;

    @Override
    public void avaliarSubmissao(Long submissaoId) {
        Submissao submissao = getExistingSubmissao(submissaoId);
        if (!estadoSubmissaoService.iniciarProcessamento(submissao)) {
            throw new RegraNegocioException("Somente submissões no estado Em fila podem ser avaliadas");
        }

        try {
            ContextoAvaliacao contexto = transactionTemplate.execute(status -> prepararContexto(submissaoId));
            List<ResultadoModelo> resultados = avaliarComModelos(contexto);
            transactionTemplate.executeWithoutResult(status -> registrarResultado(contexto.submissao(), resultados));
        } catch (RuntimeException e) {
            log.error("Falha inesperada ao avaliar a submissão {}", submissaoId, e);
            registrarFalhaInesperada(submissaoId, e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public ResultadoAvaliacaoResponseDto consultarResultado(
            Long atividadeId, Long submissaoId, Long estudanteId) {
        submissaoCrudService.consultarSubmissao(atividadeId, submissaoId, estudanteId);

        return montadorResultadoAvaliacao.montar(getExistingSubmissao(submissaoId))
                .orElseThrow(() -> new RegraNegocioException("Avaliação ainda não concluída"));
    }

    private record ContextoAvaliacao(Submissao submissao, String prompt, List<ConfiguracaoLlm> modelos) {
    }

    private ContextoAvaliacao prepararContexto(Long submissaoId) {
        Submissao submissao = getExistingSubmissao(submissaoId);
        String prompt = montadorPromptAvaliacao.montar(submissao);
        List<ConfiguracaoLlm> modelos = modelosDaAtividade(submissao.getAtividade());
        return new ContextoAvaliacao(submissao, prompt, modelos);
    }

    private List<ResultadoModelo> avaliarComModelos(ContextoAvaliacao contexto) {
        return contexto.modelos().stream()
                .map(modelo -> avaliarComModelo(contexto.submissao(), modelo, contexto.prompt()))
                .toList();
    }

    private List<ConfiguracaoLlm> modelosDaAtividade(Atividade atividade) {
        List<ConfiguracaoLlm> modelos = new ArrayList<>();
        modelos.add(ConfiguracaoLlm.builder()
                .modelo(atividade.getLlmModelo())
                .urlApi(atividade.getLlmUrlApi())
                .chaveApi(textEncryptor.decrypt(atividade.getLlmChaveApiCriptografada()))
                .build());

        for (ModeloLlm modeloAdicional : atividade.getModelosAdicionais()) {
            modelos.add(ConfiguracaoLlm.builder()
                    .modelo(modeloAdicional.getNome())
                    .urlApi(modeloAdicional.getUrlApi())
                    .chaveApi(textEncryptor.decrypt(modeloAdicional.getChaveApiCriptografada()))
                    .build());
        }
        return modelos;
    }

    private ResultadoModelo avaliarComModelo(Submissao submissao, ConfiguracaoLlm modelo, String prompt) {
        LocalDateTime agora = LocalDateTime.now();
        try {
            RespostaLlmDto resposta = interpretadorRespostaLlm.interpretar(clienteLlm.enviarPrompt(modelo, prompt));
            return ResultadoModelo.builder()
                    .submissao(submissao)
                    .modelo(modelo.getModelo())
                    .dataHora(agora)
                    .sucesso(true)
                    .nota(resposta.getNota())
                    .justificativa(resposta.getJustificativa())
                    .evidencias(resposta.getEvidencias())
                    .build();
        } catch (FalhaAvaliacaoException e) {
            return criarResultadoFalha(submissao, modelo.getModelo(), e.getMessage(), agora);
        } catch (RuntimeException e) {
            log.error("Falha inesperada ao avaliar a submissão {} com o modelo {}",
                    submissao.getId(), modelo.getModelo(), e);
            return criarResultadoFalha(submissao, modelo.getModelo(), "Falha inesperada: " + e, agora);
        }
    }

    private void registrarResultado(Submissao submissao, List<ResultadoModelo> resultados) {
        resultadoModeloRepository.saveAll(resultados);

        if (resultados.stream().allMatch(ResultadoModelo::isSucesso)) {
            avaliacaoRepository.save(Avaliacao.compor(submissao, resultados));
            if (estadoSubmissaoService.concluir(submissao)) {
                publicarResultadoDisponivel(submissao, false);
            }
        } else if (estadoSubmissaoService.falhar(submissao)) {
            publicarResultadoDisponivel(submissao, true);
        }
    }

    private void registrarFalhaInesperada(Long submissaoId, RuntimeException e) {
        transactionTemplate.executeWithoutResult(status -> {
            Submissao submissao = getExistingSubmissao(submissaoId);

            if (!estadoSubmissaoService.falhar(submissao)) {
                log.warn("Submissão {} não estava em processamento ao registrar a falha inesperada",
                        submissaoId);
                return;
            }

            LocalDateTime agora = LocalDateTime.now();
            String erro = "Falha inesperada: " + e;
            List<ResultadoModelo> falhas = new ArrayList<>();
            falhas.add(criarResultadoFalha(submissao, submissao.getAtividade().getLlmModelo(), erro, agora));
            for (ModeloLlm modeloAdicional : submissao.getAtividade().getModelosAdicionais()) {
                falhas.add(criarResultadoFalha(submissao, modeloAdicional.getNome(), erro, agora));
            }
            resultadoModeloRepository.saveAll(falhas);

            publicarResultadoDisponivel(submissao, true);
        });
    }

    private ResultadoModelo criarResultadoFalha(
            Submissao submissao, String modelo, String erro, LocalDateTime dataHora) {
        return ResultadoModelo.builder()
                .submissao(submissao)
                .modelo(modelo)
                .sucesso(false)
                .erro(erro)
                .dataHora(dataHora)
                .build();
    }

    private void publicarResultadoDisponivel(Submissao submissao, boolean falha) {
        eventPublisher.publishEvent(
                new ResultadoDisponivelEvent(submissao.getId(), submissao.getEstudante(), falha));
    }

    private Submissao getExistingSubmissao(Long id) {
        return submissaoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Submissão não encontrada"));
    }
}
