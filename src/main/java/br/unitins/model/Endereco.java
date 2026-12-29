package br.unitins.model;

import jakarta.persistence.*;

@Entity
@Table(name = "tb_endereco")
// TODO resolver a questão do endereço principal!
public class Endereco extends BaseEntity {

    @Column(nullable = false, length = 150)
    private String logradouro;

    @Column(nullable = false, length = 20) // Aceita "S/N", "Lote 10", etc.
    private String numero;

    @Column(length = 100)
    private String complemento;

    @Column(nullable = false, length = 80)
    private String bairro;

    @Column(nullable = false, length = 80)
    private String cidade;

    @Column(nullable = false, length = 2) // Garante o padrão de UF (ex: "TO", "SP")
    private String estado;

    @Column(nullable = false, length = 9) // Aceita "77000-000" ou "77000000"
    private String cep;

    @Column(name = "is_principal", nullable = false)
    private Boolean principal;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    public Endereco() {
    }

    public String getLogradouro() {
        return logradouro;
    }

    public void setLogradouro(String logradouro) {
        this.logradouro = logradouro;
    }

    public String getNumero() {
        return numero;
    }

    public void setNumero(String numero) {
        this.numero = numero;
    }

    public String getComplemento() {
        return complemento;
    }

    public void setComplemento(String complemento) {
        this.complemento = complemento;
    }

    public String getBairro() {
        return bairro;
    }

    public void setBairro(String bairro) {
        this.bairro = bairro;
    }

    public String getCidade() {
        return cidade;
    }

    public void setCidade(String cidade) {
        this.cidade = cidade;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getCep() {
        return cep;
    }

    public void setCep(String cep) {
        this.cep = cep;
    }

    public Boolean getPrincipal() {
        return principal;
    }

    public void setPrincipal(Boolean principal) {
        this.principal = principal;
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
