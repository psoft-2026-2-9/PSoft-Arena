package br.edu.ufcg.psoftarena.Service;

import br.edu.ufcg.psoftarena.Exception.RecursoNaoEncontradoException;
import br.edu.ufcg.psoftarena.Exception.RegraNegocioException;

import br.edu.ufcg.psoftarena.DTO.AtividadeModelosLlmResponseDto;
import br.edu.ufcg.psoftarena.DTO.AtividadePostDto;
import br.edu.ufcg.psoftarena.DTO.AtividadeResponseDto;
import br.edu.ufcg.psoftarena.DTO.ModeloLlmResponseDto;
import br.edu.ufcg.psoftarena.Model.Atividade;
import br.edu.ufcg.psoftarena.Model.Estrategia;
import br.edu.ufcg.psoftarena.Model.ModeloLlm;
import br.edu.ufcg.psoftarena.Model.Problema;
import br.edu.ufcg.psoftarena.Model.State.Atividade.AtividadeAberta;
import br.edu.ufcg.psoftarena.Model.Turma;
import br.edu.ufcg.psoftarena.Repository.AtividadeRepository;
import br.edu.ufcg.psoftarena.Repository.EstrategiaRepository;
import br.edu.ufcg.psoftarena.Repository.ModeloLlmRepository;
import br.edu.ufcg.psoftarena.Repository.ProblemaRepository;
import br.edu.ufcg.psoftarena.Repository.TurmaRepository;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.encrypt.TextEncryptor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import br.edu.ufcg.psoftarena.DTO.AtividadeConsultaResponseDto;
import br.edu.ufcg.psoftarena.DTO.EstrategiaResumoDto;
import br.edu.ufcg.psoftarena.DTO.ProblemaResponseDto;
import br.edu.ufcg.psoftarena.DTO.TurmaResumoDto;
import br.edu.ufcg.psoftarena.Repository.EstudanteRepository;
import java.util.List;


@Service
public class AtividadeCrudPadraoService implements AtividadeCrudService {

    @Autowired
    AtividadeRepository atividadeRepository;

    @Autowired
    TurmaRepository turmaRepository;

    @Autowired
    TurmaCrudService turmaCrudService;

    @Autowired
    ProblemaRepository problemaRepository;

    @Autowired
    EstrategiaRepository estrategiaRepository;

    @Autowired
    TextEncryptor textEncryptor;

    @Autowired
    EstudanteRepository estudanteRepository;

    @Autowired
    ModeloLlmRepository modeloLlmRepository;

    @Autowired
    ModelMapper modelMapper;

    @Override
    @Transactional
    public AtividadeResponseDto criarAtividade(AtividadePostDto atividadePostDto) {
        Turma turma = getExistingTurma(atividadePostDto.getTurmaId());
        if (!turma.estaAtiva()) {
            throw new RegraNegocioException("Turma encerrada não pode receber novas atividades");
        }

        Problema problema = getExistingProblema(atividadePostDto.getProblemaId());
        if (!problema.estaAtivo()) {
            throw new RegraNegocioException("Problema inativo não pode ser usado em atividades");
        }

        Estrategia estrategia = getExistingEstrategia(atividadePostDto.getEstrategiaId());

        Atividade atividade = Atividade.builder()
                .titulo(atividadePostDto.getTitulo())
                .descricao(atividadePostDto.getDescricao())
                .prazo(atividadePostDto.getPrazo())
                .status(new AtividadeAberta())
                .turma(turma)
                .problema(problema)
                .estrategia(estrategia)
                .llmModelo(atividadePostDto.getLlmModelo())
                .llmUrlApi(atividadePostDto.getLlmUrlApi())
                .llmChaveApiCriptografada(textEncryptor.encrypt(atividadePostDto.getLlmChaveApi()))
                .build();

        return toResponse(atividadeRepository.save(atividade));
    }

    @Override
    @Transactional
    public AtividadeResponseDto concluirAtividade(Long id) {
        Atividade atividade = getExistingAtividade(id);
        if (!atividade.concluir()) {
            throw new RegraNegocioException("Atividade já está concluída");
        }

        return toResponse(atividadeRepository.save(atividade));
    }

