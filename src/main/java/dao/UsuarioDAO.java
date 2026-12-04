package dao;

import database.Conexao;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.PerfilAcessoEnum;
import model.Usuario;
import util.SenhaUtil;

public class UsuarioDAO {

    private final Connection conn;

    public UsuarioDAO() {
        this.conn = new Conexao().getConexao();
    }

    public Usuario autenticar(String email, String senhaDigitada) {
        if (conn == null) {
            System.out.println("Erro ao autenticar usuario: conexao nula.");
            return null;
        }
        String sql = "SELECT id_usuario, nome, email, senha, perfil_acesso, ativo FROM USUARIO WHERE email = ? AND ativo = 1";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, email);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    String hashBanco = rs.getString("senha");
                    if (SenhaUtil.verificarSenha(senhaDigitada, hashBanco)) {
                        return mapearUsuario(rs);
                    }
                }
            }
        } catch (SQLException e) {
            System.out.println("Erro ao autenticar usuario: " + e.getMessage());
        }
        return null;
    }

    public boolean emailJaExiste(String email, int idIgnorar) {
        if (conn == null) {
            System.out.println("Erro ao verificar e-mail: conexao nula.");
            return false;
        }
        String sql = "SELECT COUNT(*) FROM USUARIO WHERE email = ? AND id_usuario <> ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, email);
            stmt.setInt(2, idIgnorar);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            System.out.println("Erro ao verificar e-mail: " + e.getMessage());
        }
        return false;
    }

    public boolean inserir(Usuario usuario, String senhaPura) {
        if (conn == null) {
            System.out.println("Erro ao inserir usuario: conexao nula.");
            return false;
        }
        String sql = "INSERT INTO USUARIO (nome, email, senha, perfil_acesso, ativo) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, usuario.getNome());
            stmt.setString(2, usuario.getEmail());
            stmt.setString(3, SenhaUtil.gerarHash(senhaPura));
            stmt.setInt(4, usuario.getPerfilAcesso().getCodigo());
            stmt.setBoolean(5, usuario.isAtivo());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Erro ao inserir usuario: " + e.getMessage());
            return false;
        }
    }

    public List<Usuario> listarTodos() {
        List<Usuario> lista = new ArrayList<>();
        if (conn == null) {
            System.out.println("Erro ao listar usuarios: conexao nula.");
            return lista;
        }
        String sql = "SELECT id_usuario, nome, email, perfil_acesso, ativo FROM USUARIO ORDER BY nome";
        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                lista.add(mapearUsuario(rs));
            }
        } catch (SQLException e) {
            System.out.println("Erro ao listar usuarios: " + e.getMessage());
        }
        return lista;
    }

    public boolean alterarStatusAtivo(int idUsuario, boolean ativo) {
        if (conn == null) {
            System.out.println("Erro ao alterar status do usuario: conexao nula.");
            return false;
        }
        String sql = "UPDATE USUARIO SET ativo = ? WHERE id_usuario = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setBoolean(1, ativo);
            stmt.setInt(2, idUsuario);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Erro ao alterar status do usuario: " + e.getMessage());
            return false;
        }
    }

    public boolean atualizarProprioPerfil(int idUsuario, String nome, String email, String novaSenhaPura) {
        if (conn == null) {
            System.out.println("Erro ao atualizar perfil: conexao nula.");
            return false;
        }
        boolean alteraSenha = novaSenhaPura != null && !novaSenhaPura.isBlank();
        String sql = alteraSenha
                ? "UPDATE USUARIO SET nome = ?, email = ?, senha = ? WHERE id_usuario = ?"
                : "UPDATE USUARIO SET nome = ?, email = ? WHERE id_usuario = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, nome);
            stmt.setString(2, email);
            if (alteraSenha) {
                stmt.setString(3, SenhaUtil.gerarHash(novaSenhaPura));
                stmt.setInt(4, idUsuario);
            } else {
                stmt.setInt(3, idUsuario);
            }
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Erro ao atualizar perfil: " + e.getMessage());
            return false;
        }
    }

    private Usuario mapearUsuario(ResultSet rs) throws SQLException {
        Usuario u = new Usuario();
        u.setId(rs.getInt("id_usuario"));
        u.setNome(rs.getString("nome"));
        u.setEmail(rs.getString("email"));
        u.setPerfilAcesso(PerfilAcessoEnum.buscarEtiqueta(rs.getInt("perfil_acesso")));
        u.setAtivo(rs.getBoolean("ativo"));
        return u;
    }
}