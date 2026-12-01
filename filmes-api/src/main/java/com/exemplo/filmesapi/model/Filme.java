package com.exemplo.filmesapi.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "filme")
@Schema(description = "Entidade que representa um filme cadastrado no acervo")
public class Filme {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "Código identificador único gerado pelo banco", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @NotBlank(message = "O nome do filme é obrigatório.")
    @Size(max = 150, message = "O nome do filme deve ter no máximo 150 caracteres.")
    @Column(nullable = false, length = 150)
    @Schema(description = "Título completo do filme", example = "De Volta para o Futuro")
    private String nome;

    @NotBlank(message = "O produtor é obrigatório.")
    @Size(max = 150, message = "O produtor deve ter no máximo 150 caracteres.")
    @Column(nullable = false, length = 150)
    @Schema(description = "Nome do produtor responsável pelo filme", example = "Bob Gale")
    private String produtor;

    @NotNull(message = "A duração é obrigatória.")
    @Positive(message = "A duração deve ser um valor positivo.")
    @Column(nullable = false)
    @Schema(description = "Duração do filme em minutos", example = "116.0")
    private Float duracao;

    @NotNull(message = "O tipo de mídia é obrigatório.")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    @Schema(description = "Tipo de mídia física do filme", example = "FITA_MAGNETICA")
    private Midia midia;

    public Filme() {
    }

    public Filme(Long id, String nome, String produtor, Float duracao, Midia midia) {
        this.id = id;
        this.nome = nome;
        this.produtor = produtor;
        this.duracao = duracao;
        this.midia = midia;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getProdutor() {
        return produtor;
    }

    public void setProdutor(String produtor) {
        this.produtor = produtor;
    }

    public Float getDuracao() {
        return duracao;
    }

    public void setDuracao(Float duracao) {
        this.duracao = duracao;
    }

    public Midia getMidia() {
        return midia;
    }

    public void setMidia(Midia midia) {
        this.midia = midia;
    }
}
