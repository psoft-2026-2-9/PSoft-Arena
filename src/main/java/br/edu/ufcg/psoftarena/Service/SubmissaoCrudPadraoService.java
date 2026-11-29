package br.edu.ufcg.psoftarena.Service;

import br.edu.ufcg.psoftarena.DTO.SubmissaoPostDto;
import br.edu.ufcg.psoftarena.DTO.SubmissaoResponseDto;
import br.edu.ufcg.psoftarena.Exception.ProfessorNaoResponsavelPelaTurmaException;
import br.edu.ufcg.psoftarena.Exception.RecursoNaoEncontradoException;
import br.edu.ufcg.psoftarena.Exception.RegraNegocioException;
import br.edu.ufcg.psoftarena.Model.Atividade;
import br.edu.ufcg.psoftarena.Model.Estudante;
import br.edu.ufcg.psoftarena.Model.Professor;
import br.edu.ufcg.psoftarena.Model.State.Submissao.Falha;
import br.edu.ufcg.psoftarena.Model.Submissao;
import br.edu.ufcg.psoftarena.Repository.AtividadeRepository;
import br.edu.ufcg.psoftarena.Repository.EstudanteRepository;
import br.edu.ufcg.psoftarena.Repository.ProfessorRepository;
import br.edu.ufcg.psoftarena.Repository.SubmissaoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import br.edu.ufcg.psoftarena.DTO.AtividadeResumoDto;
import br.edu.ufcg.psoftarena.DTO.HistoricoSubmissaoResponseDto;
import br.edu.ufcg.psoftarena.DTO.SubmissaoDetalheResponseDto;
import br.edu.ufcg.psoftarena.DTO.TurmaResumoDto;
import br.edu.ufcg.psoftarena.Model.Avaliacao;
import br.edu.ufcg.psoftarena.Repository.AvaliacaoRepository;
import org.modelmapper.ModelMapper;
import java.util.Map;
import java.util.stream.Collectors;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class SubmissaoCrudPadraoService implements SubmissaoCrudService {

    @Autowired
    SubmissaoRepository submissaoRepository;

    @Autowired
    EstadoSubmissaoService estadoSubmissaoService;

    @Autowired
    EnfileiradorSubmissoes enfileiradorSubmissoes;

    @Autowired
    AtividadeRepository atividadeRepository;

    @Autowired
    EstudanteRepository estudanteRepository;

    @Autowired
    ProfessorRepository professorRepository;

    @Autowired
    TurmaCrudService turmaCrudService;

    @Autowired
    AvaliacaoRepository avaliacaoRepository;

    @Autowired
    ModelMapper modelMapper;

    @Override
    @Transactional
    public SubmissaoResponseDto submeterSolucao(Long atividadeId, SubmissaoPostDto submissaoPostDto) {
        Atividade atividade = getExistingAtividade(atividadeId);

        verificaAtividadeConcluida(atividade);
        verificaPrazoAtividade(atividade);

        Estudante estudante = validarEstudanteDaAtividade(atividade, submissaoPostDto.getEstudanteId());

        int versao = submissaoRepository
                .findFirstByAtividadeIdAndEstudanteIdOrderByVersaoDesc(atividade.getId(), estudante.getId())
                .map(submissao -> submissao.getVersao() + 1)
                .orElse(1);

        Submissao submissao = Submissao.builder()
                .estudante(estudante)
                .atividade(atividade)
                .versao(versao)
                .dataHoraSubmissao(LocalDateTime.now())
                .codigoFonte(submissaoPostDto.getCodigoFonte())
                .build();

        submissao = salvarSubmissao(submissao);
        estadoSubmissaoService.registrarCriacao(submissao);
        encaminharParaFila(submissao);
        return toResponse(submissao);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SubmissaoResponseDto> listarSubmissoes(Long atividadeId, Long estudanteId) {
        Atividade atividade = getExistingAtividade(atividadeId);
        validarEstudanteDaAtividade(atividade, estudanteId);
        return submissaoRepository.findByAtividadeIdAndEstudanteIdOrderByVersaoDesc(atividadeId, estudanteId)
                .stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public SubmissaoResponseDto consultarSubmissao(Long atividadeId, Long submissaoId, Long estudanteId) {
        Atividade atividade = getExistingAtividade(atividadeId);
        validarEstudanteDaAtividade(atividade, estudanteId);
        Submissao submissao = submissaoRepository
                .findByIdAndAtividadeIdAndEstudanteId(submissaoId, atividadeId, estudanteId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Submissão não encontrada"));
        return toResponse(submissao);
    }

    @Override
    @Transactional(readOnly = true)
    public List<HistoricoSubmissaoResponseDto> listarHistoricoSubmissoes(Long estudanteId) {
        getExistingEstudante(estudanteId);

        List<Submissao> submissoes = submissaoRepository
                .findByEstudanteIdOrderByDataHoraSubmissaoDescIdDesc(estudanteId);

        if (submissoes.isEmpty()) {
            return List.of();
        }

        List<Long> submissaoIds = submissoes.stream()
                .map(Submissao::getId)
                .toList();

        Map<Long, Double> notasPorSubmissao = avaliacaoRepository.findBySubmissaoIdIn(submissaoIds)
                .stream()
                .collect(Collectors.toMap(
                        avaliacao -> avaliacao.getSubmissao().getId(),
                        Avaliacao::getNota));

        return submissoes.stream()
                .map(submissao -> toHistoricoResponse(
                        submissao, notasPorSubmissao.get(submissao.getId())))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public SubmissaoDetalheResponseDto consultarDetalheSubmissao(Long submissaoId, Long estudanteId) {
        getExistingEstudante(estudanteId);

        Submissao submissao = submissaoRepository.findByIdAndEstudanteId(submissaoId, estudanteId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Submissão não encontrada"));

        Double nota = avaliacaoRepository.findBySubmissaoId(submissaoId)
                .map(Avaliacao::getNota)
                .orElse(null);

        return toDetalheResponse(submissao, nota);
    }

    @Override
    @Transactional
    public SubmissaoResponseDto reprocessarSubmissao(Long atividadeId, Long submissaoId, Long professorId) {
        Professor professor = getExistingProfessor(professorId);
        Atividade atividade = getExistingAtividade(atividadeId);
        Professor professorResponsavel = atividade.getTurma().getProfessor();

        if (professorResponsavel == null || professorResponsavel.getId() != professor.getId()) {
            throw new ProfessorNaoResponsavelPelaTurmaException();
        }

        Submissao submissao = submissaoRepository.findByIdAndAtividadeId(submissaoId, atividadeId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Submissão não encontrada"));

        if (!(submissao.getEstadoSubmissao() instanceof Falha) || !estadoSubmissaoService.enfileirar(submissao)) {
            throw new RegraNegocioException("Somente submissões no estado Falha podem ser reprocessadas");
        }

        enfileiradorSubmissoes.enfileirarAposCommit(submissao.getId());
        return toResponse(submissao);
    }

    private void encaminharParaFila(Submissao submissao) {
        if (!estadoSubmissaoService.enfileirar(submissao)) {
            throw new RegraNegocioException(
                    "Somente submissões no estado Submetida podem ser encaminhadas para a fila");
        }
        enfileiradorSubmissoes.enfileirarAposCommit(submissao.getId());
    }

    private Submissao salvarSubmissao(Submissao submissao) {
        try {
            return submissaoRepository.saveAndFlush(submissao);
        } catch (DataIntegrityViolationException e) {
            throw new RegraNegocioException(
                    "Não foi possível salvar a submissão devido a uma restrição de integridade", e);
        }
    }

    private Atividade getExistingAtividade(Long id) {
        return atividadeRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Atividade não encontrada"));
    }

    private Estudante validarEstudanteDaAtividade(Atividade atividade, Long estudanteId) {
        Estudante estudante = getExistingEstudante(estudanteId);
        turmaCrudService.validarEstudantePertenceTurma(atividade.getTurma().getId(), estudante.getId());
        return estudante;
    }

    private void verificaAtividadeConcluida(Atividade atividade) {
        if (!atividade.aceitaSubmissao()) {
            throw new RegraNegocioException("Atividade concluída não aceita novas submissões");
        }
    }

    private void verificaPrazoAtividade(Atividade atividade) {
        if (atividade.prazoEncerrado(LocalDateTime.now())) {
            throw new RegraNegocioException("Prazo da atividade expirado");
        }
    }

    private Estudante getExistingEstudante(Long id) {
        return estudanteRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Estudante não encontrado"));
    }

    private Professor getExistingProfessor(Long id) {
        return professorRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Professor não encontrado"));
    }

    private SubmissaoResponseDto toResponse(Submissao submissao) {
        return SubmissaoResponseDto.builder()
                .id(submissao.getId())
                .estudanteId(submissao.getEstudante().getId())
                .atividadeId(submissao.getAtividade().getId())
                .versao(submissao.getVersao())
                .dataHoraSubmissao(submissao.getDataHoraSubmissao())
                .status(submissao.getEstadoSubmissao().getCodigo())
                .build();
    }

    private HistoricoSubmissaoResponseDto toHistoricoResponse(Submissao submissao, Double nota) {
        return HistoricoSubmissaoResponseDto.builder()
                .id(submissao.getId())
                .atividade(toAtividadeResumo(submissao.getAtividade()))
                .turma(modelMapper.map(submissao.getAtividade().getTurma(), TurmaResumoDto.class))
                .dataHoraSubmissao(submissao.getDataHoraSubmissao())
                .versao(submissao.getVersao())
                .status(submissao.getEstadoSubmissao().getCodigo())
                .nota(nota)
                .build();
    }

    private SubmissaoDetalheResponseDto toDetalheResponse(Submissao submissao, Double nota) {
        return SubmissaoDetalheResponseDto.builder()
                .id(submissao.getId())
                .atividade(toAtividadeResumo(submissao.getAtividade()))
                .turma(modelMapper.map(submissao.getAtividade().getTurma(), TurmaResumoDto.class))
                .dataHoraSubmissao(submissao.getDataHoraSubmissao())
                .versao(submissao.getVersao())
                .status(submissao.getEstadoSubmissao().getCodigo())
                .nota(nota)
                .codigoFonte(submissao.getCodigoFonte())
                .build();
    }

    private AtividadeResumoDto toAtividadeResumo(Atividade atividade) {
        return AtividadeResumoDto.builder()
                .id(atividade.getId())
                .titulo(atividade.getTitulo())
                .build();
    }
}
