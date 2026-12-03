package model;

import java.time.LocalDate;

public class Noticia {
    private int id;
    private String titulo;
    private String resumo;
    private String texto;
    private String imagemCapa;
    private int categoria;
    private int idAutor;
    private LocalDate dataPublicacao;
    private SituacaoEnum situacao;
    private boolean destaque;

    public Noticia() {
    }

    public Noticia(int id, String titulo, String resumo, String texto, String imagemCapa,
                   int categoria, int idAutor, LocalDate dataPublicacao,
                   SituacaoEnum situacao, boolean destaque) {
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
                   SituacaoEnum situacao, boolean destaque) {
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

    public Noticia(int id, String titulo, String resumo, String texto, String imagemCapa,
                   int categoria, int idAutor, LocalDate dataPublicacao,
                   SituacaoEnum situacao) {
        this(id, titulo, resumo, texto, imagemCapa, categoria, idAutor, dataPublicacao, situacao, false);
    }

    public Noticia(String titulo, String resumo, String texto, String imagemCapa,
                   int categoria, int idAutor, LocalDate dataPublicacao,
                   SituacaoEnum situacao) {
        this(titulo, resumo, texto, imagemCapa, categoria, idAutor, dataPublicacao, situacao, false);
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

    public boolean isDestaque() {
        return destaque;
    }

    public void setDestaque(boolean destaque) {
        this.destaque = destaque;
    }
}