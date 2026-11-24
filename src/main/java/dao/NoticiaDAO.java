package dao;

import database.Conexao;
import model.Noticia;
import model.SituacaoEnum;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class NoticiaDAO {

    private Conexao conexao;
    private Connection conn;

    public NoticiaDAO() {
        this.conexao = new Conexao();
        this.conn = this.conexao.getConexao();
    }

    public List<Noticia> getNoticiaTitulo(String titulo) {
        String sql = "SELECT * FROM noticias WHERE titulo LIKE ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, "%" + titulo + "%");
            try (ResultSet rs = stmt.executeQuery()) {
                List<Noticia> listaNoticia = new ArrayList<>();

                while (rs.next()) {
                    Date dataSql = rs.getDate("dataPublicacao");
                    LocalDate dataPublicacao = (dataSql != null) ? dataSql.toLocalDate() : null;

                    Noticia n = new Noticia(
                            rs.getInt("id"),
                            rs.getString("titulo"),
                            rs.getString("resumo"),
                            rs.getString("texto"),
                            rs.getString("imagemCapa"),
                            rs.getInt("categoria"),
                            rs.getInt("idAutor"),
                            dataPublicacao,
                            SituacaoEnum.buscarEtiqueta(rs.getInt("situacao")),
                            rs.getInt("destaque")
                    );
                    listaNoticia.add(n);
                }
                return listaNoticia;
            }
        } catch (SQLException ex) {
            System.out.println("Erro ao consultar Noticias por titulo: " + ex.getMessage());
            return null;
        }
    }

    public List<Noticia> getNoticia() {
        String sql = "SELECT * FROM noticias";
        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            List<Noticia> listaNoticia = new ArrayList<>();

            while (rs.next()) {
                Date dataSql = rs.getDate("dataPublicacao");
                LocalDate dataPublicacao = (dataSql != null) ? dataSql.toLocalDate() : null;

                Noticia n = new Noticia(
                        rs.getInt("id"),
                        rs.getString("titulo"),
                        rs.getString("resumo"),
                        rs.getString("texto"),
                        rs.getString("imagemCapa"),
                        rs.getInt("categoria"),
                        rs.getInt("idAutor"),
                        dataPublicacao,
                        SituacaoEnum.buscarEtiqueta(rs.getInt("situacao")),
                        rs.getInt("destaque")
                );
                listaNoticia.add(n);
            }
            return listaNoticia;
        } catch (SQLException ex) {
            System.out.println("Erro ao consultar todas as Noticias: " + ex.getMessage());
            return null;
        }
    }

    public void inserir(Noticia noticia) {
        String sql = "INSERT INTO noticias(titulo,resumo,texto,imagemCapa,categoria,idAutor,dataPublicacao,situacao,destaque) VALUES (?,?,?,?,?,?,?,?,?);";
        try (PreparedStatement stmt = this.conn.prepareStatement(sql)) {
            stmt.setString(1, noticia.getTitulo());
            stmt.setString(2, noticia.getResumo());
            stmt.setString(3, noticia.getTexto());
            stmt.setString(4, noticia.getImagemCapa());
            stmt.setInt(5, noticia.getCategoria());
            stmt.setInt(6, noticia.getIdAutor());

            if (noticia.getDataPublicacao() != null) {
                stmt.setDate(7, Date.valueOf(noticia.getDataPublicacao()));
            } else {
                stmt.setDate(7, null);
            }

            stmt.setInt(8, noticia.getSituacao().getCodigo());
            stmt.setInt(9, noticia.getDestaque());

            stmt.execute();
        } catch (SQLException ex) {
            System.out.println("Erro ao inserir noticia: " + ex.getMessage());
        }
    }

    public void editar(Noticia noticia) {
        String sql = "UPDATE noticias SET titulo = ?, resumo = ?, texto = ?, imagemCapa = ?, categoria = ?, idAutor = ?, dataPublicacao = ?, situacao = ?, destaque = ? WHERE id = ?";
        try (PreparedStatement stat = conn.prepareStatement(sql)) {
            stat.setString(1, noticia.getTitulo());
            stat.setString(2, noticia.getResumo());
            stat.setString(3, noticia.getTexto());
            stat.setString(4, noticia.getImagemCapa());
            stat.setInt(5, noticia.getCategoria());
            stat.setInt(6, noticia.getIdAutor());

            if (noticia.getDataPublicacao() != null) {
                stat.setDate(7, Date.valueOf(noticia.getDataPublicacao()));
            } else {
                stat.setDate(7, null);
            }

            stat.setInt(8, noticia.getSituacao().getCodigo());
            stat.setInt(9, noticia.getDestaque());
            stat.setInt(10, noticia.getId());

            stat.execute();
        } catch (SQLException ex) {
            System.out.println("Erro ao atualizar noticia: " + ex.getMessage());
        }
    }

    public void excluir(int id) {
        String sql = "DELETE FROM noticias WHERE id = ?";
        try (PreparedStatement stat = conn.prepareStatement(sql)) {
            stat.setInt(1, id);
            stat.execute();
        } catch (SQLException ex) {
            System.out.println("Erro ao excluir noticia: " + ex.getMessage());
        }
    }
}