package dao;

import database.Conexao;
import model.PerfilAcessoEnum;
import model.Usuario;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class UsuarioDAO {
    private Conexao conexao;
    private Connection conn;

    public UsuarioDAO() {
        this.conexao = new Conexao();
        this.conn = this.conexao.getConexao();
    }

    public List<Usuario> getUsuarioNome(String nome) {
        String sql = "SELECT * FROM USUARIO WHERE nome LIKE ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, "%" + nome + "%");
            try (ResultSet rs = stmt.executeQuery()) {
                List<Usuario> listaUsuario = new ArrayList<>();

                while (rs.next()) {
                    Usuario u = new Usuario(
                            rs.getInt("id_usuario"),
                            rs.getString("nome"),
                            rs.getString("email"),
                            rs.getString("senha"),
                            PerfilAcessoEnum.buscarEtiqueta(rs.getInt("perfil_acesso")),
                            rs.getInt("ativo")
                    );
                    listaUsuario.add(u);
                }
                return listaUsuario;
            }
        } catch (SQLException ex) {
            System.out.println("Erro ao consultar Usuarios por nome: " + ex.getMessage());
            return null;
        }
    }

    public List<Usuario> getUsuario() {
        String sql = "SELECT * FROM USUARIO";
        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            List<Usuario> listaUsuario = new ArrayList<>();

            while (rs.next()) {
                Usuario u = new Usuario(
                        rs.getInt("id_usuario"),
                        rs.getString("nome"),
                        rs.getString("email"),
                        rs.getString("senha"),
                        PerfilAcessoEnum.buscarEtiqueta(rs.getInt("perfil_acesso")),
                        rs.getInt("ativo")
                );
                listaUsuario.add(u);
            }
            return listaUsuario;
        } catch (SQLException ex) {
            System.out.println("Erro ao consultar todos os Usuarios: " + ex.getMessage());
            return null;
        }
    }

    public void inserir(Usuario usuario) {
        String sql = "INSERT INTO USUARIO(nome, email, senha, perfil_acesso, ativo) VALUES (?,?,?,?,?)";
        try (PreparedStatement stmt = this.conn.prepareStatement(sql)) {
            stmt.setString(1, usuario.getNome());
            stmt.setString(2, usuario.getEmail());
            stmt.setString(3, usuario.getSenha());
            stmt.setInt(4, usuario.getPerfilAcesso().getCodigo());
            stmt.setInt(5, usuario.getAtivo());

            stmt.execute();
        } catch (SQLException ex) {
            System.out.println("Erro ao inserir usuario: " + ex.getMessage());
        }
    }

    public void editar(Usuario usuario) {
        String sql = "UPDATE USUARIO SET nome = ?, email = ?, senha = ?, perfil_acesso = ?, ativo = ? WHERE id_usuario = ?";
        try (PreparedStatement stat = conn.prepareStatement(sql)) {
            stat.setString(1, usuario.getNome());
            stat.setString(2, usuario.getEmail());
            stat.setString(3, usuario.getSenha());
            stat.setInt(4, usuario.getPerfilAcesso().getCodigo());
            stat.setInt(5, usuario.getAtivo());
            stat.setInt(6, usuario.getId());

            stat.execute();
        } catch (SQLException ex) {
            System.out.println("Erro ao atualizar usuario: " + ex.getMessage());
        }
    }

    public void excluir(int id) {
        String sql = "DELETE FROM USUARIO WHERE id_usuario = ?";
        try (PreparedStatement stat = conn.prepareStatement(sql)) {
            stat.setInt(1, id);
            stat.execute();
        } catch (SQLException ex) {
            System.out.println("Erro ao excluir usuario: " + ex.getMessage());
        }
    }

    public Usuario autenticar(String email, String senha) {
        String sql = "SELECT * FROM USUARIO WHERE email = ? AND senha = ? AND ativo = 1";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, email);
            stmt.setString(2, senha);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new Usuario(
                            rs.getInt("id_usuario"),
                            rs.getString("nome"),
                            rs.getString("email"),
                            rs.getString("senha"),
                            PerfilAcessoEnum.buscarEtiqueta(rs.getInt("perfil_acesso")),
                            rs.getInt("ativo")
                    );
                }
            }
        } catch (SQLException ex) {
            System.out.println("Erro ao autenticar usuario: " + ex.getMessage());
        }
        return null;
    }
}