package model;

public enum CategoriaEnum {
    EXPOSICAO(1, "Exposições"),
    EVENTO(2, "Eventos"),
    HISTORIA(3, "História"),
    AVISO(4, "Avisos");

    private final int codigo;
    private final String descricao;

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