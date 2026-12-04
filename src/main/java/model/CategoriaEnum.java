package model;

/*
 * Enum que representa as categorias possíveis de uma notícia no sistema. Cada
 * valor associa um código numérico inteiro (usado na persistência e nos filtros)
 * a uma descrição amigável exibida na interface, além de oferecer busca pelo
 * código com fallback seguro para EXPOSICAO.
 */
public enum CategoriaEnum {
    EXPOSICAO(1, "Exposições"),
    EVENTO(2, "Eventos"),
    HISTORIA(3, "História"),
    AVISO(4, "Avisos");

    private final int codigo;
    private final String descricao;

    // Associa o código numérico e o rótulo legível a cada constante do enum
    CategoriaEnum(int codigo, String descricao) {
        this.codigo = codigo;
        this.descricao = descricao;
    }

    public int getCodigo() {
        return codigo;
    }

    public String getDescricao() {
        return descricao;
    }

    // Localiza a categoria pelo código inteiro; se não encontrar, retorna EXPOSICAO
    public static CategoriaEnum buscarPorCodigo(int codigo) {
        for (CategoriaEnum cat : values()) {
            if (cat.codigo == codigo) {
                return cat;
            }
        }
        return EXPOSICAO;
    }

    @Override
    public String toString() {
        return descricao; // faz o ComboBox exibir a descrição amigável automaticamente
    }
}