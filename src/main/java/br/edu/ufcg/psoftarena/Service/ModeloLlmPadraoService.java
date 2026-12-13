package br.edu.ufcg.psoftarena.Service;

import br.edu.ufcg.psoftarena.DTO.ModeloLlmPostPutDto;
import br.edu.ufcg.psoftarena.DTO.ModeloLlmResponseDto;
import br.edu.ufcg.psoftarena.Exception.RecursoNaoEncontradoException;
import br.edu.ufcg.psoftarena.Exception.RegraNegocioException;
import br.edu.ufcg.psoftarena.Model.ModeloLlm;
import br.edu.ufcg.psoftarena.Repository.AtividadeRepository;
import br.edu.ufcg.psoftarena.Repository.ModeloLlmRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.encrypt.TextEncryptor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ModeloLlmPadraoService implements ModeloLlmService {

    private final ModeloLlmRepository modeloLlmRepository;
    private final AtividadeRepository atividadeRepository;
    private final TextEncryptor textEncryptor;

    @Override
    @Transactional
    public ModeloLlmResponseDto criarModelo(ModeloLlmPostPutDto dto) {
        ModeloLlm modelo = ModeloLlm.builder()
                .nome(dto.getNome())
                .urlApi(dto.getUrlApi())
                .chaveApiCriptografada(textEncryptor.encrypt(dto.getChaveApi()))
                .build();

        return toResponse(modeloLlmRepository.save(modelo));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ModeloLlmResponseDto> listarModelos() {
        return modeloLlmRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ModeloLlmResponseDto consultarModelo(Long id) {
        return toResponse(buscarModelo(id));
    }

    @Override
    @Transactional
    public ModeloLlmResponseDto editarModelo(Long id, ModeloLlmPostPutDto dto) {
        ModeloLlm modelo = buscarModelo(id);
        modelo.setNome(dto.getNome());
        modelo.setUrlApi(dto.getUrlApi());
        modelo.setChaveApiCriptografada(textEncryptor.encrypt(dto.getChaveApi()));

        return toResponse(modeloLlmRepository.save(modelo));
    }

    @Override
    @Transactional
    public void removerModelo(Long id) {
        ModeloLlm modelo = buscarModelo(id);
        if (atividadeRepository.existsByModelosAdicionaisId(id)) {
            throw new RegraNegocioException("Modelo de LLM associado a uma atividade não pode ser removido");
        }
        modeloLlmRepository.delete(modelo);
    }

    private ModeloLlm buscarModelo(Long id) {
        return modeloLlmRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Modelo de LLM não encontrado"));
    }

    private ModeloLlmResponseDto toResponse(ModeloLlm modelo) {
        return ModeloLlmResponseDto.builder()
                .id(modelo.getId())
                .nome(modelo.getNome())
                .urlApi(modelo.getUrlApi())
                .build();
    }
}
