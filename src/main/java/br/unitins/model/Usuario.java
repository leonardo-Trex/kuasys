package br.unitins.model;

import br.unitins.exceptions.ValidationException;
import br.unitins.model.enums.Perfil;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Entity
@Table(name = "tb_usuario")
public class Usuario extends BaseEntity {

    @Column(name = "keycloak_id", unique = true, nullable = false, length = 50)
    private String keycloakId;

    @Column(nullable = false, length = 150)
    private String nome;

    @Column(nullable = false, unique = true, length = 100)
    private String email;

    @Column(nullable = false, unique = true, length = 14)
    private String cpf;

    @Column(length = 20)
    private String telefone;

    @Transient
    private Perfil perfil;

    @Column(nullable = false)
    private Boolean ativo = true;

    @OneToMany(mappedBy = "usuario", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private final List<Endereco> enderecos = new ArrayList<>();

    protected Usuario() {
    }

    public Usuario(String keycloakId, String nome, String email, String cpf, String telefone) {
        if (keycloakId == null || keycloakId.isBlank()) {
            throw new ValidationException("O identificador Keycloak do usuário é obrigatório.");
        }
        if (nome == null || nome.isBlank()) {
            throw new ValidationException("O nome do usuário é obrigatório.");
        }
        if (email == null || email.isBlank()) {
            throw new ValidationException("O e-mail do usuário é obrigatório.");
        }
        if (cpf == null || cpf.isBlank()) {
            throw new ValidationException("O CPF do usuário é obrigatório.");
        }
        this.keycloakId = keycloakId;
        this.nome = nome;
        this.email = email;
        this.cpf = cpf;
        this.telefone = telefone;
        this.ativo = true;
    }

    public void ativar() {
        this.ativo = true;
    }

    public void desativar() {
        this.ativo = false;
    }

    public String getKeycloakId() {
        return keycloakId;
    }

    public String getNome() {
        return nome;
    }

    public String getEmail() {
        return email;
    }

    public String getCpf() {
        return cpf;
    }

    public String getTelefone() {
        return telefone;
    }

    public Perfil getPerfil() {
        return perfil;
    }

    public Boolean getAtivo() {
        return ativo;
    }

    /**
     * Retorna uma visão somente-leitura da lista para evitar modificações externas diretas
     * e força o uso dos métodos helper addEndereco e removeEndereco.
     */
    public List<Endereco> getEnderecos() {
        return Collections.unmodifiableList(enderecos);
    }

    public void addEndereco(Endereco endereco) {
        if (endereco != null) {
            this.enderecos.add(endereco);
            endereco.updateUsuario(this);
        }
    }

    public void removeEndereco(Endereco endereco) {
        if (endereco != null) {
            this.enderecos.remove(endereco);
            endereco.updateUsuario(null);
        }
    }
}
