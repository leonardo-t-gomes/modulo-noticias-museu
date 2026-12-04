package model;

/*
 * Enum que representa os estados possíveis de uma notícia no ciclo de
 * publicação (RASCUNHO, PUBLICADO e ARQUIVADA). Cada constante associa um código
 * numérico persistido no banco a uma descrição textual e permite localizar a
 * situação correspondente a partir do código.
 */
public enum SituacaoEnum {
    RASCUNHO(1,"Rascunho"),
    PUBLICADO(2,"Publicada"),
    ARQUIVADA(3,"Arquivada");

    private final int codigo;
    private final String descricao;

    // Associa o código numérico e o rótulo descritivo a cada situação de notícia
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

    // Converte um código numérico na situação correspondente ou lança exceção se for inválido
    public static SituacaoEnum buscarEtiqueta(int codigo){
        for (SituacaoEnum situacao : values()){
            if (situacao.codigo == codigo){
                return situacao;
            }
        }
        throw new IllegalArgumentException("Código de situação inválido: " + codigo);
    }

}