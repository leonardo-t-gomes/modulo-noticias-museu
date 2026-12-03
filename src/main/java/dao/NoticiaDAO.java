package dao;

import database.Conexao;
import model.CategoriaEnum;
import model.Noticia;
import model.SituacaoEnum;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class NoticiaDAO {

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
                SituacaoEnum.buscarEtiqueta(rs.getInt("situacao"))
        );
    }

    public List<Noticia> getNoticiaTitulo(String titulo) {
        String sql = "SELECT * FROM NOTICIA WHERE titulo LIKE ? AND situacao = ? ORDER BY data_publicacao DESC, id_noticia DESC";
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
        String sql = "SELECT * FROM NOTICIA WHERE situacao = ? ORDER BY data_publicacao DESC, id_noticia DESC";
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
        String sql = "INSERT INTO NOTICIA (titulo, resumo, texto, imagem_capa, categoria, id_usuario, data_publicacao, situacao) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = this.conn.prepareStatement(sql)) {
            stmt.setString(1, noticia.getTitulo());
            stmt.setString(2, noticia.getResumo());
            stmt.setString(3, noticia.getTexto());
            stmt.setString(4, noticia.getImagemCapa());

            int codigoCategoria = noticia.getCategoria() > 0
                    ? noticia.getCategoria()
                    : CategoriaEnum.EXPOSICAO.getCodigo();
            stmt.setInt(5, codigoCategoria);

            stmt.setInt(6, noticia.getIdAutor());

            if (noticia.getDataPublicacao() != null) {
                stmt.setTimestamp(7, Timestamp.valueOf(noticia.getDataPublicacao().atStartOfDay()));
            } else {
                stmt.setNull(7, Types.TIMESTAMP);
            }

            stmt.setInt(8, noticia.getSituacao() != null ? noticia.getSituacao().getCodigo() : 0);
            stmt.executeUpdate();
        } catch (SQLException ex) {
            System.out.println("Erro ao inserir noticia: " + ex.getMessage());
        }
    }

    public void atualizar(Noticia noticia) {
        String sql = "UPDATE NOTICIA SET titulo = ?, resumo = ?, texto = ?, imagem_capa = ?, categoria = ?, id_usuario = ?, data_publicacao = ?, situacao = ? WHERE id_noticia = ?";
        try (PreparedStatement stat = conn.prepareStatement(sql)) {
            stat.setString(1, noticia.getTitulo());
            stat.setString(2, noticia.getResumo());
            stat.setString(3, noticia.getTexto());
            stat.setString(4, noticia.getImagemCapa());

            int codigoCategoria = noticia.getCategoria() > 0
                    ? noticia.getCategoria()
                    : CategoriaEnum.EXPOSICAO.getCodigo();
            stat.setInt(5, codigoCategoria);

            stat.setInt(6, noticia.getIdAutor());

            if (noticia.getDataPublicacao() != null) {
                stat.setTimestamp(7, Timestamp.valueOf(noticia.getDataPublicacao().atStartOfDay()));
            } else {
                stat.setNull(7, Types.TIMESTAMP);
            }

            stat.setInt(8, noticia.getSituacao() != null ? noticia.getSituacao().getCodigo() : 0);
            stat.setInt(9, noticia.getId());
            stat.executeUpdate();
        } catch (SQLException ex) {
            System.out.println("Erro ao atualizar noticia: " + ex.getMessage());
        }
    }

    public void excluir(int id) {
        String sql = "DELETE FROM NOTICIA WHERE id_noticia = ?";
        try (PreparedStatement stat = conn.prepareStatement(sql)) {
            stat.setInt(1, id);
            stat.executeUpdate();
        } catch (SQLException ex) {
            System.out.println("Erro ao excluir noticia: " + ex.getMessage());
        }
    }

    public int inserirRetornandoId(Noticia noticia) {
        String sql = "INSERT INTO NOTICIA (titulo, resumo, texto, imagem_capa, categoria, id_usuario, data_publicacao, situacao) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, noticia.getTitulo());
            stmt.setString(2, noticia.getResumo());
            stmt.setString(3, noticia.getTexto());
            stmt.setString(4, noticia.getImagemCapa());

            if (noticia.getCategoria() > 0) {
                stmt.setInt(5, noticia.getCategoria());
            } else {
                stmt.setNull(5, Types.INTEGER);
            }

            stmt.setInt(6, noticia.getIdAutor());

            if (noticia.getDataPublicacao() != null) {
                stmt.setTimestamp(7, Timestamp.valueOf(noticia.getDataPublicacao().atStartOfDay()));
            } else {
                stmt.setNull(7, Types.TIMESTAMP);
            }

            stmt.setInt(8, noticia.getSituacao() != null ? noticia.getSituacao().getCodigo() : 0);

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