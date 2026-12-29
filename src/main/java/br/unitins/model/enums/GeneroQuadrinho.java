package br.unitins.model.enums;

import br.unitins.exceptions.ValidationException;

public enum GeneroQuadrinho {
    ACAO(1L, "Ação"),
    AVENTURA(2L, "Aventura"),
    FICCAO_CIENTIFICA(3L, "Ficção Cientifica"),
    FANTASIA(4L, "Fantasia"),
    TERROR(5L, "Terror");

    private final Long id;
    private final String nome;

    private GeneroQuadrinho(Long id, String nome) {
        this.id = id;
        this.nome = nome;
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public static GeneroQuadrinho valueOf(Long id) {
        if (id == null) {
            return null;
        }

        for (GeneroQuadrinho gq : values()) {
            if (gq.getId().equals(id)) {
                return gq;
            }
        }
        throw new ValidationException("Código inválido para gênero de quadrinho: " + id);
    }
}
