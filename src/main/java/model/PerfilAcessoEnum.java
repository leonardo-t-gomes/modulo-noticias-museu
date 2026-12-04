package model;

/*
 * Enum que define os perfis de acesso do sistema e seus níveis de permissão
 * (ADMINISTRADOR, EDITOR e LEITOR). Cada valor vincula um código numérico
 * armazenado no banco a uma descrição legível e permite converter códigos em
 * constantes por meio de buscarEtiqueta.
 */
public enum PerfilAcessoEnum {

    ADMINISTRADOR(1, "Administrador"),
    EDITOR(2, "Editor"),
    LEITOR(3, "Leitor");

    private final int codigo;
    private final String descricao;

    // Associa o código numérico e a descrição amigável a cada perfil de acesso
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

    // Converte um código numérico no perfil correspondente ou lança exceção se for inválido
    public static PerfilAcessoEnum buscarEtiqueta(int codigo) {
        for (PerfilAcessoEnum perfil : values()) {
            if (perfil.codigo == codigo) {
                return perfil;
            }
        }
        throw new IllegalArgumentException("Código de perfil de acesso inválido: " + codigo);
    }
}