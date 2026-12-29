package br.unitins.model;

import br.unitins.exceptions.ValidationException;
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

    @OneToMany(mappedBy = "colecao", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private final List<Edicao> edicoes = new ArrayList<>();

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "editora_id", nullable = false)
    private Editora editora;

    protected Colecao() {
    }

    public Colecao(
            String nome,
            String descricao,
            LocalDate dataInicioPublicacao,
            LocalDate dataFimPublicacao,
            Editora editora
    ) {
        atualizar(nome, descricao, dataInicioPublicacao, dataFimPublicacao, editora);
    }

    public void atualizar(
            String nome,
            String descricao,
            LocalDate dataInicioPublicacao,
            LocalDate dataFimPublicacao,
            Editora editora
    ) {
        if (nome == null || nome.isBlank()) {
            throw new ValidationException("O nome da coleção é obrigatório.");
        }
        if (descricao == null || descricao.isBlank()) {
            throw new ValidationException("A descrição da coleção é obrigatória.");
        }
        if (dataInicioPublicacao == null) {
            throw new ValidationException("A data de início de publicação é obrigatória.");
        }
        if (dataFimPublicacao != null && dataFimPublicacao.isBefore(dataInicioPublicacao)) {
            throw new ValidationException("A data de fim de publicação não pode ser anterior à data de início.");
        }
        if (editora == null) {
            throw new ValidationException("A editora da coleção é obrigatória.");
        }
        this.nome = nome;
        this.descricao = descricao;
        this.dataInicioPublicacao = dataInicioPublicacao;
        this.dataFimPublicacao = dataFimPublicacao;
        this.editora = editora;
    }

    public String getNome() {
        return nome;
    }

    public String getDescricao() {
        return descricao;
    }

    public LocalDate getDataInicioPublicacao() {
        return dataInicioPublicacao;
    }

    public LocalDate getDataFimPublicacao() {
        return dataFimPublicacao;
    }

    public boolean isCompleta() {
        return this.dataFimPublicacao != null;
    }

    public Editora getEditora() {
        return editora;
    }

    void atribuirEditora(Editora editora) {
        this.editora = editora;
    }

    public List<Edicao> getEdicoes() {
        return Collections.unmodifiableList(this.edicoes);
    }

    public void addEdicao(Edicao e) {
        if (e != null) {
            e.atribuirColecao(this);
            this.edicoes.add(e);
        }
    }

    public void removeEdicao(Edicao e) {
        if (e != null) {
            e.atribuirColecao(null);
            this.edicoes.remove(e);
        }
    }
}
