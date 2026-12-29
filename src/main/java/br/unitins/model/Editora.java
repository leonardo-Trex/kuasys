package br.unitins.model;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Entity
@Table(name = "tb_editora")
public class Editora extends BaseEntity {

    private String nome;
    private String cnpj;

    @OneToMany(mappedBy = "editora", cascade = {CascadeType.PERSIST, CascadeType.MERGE}, fetch = FetchType.LAZY)
    private final List<Colecao> colecoes = new ArrayList<>(); // Essa lista não pode ser alterada! só extendida!

    public Editora() {
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getCnpj() {
        return cnpj;
    }

    public void setCnpj(String cnpj) {
        this.cnpj = cnpj;
    }

    public void addColecao(Colecao c) {
        if (c != null) {
            c.setEditora(this);
            this.colecoes.add(c);
        }
    }

    public void removeColecao(Colecao c) {
        if (c != null) {
            c.setEditora(null);
            this.colecoes.remove(c);
        }
    }

    public List<Colecao> getColecoes() {
        return Collections.unmodifiableList(this.colecoes);
    }

}
