package br.unitins.model;

import br.unitins.converter.GeneroQuadrinhoConverter;
import br.unitins.exceptions.ValidationException;
import br.unitins.model.enums.GeneroQuadrinho;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Entity
@Table(name = "tb_quadrinho")
public class Quadrinho extends BaseEntity {

    @Column(nullable = false)
    private String titulo;

    @Column(length = 1000)
    private String sinopse;

    @Column(name = "codigo_genero", nullable = false)
    @Convert(converter = GeneroQuadrinhoConverter.class)
    private GeneroQuadrinho genero;

    @OneToMany(mappedBy = "quadrinho", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private final List<Edicao> edicoes = new ArrayList<>();

    @OneToMany(mappedBy = "quadrinho", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private final List<Credito> creditos = new ArrayList<>();

    protected Quadrinho() {
    }

    public Quadrinho(String titulo, String sinopse, GeneroQuadrinho genero) {
        atualizar(titulo, sinopse, genero);
    }

    public void atualizar(String titulo, String sinopse, GeneroQuadrinho genero) {
        if (titulo == null || titulo.isBlank()) {
            throw new ValidationException("O título do quadrinho é obrigatório.");
        }
        if (genero == null) {
            throw new ValidationException("O gênero do quadrinho é obrigatório.");
        }
        this.titulo = titulo;
        this.sinopse = sinopse;
        this.genero = genero;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getSinopse() {
        return sinopse;
    }

    public GeneroQuadrinho getGenero() {
        return genero;
    }

    public List<Edicao> getEdicoes() {
        return Collections.unmodifiableList(edicoes);
    }

    public List<Credito> getCreditos() {
        return Collections.unmodifiableList(creditos);
    }

    public void addEdicao(Edicao e) {
        if (e != null) {
            this.edicoes.add(e);
            e.atribuirQuadrinho(this);
        }
    }

    public void removeEdicao(Edicao e) {
        if (e != null) {
            this.edicoes.remove(e);
            e.atribuirQuadrinho(null);
        }
    }

    public void addCredito(Credito credito) {
        if (credito != null) {
            this.creditos.add(credito);
            credito.atribuirQuadrinho(this);
        }
    }

    public void removeCredito(Credito credito) {
        if (credito != null) {
            this.creditos.remove(credito);
            credito.atribuirQuadrinho(null);
        }
    }
}
