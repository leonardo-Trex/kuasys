package br.unitins.model.enums;

import br.unitins.exceptions.ValidationException;

public enum FuncaoCredito {
    ROTEIRISTA(1L, "Roteirista"),
    DESENHISTA(2L, "Desenhista"),
    ARTE_FINALISTA(3L, "Arte-finalista"),
    COLORISTA(4L, "Colorista"),
    LETRISTA(5L, "Letrista"),
    CAPISTA(6L, "Capista"),
    TRADUTOR(7L, "Tradutor");

    private final Long id;
    private final String nome;

    private FuncaoCredito(Long id, String nome) {
        this.id = id;
        this.nome = nome;
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public static FuncaoCredito valueOf(Long id) {
        if (id == null) {
            return null;
        }
        for (FuncaoCredito funcao : values()) {
            if (funcao.getId().equals(id)) {
                return funcao;
            }
        }
        throw new ValidationException("Código inválido para função de crédito: " + id);
    }
}
