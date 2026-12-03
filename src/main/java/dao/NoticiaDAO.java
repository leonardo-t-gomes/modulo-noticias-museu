package dao;

import database.Conexao;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import model.CategoriaEnum;
import model.Noticia;
import model.SituacaoEnum;

public class NoticiaDAO {

    private static final String COLUNAS_NOTICIA =
            "id_noticia, titulo, resumo, texto, imagem_capa, categoria, id_usuario, data_publicacao, situacao, destaque";

    private final Conexao conexao;
    private final Connection conn;

    public NoticiaDAO() {
        this.conexao = new Conexao();
        this.conn = this.conexao.getConexao();
    }

    private Noticia mapearNoticia(ResultSet rs) throws SQLException {
        Date dataSql = rs.getDate("data_publicacao");
        LocalDate dataPublicacao = (dataSql != null) ? dataSql.toLocalDate() : null;

        return new Noticia(
                rs.getInt("id_noticia"),
                rs.getString("titulo"),
                rs.getString("resumo"),
                rs.getString("texto"),
                rs.getString("imagem_capa"),
                rs.getInt("categoria"),
                rs.getInt("id_usuario"),
                dataPublicacao,
                SituacaoEnum.buscarEtiqueta(rs.getInt("situacao")),
                rs.getBoolean("destaque")
        );
    }

    private int resolverCategoria(Noticia noticia) {
        return noticia.getCategoria() > 0
                ? noticia.getCategoria()
                : CategoriaEnum.EXPOSICAO.getCodigo();
    }

    private void preencherParametrosEscrita(PreparedStatement stmt, Noticia noticia) throws SQLException {
        stmt.setString(1, noticia.getTitulo());
        stmt.setString(2, noticia.getResumo());
        stmt.setString(3, noticia.getTexto());
        stmt.setString(4, noticia.getImagemCapa());
        stmt.setInt(5, resolverCategoria(noticia));
        stmt.setInt(6, noticia.getIdAutor());

        if (noticia.getDataPublicacao() != null) {
            stmt.setDate(7, Date.valueOf(noticia.getDataPublicacao()));
        } else {
            stmt.setNull(7, Types.DATE);
        }

        int codigoSituacao = noticia.getSituacao() != null
                ? noticia.getSituacao().getCodigo()
                : SituacaoEnum.RASCUNHO.getCodigo();
        stmt.setInt(8, codigoSituacao);
        stmt.setBoolean(9, noticia.isDestaque());
    }

    public List<Noticia> getNoticiaTitulo(String titulo) {
        if (conn == null) {
            System.out.println("Erro ao consultar Noticias por titulo: conexao nula.");
            return List.of();
        }
        String sql = "SELECT " + COLUNAS_NOTICIA + " FROM NOTICIA "
                + "WHERE titulo LIKE ? AND situacao = ? "
                + "ORDER BY destaque DESC, data_publicacao DESC, id_noticia DESC";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, "%" + titulo + "%");
            stmt.setInt(2, SituacaoEnum.PUBLICADO.getCodigo());
            try (ResultSet rs = stmt.executeQuery()) {
                List<Noticia> listaNoticia = new ArrayList<>();
                while (rs.next()) {
                    listaNoticia.add(mapearNoticia(rs));
                }
                return listaNoticia;
            }
        } catch (SQLException ex) {
            System.out.println("Erro ao consultar Noticias por titulo: " + ex.getMessage());
            return List.of();
        }
    }

    public List<Noticia> getNoticia() {
        if (conn == null) {
            System.out.println("Erro ao consultar todas as Noticias: conexao nula.");
            return List.of();
        }
        String sql = "SELECT " + COLUNAS_NOTICIA + " FROM NOTICIA "
                + "WHERE situacao = ? "
                + "ORDER BY destaque DESC, data_publicacao DESC, id_noticia DESC";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, SituacaoEnum.PUBLICADO.getCodigo());
            try (ResultSet rs = stmt.executeQuery()) {
                List<Noticia> listaNoticia = new ArrayList<>();
                while (rs.next()) {
                    listaNoticia.add(mapearNoticia(rs));
                }
                return listaNoticia;
            }
        } catch (SQLException ex) {
            System.out.println("Erro ao consultar todas as Noticias: " + ex.getMessage());
            return List.of();
        }
    }

    public void inserir(Noticia noticia) {
        if (conn == null) {
            System.out.println("Erro ao inserir noticia: conexao nula.");
            return;
        }
        String sql = "INSERT INTO NOTICIA (" + COLUNAS_NOTICIA.replace("id_noticia, ", "") + ") "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            preencherParametrosEscrita(stmt, noticia);
            stmt.executeUpdate();
        } catch (SQLException ex) {
            System.out.println("Erro ao inserir noticia: " + ex.getMessage());
        }
    }

    public void atualizar(Noticia noticia) {
        if (conn == null) {
            System.out.println("Erro ao atualizar noticia: conexao nula.");
            return;
        }
        String sql = "UPDATE NOTICIA SET titulo = ?, resumo = ?, texto = ?, imagem_capa = ?, "
                + "categoria = ?, id_usuario = ?, data_publicacao = ?, situacao = ?, destaque = ? "
                + "WHERE id_noticia = ?";
        try (PreparedStatement stat = conn.prepareStatement(sql)) {
            preencherParametrosEscrita(stat, noticia);
            stat.setInt(10, noticia.getId());
            stat.executeUpdate();
        } catch (SQLException ex) {
            System.out.println("Erro ao atualizar noticia: " + ex.getMessage());
        }
    }

    public void excluir(int id) {
        if (conn == null) {
            System.out.println("Erro ao excluir noticia: conexao nula.");
            return;
        }
        String sql = "DELETE FROM NOTICIA WHERE id_noticia = ?";
        try (PreparedStatement stat = conn.prepareStatement(sql)) {
            stat.setInt(1, id);
            stat.executeUpdate();
        } catch (SQLException ex) {
            System.out.println("Erro ao excluir noticia: " + ex.getMessage());
        }
    }

    public int inserirRetornandoId(Noticia noticia) {
        if (conn == null) {
            System.out.println("Erro ao inserir noticia: conexao nula.");
            return -1;
        }
        String sql = "INSERT INTO NOTICIA (" + COLUNAS_NOTICIA.replace("id_noticia, ", "") + ") "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            preencherParametrosEscrita(stmt, noticia);
            stmt.executeUpdate();
            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        } catch (SQLException ex) {
            System.out.println("Erro ao inserir noticia: " + ex.getMessage());
        }
        return -1;
    }
}