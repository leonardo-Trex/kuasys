package br.unitins.model;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Entity
@Table(name = "tb_colecao")
public class Colecao extends BaseEntity {

    @Column(nullable = false)
    private String nome;

    @Column(nullable = false)
    private String descricao;

    @Column(name = "data_inicio_publicacao", nullable = false)
    private LocalDate dataInicioPublicacao;

    @Column(name = "data_fim_publicacao")
    private LocalDate dataFimPublicacao;

    @OneToMany(mappedBy = "colecao", cascade = CascadeType.ALL, orphanRemoval = true)
    private final List<Edicao> edicoes = new ArrayList<>();

    @ManyToOne
    @JoinColumn(name = "editora_id")
    private Editora editora;

    public Colecao() {
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public LocalDate getDataInicioPublicacao() {
        return dataInicioPublicacao;
    }

    public void setDataInicioPublicacao(LocalDate dataInicioPublicacao) {
        this.dataInicioPublicacao = dataInicioPublicacao;
    }

    public LocalDate getDataFimPublicacao() {
        return dataFimPublicacao;
    }

    public void setDataFimPublicacao(LocalDate dataFimPublicacao) {
        this.dataFimPublicacao = dataFimPublicacao;
    }

    public boolean isCompleta() {
        return this.dataFimPublicacao != null;
    }

    public Editora getEditora() {
        return editora;
    }

    public void setEditora(Editora editora) {
        this.editora = editora;
    }

    public List<Edicao> getEdicoes() {
        return Collections.unmodifiableList(this.edicoes);
    }

    public void addEdicao(Edicao e) {
        if (e != null) {
            e.setColecao(this);
            this.edicoes.add(e);
        }
    }

    public void removeEdicao(Edicao e) {
        if (e != null) {
            e.setColecao(null);
            this.edicoes.remove(e);
        }
    }
}
