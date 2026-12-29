package br.unitins.model;

import br.unitins.exceptions.ValidationException;
import jakarta.persistence.*;

@Entity
@Table(name = "tb_endereco")
public class Endereco extends BaseEntity {

    @Column(nullable = false, length = 150)
    private String logradouro;

    @Column(nullable = false, length = 20)
    private String numero;

    @Column(length = 100)
    private String complemento;

    @Column(nullable = false, length = 80)
    private String bairro;

    @Column(nullable = false, length = 80)
    private String cidade;

    @Column(nullable = false, length = 2)
    private String estado;

    @Column(nullable = false, length = 9)
    private String cep;

    @Column(name = "is_principal", nullable = false)
    private Boolean principal;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    protected Endereco() {
    }

    public Endereco(
            String logradouro,
            String numero,
            String complemento,
            String bairro,
            String cidade,
            String estado,
            String cep,
            boolean principal
    ) {
        atualizarDados(logradouro, numero, complemento, bairro, cidade, estado, cep);
        this.principal = principal;
    }

    public void atualizarDados(
            String logradouro,
            String numero,
            String complemento,
            String bairro,
            String cidade,
            String estado,
            String cep
    ) {
        if (logradouro == null || logradouro.isBlank()) {
            throw new ValidationException("O logradouro do endereço é obrigatório.");
        }
        if (numero == null || numero.isBlank()) {
            throw new ValidationException("O número do endereço é obrigatório.");
        }
        if (bairro == null || bairro.isBlank()) {
            throw new ValidationException("O bairro do endereço é obrigatório.");
        }
        if (cidade == null || cidade.isBlank()) {
            throw new ValidationException("A cidade do endereço é obrigatória.");
        }
        if (estado == null || estado.isBlank()) {
            throw new ValidationException("O estado (UF) do endereço é obrigatório.");
        }
        if (cep == null || cep.isBlank()) {
            throw new ValidationException("O CEP do endereço é obrigatório.");
        }
        this.logradouro = logradouro;
        this.numero = numero;
        this.complemento = complemento;
        this.bairro = bairro;
        this.cidade = cidade;
        this.estado = estado;
        this.cep = cep;
    }

    public void marcarComoPrincipal() {
        this.principal = true;
    }

    public void desmarcarComoPrincipal() {
        this.principal = false;
    }

    public String getLogradouro() {
        return logradouro;
    }

    public String getNumero() {
        return numero;
    }

    public String getComplemento() {
        return complemento;
    }

    public String getBairro() {
        return bairro;
    }

    public String getCidade() {
        return cidade;
    }

    public String getEstado() {
        return estado;
    }

    public String getCep() {
        return cep;
    }

    public Boolean getPrincipal() {
        return principal;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    /**
     * Mantém o lado proprietário do relacionamento sincronizado com os métodos
     * {@link Usuario#addEndereco(Endereco)} e
     * {@link Usuario#removeEndereco(Endereco)}.
     *
     * O acesso é restrito ao pacote para que a associação seja alterada pelos
     * métodos auxiliares de {@code Usuario}, evitando mudanças unilaterais.
     */
    void updateUsuario(Usuario usuario) {
        this.usuario = usuario;
    }
}
