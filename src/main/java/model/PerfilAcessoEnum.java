package model;

public enum PerfilAcessoEnum {

    ADMINISTRADOR(1, "Administrador"),
    EDITOR(2, "Editor"),
    LEITOR(3, "Leitor");

    private final int codigo;
    private final String descricao;

    PerfilAcessoEnum(int codigo, String descricao) {
        this.codigo = codigo;
        this.descricao = descricao;
    }

    public int getCodigo() {
        return codigo;
    }

    public String getDescricao() {
        return descricao;
    }

    public static PerfilAcessoEnum buscarEtiqueta(int codigo) {
        for (PerfilAcessoEnum perfil : values()) {
            if (perfil.codigo == codigo) {
                return perfil;
            }
        }
        throw new IllegalArgumentException("Código de perfil de acesso inválido: " + codigo);
    }
}