    @Override
    @Transactional(readOnly = true)
    public List<AtividadeConsultaResponseDto> listarAtividadesDoEstudante(Long estudanteId) {
        validarEstudanteExiste(estudanteId);

        return atividadeRepository.findAllByEstudanteId(estudanteId)
                .stream()
                .map(this::toConsultaResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public AtividadeConsultaResponseDto consultarAtividadeDoEstudante(Long atividadeId, Long estudanteId) {
        validarEstudanteExiste(estudanteId);

        Atividade atividade = atividadeRepository.findByIdWithDetails(atividadeId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Atividade não encontrada"));

        turmaCrudService.validarEstudantePertenceTurma(atividade.getTurma().getId(), estudanteId);

        return toConsultaResponse(atividade);
    }

    @Override
    @Transactional
    public AtividadeModelosLlmResponseDto adicionarModeloLlm(Long atividadeId, Long modeloLlmId) {
        Atividade atividade = getExistingAtividade(atividadeId);
        ModeloLlm modelo = getExistingModeloLlm(modeloLlmId);

        if (!atividade.adicionarModeloLlm(modelo)) {
            throw new RegraNegocioException("Modelo de LLM já está associado à atividade");
        }

        return toModelosLlmResponse(atividadeRepository.save(atividade));
    }

    @Override
    @Transactional
    public void removerModeloLlm(Long atividadeId, Long modeloLlmId) {
        Atividade atividade = getExistingAtividade(atividadeId);
        ModeloLlm modelo = getExistingModeloLlm(modeloLlmId);

        if (!atividade.removerModeloLlm(modelo)) {
            throw new RegraNegocioException("Modelo de LLM não está associado como modelo adicional da atividade");
        }

        atividadeRepository.save(atividade);
    }

    @Override
    @Transactional(readOnly = true)
    public AtividadeModelosLlmResponseDto consultarModelosLlm(Long atividadeId) {
        return toModelosLlmResponse(getExistingAtividade(atividadeId));
    }

    private Turma getExistingTurma(Long id) {
        return turmaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Turma não encontrada"));
    }

    private Problema getExistingProblema(Long id) {
        return problemaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Problema não encontrado"));
    }

    private Estrategia getExistingEstrategia(Long id) {
        return estrategiaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Estratégia não encontrada"));
    }

    private Atividade getExistingAtividade(Long id) {
        return atividadeRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Atividade não encontrada"));
    }

    private ModeloLlm getExistingModeloLlm(Long id) {
        return modeloLlmRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Modelo de LLM não encontrado"));
    }

    private void validarEstudanteExiste(Long estudanteId) {
        if (!estudanteRepository.existsById(estudanteId)) {
            throw new RecursoNaoEncontradoException("Estudante não encontrado");
        }
    }

    private AtividadeResponseDto toResponse(Atividade atividade) {
        return AtividadeResponseDto.builder()
                .id(atividade.getId())
                .titulo(atividade.getTitulo())
                .descricao(atividade.getDescricao())
                .prazo(atividade.getPrazo())
                .status(atividade.getStatus().getCodigo())
                .turmaId(atividade.getTurma().getId())
                .problemaId(atividade.getProblema().getId())
                .estrategiaId(atividade.getEstrategia().getId())
                .llmModelo(atividade.getLlmModelo())
                .llmUrlApi(atividade.getLlmUrlApi())
                .modelosAdicionais(toModelosAdicionaisDto(atividade))
                .build();
    }

    private AtividadeModelosLlmResponseDto toModelosLlmResponse(Atividade atividade) {
        return AtividadeModelosLlmResponseDto.builder()
                .atividadeId(atividade.getId())
                .llmPadrao(AtividadeModelosLlmResponseDto.LlmPadraoDto.builder()
                        .modelo(atividade.getLlmModelo())
                        .urlApi(atividade.getLlmUrlApi())
                        .build())
                .modelosAdicionais(toModelosAdicionaisDto(atividade))
                .build();
    }

    private List<ModeloLlmResponseDto> toModelosAdicionaisDto(Atividade atividade) {
        return atividade.getModelosAdicionais().stream()
                .map(modelo -> ModeloLlmResponseDto.builder()
                        .id(modelo.getId())
                        .nome(modelo.getNome())
                        .urlApi(modelo.getUrlApi())
                        .build())
                .toList();
    }

    private AtividadeConsultaResponseDto toConsultaResponse(Atividade atividade) {
        return AtividadeConsultaResponseDto.builder()
                .id(atividade.getId())
                .titulo(atividade.getTitulo())
                .turma(modelMapper.map(atividade.getTurma(), TurmaResumoDto.class))
                .problema(modelMapper.map(atividade.getProblema(), ProblemaResponseDto.class))
                .descricao(atividade.getDescricao())
                .estrategiaAvaliacao(modelMapper.map(atividade.getEstrategia(), EstrategiaResumoDto.class))
                .prazo(atividade.getPrazo())
                .status(atividade.getStatus().getCodigo())
                .build();
    }
}
