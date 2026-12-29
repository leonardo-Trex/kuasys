package br.unitins.model;

import br.unitins.exceptions.ValidationException;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Entity
@Table(name = "tb_editora")
public class Editora extends BaseEntity {

    @Column(nullable = false)
    private String nome;

    @Column(nullable = false, unique = true, length = 18)
    private String cnpj;

    @OneToMany(mappedBy = "editora", cascade = {CascadeType.PERSIST, CascadeType.MERGE}, fetch = FetchType.LAZY)
    private final List<Colecao> colecoes = new ArrayList<>();

    protected Editora() {
    }

    public Editora(String nome, String cnpj) {
        atualizar(nome, cnpj);
    }

    public void atualizar(String nome, String cnpj) {
        if (nome == null || nome.isBlank()) {
            throw new ValidationException("O nome da editora é obrigatório.");
        }
        if (cnpj == null || cnpj.isBlank()) {
            throw new ValidationException("O CNPJ da editora é obrigatório.");
        }
        this.nome = nome;
        this.cnpj = cnpj;
    }

    public String getNome() {
        return nome;
    }

    public String getCnpj() {
        return cnpj;
    }

    public void addColecao(Colecao c) {
        if (c != null) {
            c.atribuirEditora(this);
            this.colecoes.add(c);
        }
    }

    public void removeColecao(Colecao c) {
        if (c != null) {
            c.atribuirEditora(null);
            this.colecoes.remove(c);
        }
    }

    public List<Colecao> getColecoes() {
        return Collections.unmodifiableList(this.colecoes);
    }

}
