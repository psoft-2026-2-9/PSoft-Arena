package br.edu.ufcg.psoftarena.Service.Avaliacao;

import br.edu.ufcg.psoftarena.ENUM.TipoEstrategia;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SeletorEstrategiaAvaliacaoTests {

    private final SeletorEstrategiaAvaliacao seletor = new SeletorEstrategiaAvaliacao(List.of(
            new EstrategiaCodeSmells(),
            new EstrategiaAcoplamentoCoesao(),
            new EstrategiaPadroesProjeto()));

    @Test
    void selecionaImplementacaoCorretaParaCadaTipo() {
        assertInstanceOf(EstrategiaCodeSmells.class,
                seletor.selecionar(TipoEstrategia.CODE_SMELLS));
        assertInstanceOf(EstrategiaAcoplamentoCoesao.class,
                seletor.selecionar(TipoEstrategia.BAIXO_ACOPLAMENTO_ALTA_COESAO_PRINCIPIOS));
        assertInstanceOf(EstrategiaPadroesProjeto.class,
                seletor.selecionar(TipoEstrategia.APLICACAO_PADROES_PROJETO));
    }

    @Test
    void falhaQuandoTipoNaoPossuiImplementacao() {
        SeletorEstrategiaAvaliacao seletorIncompleto =
                new SeletorEstrategiaAvaliacao(List.of(new EstrategiaCodeSmells()));

        assertThrows(IllegalStateException.class,
                () -> seletorIncompleto.selecionar(TipoEstrategia.APLICACAO_PADROES_PROJETO));
    }

    @Test
    void falhaQuandoHaImplementacoesDuplicadasParaOMesmoTipo() {
        assertThrows(IllegalStateException.class, () -> new SeletorEstrategiaAvaliacao(List.of(
                new EstrategiaCodeSmells(),
                new EstrategiaCodeSmells())));
    }
}
