package model;

public class Usuario {
    private int id;
    private String nome;
    private String email;
    private String senha;
    private PerfilAcessoEnum perfilAcesso;
    private boolean ativo;

    public Usuario() {
    }

    public Usuario(int id, String nome, String email, String senha, PerfilAcessoEnum perfilAcesso, boolean ativo) {
        this.id = id;
        this.nome = nome;
        this.email = email;
        this.senha = senha;
        this.perfilAcesso = perfilAcesso;
        this.ativo = ativo;
    }

    public Usuario(String nome, String email, String senha, PerfilAcessoEnum perfilAcesso, boolean ativo) {
        this.nome = nome;
        this.email = email;
        this.senha = senha;
        this.perfilAcesso = perfilAcesso;
        this.ativo = ativo;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getSenha() {
        return senha;
    }

    public void setSenha(String senha) {
        this.senha = senha;
    }

    public PerfilAcessoEnum getPerfilAcesso() {
        return perfilAcesso;
    }

    public void setPerfilAcesso(PerfilAcessoEnum perfilAcesso) {
        this.perfilAcesso = perfilAcesso;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public void setAtivo(boolean ativo) {
        this.ativo = ativo;
    }
}