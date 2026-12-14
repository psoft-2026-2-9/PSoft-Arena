package br.edu.ufcg.psoftarena.Model;

import br.edu.ufcg.psoftarena.Model.State.Atividade.AtividadeAberta;
import br.edu.ufcg.psoftarena.Model.State.Atividade.EstadoAtividade;
import br.edu.ufcg.psoftarena.Model.State.Atividade.EstadoAtividadeConverter;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.NonNull;
import lombok.Setter;
import lombok.AccessLevel;

import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

@Entity
@Builder
@Data
@Table(name = "tb_atividades")
@AllArgsConstructor
@NoArgsConstructor
public class Atividade {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String titulo;

    @Column(nullable = false)
    private String descricao;

    @Column(nullable = false)
    private LocalDateTime prazo;

    @Convert(converter = EstadoAtividadeConverter.class)
    @Column(nullable = false)
    @Builder.Default
    @JsonIgnore
    @EqualsAndHashCode.Exclude
    @ToString.Exclude
    @NonNull
    @Setter(AccessLevel.NONE)
    private EstadoAtividade status = new AtividadeAberta();

    @ManyToOne
    @JoinColumn(name = "turma_id", nullable = false)
    @EqualsAndHashCode.Exclude
    @ToString.Exclude
    private Turma turma;

    @ManyToOne
    @JoinColumn(name = "problema_id", nullable = false)
    @EqualsAndHashCode.Exclude
    @ToString.Exclude
    private Problema problema;

    @ManyToOne
    @JoinColumn(name = "estrategia_id", nullable = false)
    @EqualsAndHashCode.Exclude
    @ToString.Exclude
    private Estrategia estrategia;

    @Column(nullable = false)
    private String llmModelo;

    @Column(nullable = false)
    private String llmUrlApi;

    @JsonIgnore
    @Column(nullable = false)
    @ToString.Exclude
    private String llmChaveApiCriptografada;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "tb_atividade_modelos_llm",
            joinColumns = @JoinColumn(name = "atividade_id"),
            inverseJoinColumns = @JoinColumn(name = "modelo_llm_id"),
            uniqueConstraints = @UniqueConstraint(columnNames = {"atividade_id", "modelo_llm_id"})
    )
    @Builder.Default
    @JsonIgnore
    @EqualsAndHashCode.Exclude
    @ToString.Exclude
    private Set<ModeloLlm> modelosAdicionais = new LinkedHashSet<>();

    public boolean aceitaSubmissao() {
        return status.aceitaSubmissao();
    }

    public boolean estaConcluida() {
        return !status.aceitaSubmissao();
    }

    public boolean prazoEncerrado(LocalDateTime momento) {
        return momento.isAfter(prazo);
    }

    public boolean concluir() {
        return status.concluir(this);
    }

    public void mudarEstado(EstadoAtividade novoEstado) {
        this.status = Objects.requireNonNull(novoEstado, "Estado da atividade não pode ser nulo");
    }

    public boolean adicionarModeloLlm(ModeloLlm modelo) {
        return modelosAdicionais.add(Objects.requireNonNull(modelo, "Modelo de LLM não pode ser nulo"));
    }

    public boolean removerModeloLlm(ModeloLlm modelo) {
        return modelosAdicionais.remove(modelo);
    }
}
