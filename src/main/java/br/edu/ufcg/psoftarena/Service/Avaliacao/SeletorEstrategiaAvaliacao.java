package br.edu.ufcg.psoftarena.Service.Avaliacao;

import br.edu.ufcg.psoftarena.ENUM.TipoEstrategia;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Component
public class SeletorEstrategiaAvaliacao {

    private final Map<TipoEstrategia, EstrategiaAvaliacao> estrategiasPorTipo;

    public SeletorEstrategiaAvaliacao(List<EstrategiaAvaliacao> estrategias) {
        EnumMap<TipoEstrategia, EstrategiaAvaliacao> mapa = new EnumMap<>(TipoEstrategia.class);
        for (EstrategiaAvaliacao estrategia : estrategias) {
            if (mapa.putIfAbsent(estrategia.getTipo(), estrategia) != null) {
                throw new IllegalStateException(
                        "Mais de uma estratégia de avaliação implementada para o tipo " + estrategia.getTipo());
            }
        }
        this.estrategiasPorTipo = Map.copyOf(mapa);
    }

    public EstrategiaAvaliacao selecionar(TipoEstrategia tipo) {
        EstrategiaAvaliacao estrategia = estrategiasPorTipo.get(tipo);
        if (estrategia == null) {
            throw new IllegalStateException(
                    "Nenhuma estratégia de avaliação implementada para o tipo " + tipo);
        }
        return estrategia;
    }
}
