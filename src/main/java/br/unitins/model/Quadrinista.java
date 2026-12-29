package br.unitins.model;

import br.unitins.exceptions.ValidationException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.time.LocalDate;

@Entity
@Table(name = "tb_quadrinista")
public class Quadrinista extends BaseEntity {

    @Column(nullable = false)
    private String nome;

    @Column(nullable = false, length = 50)
    private String nacionalidade;

    @Column(name = "data_nascimento", nullable = false)
    private LocalDate dataNascimento;

    protected Quadrinista() {
    }

    public Quadrinista(String nome, String nacionalidade, LocalDate dataNascimento) {
        atualizar(nome, nacionalidade, dataNascimento);
    }

    public void atualizar(String nome, String nacionalidade, LocalDate dataNascimento) {
        if (nome == null || nome.isBlank()) {
            throw new ValidationException("O nome do quadrinista é obrigatório.");
        }
        if (nacionalidade == null || nacionalidade.isBlank()) {
            throw new ValidationException("A nacionalidade do quadrinista é obrigatória.");
        }
        if (dataNascimento == null) {
            throw new ValidationException("A data de nascimento do quadrinista é obrigatória.");
        }
        this.nome = nome;
        this.nacionalidade = nacionalidade;
        this.dataNascimento = dataNascimento;
    }

    public String getNome() {
        return nome;
    }

    public String getNacionalidade() {
        return nacionalidade;
    }

    public LocalDate getDataNascimento() {
        return dataNascimento;
    }
}
