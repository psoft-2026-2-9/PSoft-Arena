package br.edu.ufcg.psoftarena.Model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Entity
@Builder
@Data
@Table(name = "tb_modelos_llm")
@AllArgsConstructor
@NoArgsConstructor
public class ModeloLlm {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nome;

    @Column(name = "url_api", nullable = false)
    private String urlApi;

    @JsonIgnore
    @ToString.Exclude
    @Column(name = "chave_api_criptografada", nullable = false)
    private String chaveApiCriptografada;

    @Override
    public final boolean equals(Object outro) {
        if (this == outro) {
            return true;
        }
        if (!(outro instanceof ModeloLlm modelo)) {
            return false;
        }
        return getId() != null && getId().equals(modelo.getId());
    }

    @Override
    public final int hashCode() {
        return ModeloLlm.class.hashCode();
    }
}
