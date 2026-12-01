package dao;

import database.Conexao;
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

    private Conexao conexao;
    private Connection conn;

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
                rs.getString("imagemCapa"),
                rs.getInt("categoria"),
                rs.getInt("id_usuario"),
                dataPublicacao,
                SituacaoEnum.buscarEtiqueta(rs.getInt("situacao")),
                rs.getInt("destaque")
        );
    }

    public List<Noticia> getNoticiaTitulo(String titulo) {
        String sql = "SELECT n.*, a.arquivo AS imagemCapa, COALESCE(a.destaque, 0) AS destaque " +
                "FROM NOTICIA n " +
                "LEFT JOIN Arquivos a ON a.id_noticia = n.id_noticia AND a.destaque = 1 " +
                "WHERE n.titulo LIKE ? AND n.situacao = ?";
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
        String sql = "SELECT n.*, a.arquivo AS imagemCapa, COALESCE(a.destaque, 0) AS destaque " +
                "FROM NOTICIA n " +
                "LEFT JOIN Arquivos a ON a.id_noticia = n.id_noticia AND a.destaque = 1 " +
                "WHERE n.situacao = ?";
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
        String sql = "INSERT INTO NOTICIA(titulo, resumo, texto, categoria, id_usuario, data_publicacao, situacao) VALUES (?,?,?,?,?,?,?)";
        try (PreparedStatement stmt = this.conn.prepareStatement(sql)) {
            stmt.setString(1, noticia.getTitulo());
            stmt.setString(2, noticia.getResumo());
            stmt.setString(3, noticia.getTexto());
            stmt.setInt(4, noticia.getCategoria());
            stmt.setInt(5, noticia.getIdAutor());

            if (noticia.getDataPublicacao() != null) {
                stmt.setDate(6, Date.valueOf(noticia.getDataPublicacao()));
            } else {
                stmt.setDate(6, null);
            }

            stmt.setInt(7, noticia.getSituacao() != null ? noticia.getSituacao().getCodigo() : 0);

            stmt.execute();
        } catch (SQLException ex) {
            System.out.println("Erro ao inserir noticia: " + ex.getMessage());
        }
    }

    public void editar(Noticia noticia) {
        String sql = "UPDATE NOTICIA SET titulo = ?, resumo = ?, texto = ?, categoria = ?, id_usuario = ?, data_publicacao = ?, situacao = ? WHERE id_noticia = ?";
        try (PreparedStatement stat = conn.prepareStatement(sql)) {
            stat.setString(1, noticia.getTitulo());
            stat.setString(2, noticia.getResumo());
            stat.setString(3, noticia.getTexto());
            stat.setInt(4, noticia.getCategoria());
            stat.setInt(5, noticia.getIdAutor());

            if (noticia.getDataPublicacao() != null) {
                stat.setDate(6, Date.valueOf(noticia.getDataPublicacao()));
            } else {
                stat.setDate(6, null);
            }

            stat.setInt(7, noticia.getSituacao() != null ? noticia.getSituacao().getCodigo() : 0);
            stat.setInt(8, noticia.getId());

            stat.execute();
        } catch (SQLException ex) {
            System.out.println("Erro ao atualizar noticia: " + ex.getMessage());
        }
    }

    public void excluir(int id) {
        String sql = "DELETE FROM NOTICIA WHERE id_noticia = ?";
        try (PreparedStatement stat = conn.prepareStatement(sql)) {
            stat.setInt(1, id);
            stat.execute();
        } catch (SQLException ex) {
            System.out.println("Erro ao excluir noticia: " + ex.getMessage());
        }
    }

    public int inserirRetornandoId(Noticia noticia) {
        String sql = "INSERT INTO NOTICIA (titulo, resumo, texto, categoria, id_usuario, data_publicacao, situacao) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, noticia.getTitulo());
            stmt.setString(2, noticia.getResumo());
            stmt.setString(3, noticia.getTexto());
            if (noticia.getCategoria() > 0) {
                stmt.setInt(4, noticia.getCategoria());
            } else {
                stmt.setNull(4, Types.INTEGER);
            }
            stmt.setInt(5, noticia.getIdAutor());
            if (noticia.getDataPublicacao() != null) {
                stmt.setTimestamp(6, Timestamp.valueOf(noticia.getDataPublicacao().atStartOfDay()));
            } else {
                stmt.setNull(6, Types.TIMESTAMP);
            }
            stmt.setInt(7, noticia.getSituacao().getCodigo());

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

    public void inserirArquivo(int idNoticia, String caminhoArquivo, int destaque) {
        String sql = "INSERT INTO Arquivos (id_noticia, arquivo, destaque) VALUES (?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idNoticia);
            stmt.setString(2, caminhoArquivo);
            stmt.setInt(3, destaque);
            stmt.executeUpdate();
        } catch (SQLException ex) {
            System.out.println("Erro ao salvar arquivo da noticia: " + ex.getMessage());
        }
    }
}