package br.edu.ufcg.psoftarena.Service;

import br.edu.ufcg.psoftarena.DTO.ModeloLlmPostPutDto;
import br.edu.ufcg.psoftarena.DTO.ModeloLlmResponseDto;

import java.util.List;

public interface ModeloLlmService {

    ModeloLlmResponseDto criarModelo(ModeloLlmPostPutDto dto);

    List<ModeloLlmResponseDto> listarModelos();

    ModeloLlmResponseDto consultarModelo(Long id);

    ModeloLlmResponseDto editarModelo(Long id, ModeloLlmPostPutDto dto);

    void removerModelo(Long id);
}
