package br.unitins.model.enums;

import br.unitins.security.Roles;

public enum Perfil {
    ADMIN(1L, "Admin", Roles.ADMIN),
    USUARIO(2L, "usuario", Roles.USER);

    private final Long id;
    private final String nome;
    private final String keycloakRole;

    private Perfil(Long id, String nome, String keycloakRole) {
        this.id = id;
        this.nome = nome;
        this.keycloakRole = keycloakRole;
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getKeycloakRole() {
        return keycloakRole;
    }

//    TODO: melhorar essa verificação de null, retorno deve ser algo do tipo status inválido!

    public static Perfil valueOf(Long id) {
        if (id == null)
            return null;

        for (Perfil perfil : values()) {
            if (perfil.getId().equals(id))
                return perfil;
        }
        return null;
    }
}
