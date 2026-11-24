package model;

public enum SituacaoEnum {
    RASCUNHO(1,"Rascunho"),
    PUBLICADO(2,"Publicada"),
    ARQUIVADA(3,"Arquivada");

    private final int codigo;
    private final String descricao;

    SituacaoEnum(int codigo, String descricao){
        this.codigo = codigo;
        this.descricao = descricao;
    }

    public int getCodigo() {
        return codigo;
    }

    public String getDescricao() {
        return descricao;
    }

    public static SituacaoEnum buscarEtiqueta(int codigo){
        for (SituacaoEnum situacao : values()){
            if (situacao.codigo == codigo){
                return situacao;
            }
        }
        throw new IllegalArgumentException("Código de situação inválido: " + codigo);
    }

}
