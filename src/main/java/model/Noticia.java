package model;

import java.time.LocalDate;

public class Noticia {
    private int id;
    private String titulo; // varchar(255)
    private String resumo; // text ou varchar(255)
    private String texto; // text
    private String imagemCapa; // varchar(255)
    private int categoria; // ENUM - 1= x , 2= y , 3=z etc
    private int idAutor; // link com uma tabela de autores quem sabe?
    private LocalDate dataPublicacao; // ver ainda esse local date ai, DATE
    private SituacaoEnum situacao; // ENUM - 1=rascunho , 2=publicada , 3= arquivada
    private int destaque; // tipo um boolean 1 = destaque , 0 = não destaque

    public Noticia(int id,String titulo, String resumo, String texto, String imagemCapa, int categoria, int idAutor,LocalDate dataPublicacao, SituacaoEnum situacao, int destaque) {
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

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }
}
