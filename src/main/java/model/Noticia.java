package model;

import java.time.LocalDate;

public class Noticia {
    private int id;
    private String titulo;
    private String resumo;
    private String texto;
    private String imagemCapa; // Mapeia para imagem_capa na tabela NOTICIA
    private int categoria; // Código numérico de CategoriaEnum
    private int idAutor; // Mapeia para id_usuario na tabela NOTICIA
    private LocalDate dataPublicacao; // Mapeia para data_publicacao na tabela NOTICIA
    private SituacaoEnum situacao;
    private int destaque;

    public Noticia() {
    }

    public Noticia(int id, String titulo, String resumo, String texto, String imagemCapa,
                   int categoria, int idAutor, LocalDate dataPublicacao,
                   SituacaoEnum situacao, int destaque) {
        this.id = id;
        this.titulo = titulo;
        this.resumo = resumo;
        this.texto = texto;
        this.imagemCapa = imagemCapa;
        this.categoria = categoria;
        this.idAutor = idAutor;
        this.dataPublicacao = dataPublicacao;
        this.situacao = situacao;
        this.destaque = destaque;
    }

    public Noticia(String titulo, String resumo, String texto, String imagemCapa,
                   int categoria, int idAutor, LocalDate dataPublicacao,
                   SituacaoEnum situacao, int destaque) {
        this.titulo = titulo;
        this.resumo = resumo;
        this.texto = texto;
        this.imagemCapa = imagemCapa;
        this.categoria = categoria;
        this.idAutor = idAutor;
        this.dataPublicacao = dataPublicacao;
        this.situacao = situacao;
        this.destaque = destaque;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getResumo() {
        return resumo;
    }

    public void setResumo(String resumo) {
        this.resumo = resumo;
    }

    public String getTexto() {
        return texto;
    }

    public void setTexto(String texto) {
        this.texto = texto;
    }

    public String getImagemCapa() {
        return imagemCapa;
    }

    public void setImagemCapa(String imagemCapa) {
        this.imagemCapa = imagemCapa;
    }

    public int getCategoria() {
        return categoria;
    }

    public void setCategoria(int categoria) {
        this.categoria = categoria;
    }

    public CategoriaEnum getCategoriaEnum() {
        return CategoriaEnum.buscarPorCodigo(this.categoria);
    }

    public int getIdAutor() {
        return idAutor;
    }

    public void setIdAutor(int idAutor) {
        this.idAutor = idAutor;
    }

    public LocalDate getDataPublicacao() {
        return dataPublicacao;
    }

    public void setDataPublicacao(LocalDate dataPublicacao) {
        this.dataPublicacao = dataPublicacao;
    }

    public SituacaoEnum getSituacao() {
        return situacao;
    }

    public void setSituacao(SituacaoEnum situacao) {
        this.situacao = situacao;
    }

    public int getDestaque() {
        return destaque;
    }

    public void setDestaque(int destaque) {
        this.destaque = destaque;
    }
}