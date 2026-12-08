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

/*
- Classe DAO responsável por todas as operações de acesso a dados da entidade
- Noticia no banco de dados. Ela centraliza a conexão JDBC, converte registros
- SQL em objetos Noticia, preenche parâmetros de escrita com tratamento de valores
- nulos/padrão e executa consultas de publicação, busca, inserção, atualização e
- exclusão.
 */
public class NoticiaDAO {

    private static final String COLUNAS_NOTICIA =
            "id_noticia, titulo, resumo, texto, imagem_capa, categoria, id_usuario, data_publicacao, situacao";

    private final Conexao conexao;
    private final Connection conn;

    // Abre a conexão com o banco ao instanciar o DAO
    public NoticiaDAO() {
        this.conexao = new Conexao();
        this.conn = this.conexao.getConexao();
    }

    // Converte a linha atual do ResultSet em uma instância de Noticia com LocalDate e SituacaoEnum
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

    // Garante um código de categoria válido, caindo em EXPOSICAO caso não esteja informado
    private int resolverCategoria(Noticia noticia) {
        return noticia.getCategoria() > 0
                ? noticia.getCategoria()
                : CategoriaEnum.EXPOSICAO.getCodigo();
    }

    // Preenche os 8 campos comuns de INSERT e UPDATE, tratando data nula e situação padrão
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
    }

    // Busca notícias PUBLICADAS cujo título contenha o termo informado, ordenadas da mais recente
    public List<Noticia> getNoticiaTitulo(String titulo) {
        if (conn == null) {
            System.out.println("Erro ao consultar Noticias por titulo: conexao nula.");
            return List.of();
        }
        String sql = "SELECT " + COLUNAS_NOTICIA + " FROM NOTICIA "
                + "WHERE titulo LIKE ? AND situacao = ? "
                + "ORDER BY data_publicacao DESC, id_noticia DESC";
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

    // Lista todas as notícias PUBLICADAS ordenadas por data de publicação e ID decrescentes
    public List<Noticia> getNoticia() {
        if (conn == null) {
            System.out.println("Erro ao consultar todas as Noticias: conexao nula.");
            return List.of();
        }
        String sql = "SELECT " + COLUNAS_NOTICIA + " FROM NOTICIA "
                + "WHERE situacao = ? "
                + "ORDER BY data_publicacao DESC, id_noticia DESC";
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

    // Lista todas as notícias (rascunhos, publicadas e arquivadas) para gestão no formulário
    public List<Noticia> getTodasNoticias() {
        if (conn == null) {
            System.out.println("Erro ao consultar todas as Noticias (gestao): conexao nula.");
            return List.of();
        }
        String sql = "SELECT " + COLUNAS_NOTICIA + " FROM NOTICIA "
                + "ORDER BY id_noticia DESC, data_publicacao DESC";
        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            List<Noticia> listaNoticia = new ArrayList<>();
            while (rs.next()) {
                listaNoticia.add(mapearNoticia(rs));
            }
            return listaNoticia;
        } catch (SQLException ex) {
            System.out.println("Erro ao consultar todas as Noticias (gestao): " + ex.getMessage());
            return List.of();
        }
    }

    // Insere um novo registro de notícia na tabela NOTICIA
    public void inserir(Noticia noticia) {
        if (conn == null) {
            System.out.println("Erro ao inserir noticia: conexao nula.");
            return;
        }
        String sql = "INSERT INTO NOTICIA (" + COLUNAS_NOTICIA.replace("id_noticia, ", "") + ") "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            preencherParametrosEscrita(stmt, noticia);
            stmt.executeUpdate();
        } catch (SQLException ex) {
            System.out.println("Erro ao inserir noticia: " + ex.getMessage());
        }
    }

    // Atualiza os dados de uma notícia existente com base no seu id_noticia
    public void atualizar(Noticia noticia) {
        if (conn == null) {
            System.out.println("Erro ao atualizar noticia: conexao nula.");
            return;
        }
        String sql = "UPDATE NOTICIA SET titulo = ?, resumo = ?, texto = ?, imagem_capa = ?, "
                + "categoria = ?, id_usuario = ?, data_publicacao = ?, situacao = ? "
                + "WHERE id_noticia = ?";
        try (PreparedStatement stat = conn.prepareStatement(sql)) {
            preencherParametrosEscrita(stat, noticia);
            stat.setInt(9, noticia.getId());
            stat.executeUpdate();
        } catch (SQLException ex) {
            System.out.println("Erro ao atualizar noticia: " + ex.getMessage());
        }
    }

    // Remove permanentemente uma notícia pelo ID informado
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

    // Insere a notícia e retorna o ID gerado pelo banco (ou -1 em caso de falha)
    public int inserirRetornandoId(Noticia noticia) {
        if (conn == null) {
            System.out.println("Erro ao inserir noticia: conexao nula.");
            return -1;
        }
        String sql = "INSERT INTO NOTICIA (" + COLUNAS_NOTICIA.replace("id_noticia, ", "") + ") "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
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