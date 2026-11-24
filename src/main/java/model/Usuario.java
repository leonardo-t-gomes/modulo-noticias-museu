package model;

public class Usuario {
    private String nome; // varchar(255)
    private String email; // varchar(255)
    private String senha;
    private PerfilAcessoEnum perfilAcesso; // ENUM - 1=administrador, 2=editor, 3= leitor
    private int ativo; // 0 = Não, 1 = Sim

    public Usuario(String nome, String email, String senha, PerfilAcessoEnum perfilAcesso, int ativo) {
        this.nome = nome;
        email = email;
        this.senha = senha;
        this.perfilAcesso = perfilAcesso;
        this.ativo = ativo;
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
        email = email;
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

    public int getAtivo() {
        return ativo;
    }

    public void setAtivo(int ativo) {
        this.ativo = ativo;
    }
}
