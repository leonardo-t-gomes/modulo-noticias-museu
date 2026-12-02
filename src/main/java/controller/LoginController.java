package controller;

import dao.UsuarioDAO;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import model.Usuario;

import java.io.IOException;

import br.com.museutrezedemaio.modulonoticiasmuseu.SessaoUsuario;

public class LoginController {
    @FXML private TextField txtEmail;
    @FXML private PasswordField txtSenha;
    @FXML private Label lblMensagem;

    private UsuarioDAO usuarioDAO;

    @FXML
    public void initialize() {
        this.usuarioDAO = new UsuarioDAO();
    }

    @FXML
    public void fazerLogin() {
        String email = txtEmail.getText() != null ? txtEmail.getText().trim() : "";
        String senha = txtSenha.getText() != null ? txtSenha.getText() : "";

        if (email.isEmpty() || senha.isEmpty()) {
            lblMensagem.setText("Preencha o e-mail e a senha.");
            return;
        }

        Usuario usuario = usuarioDAO.autenticar(email, senha);

        if (usuario == null) {
            lblMensagem.setText("E-mail ou senha inválidos, ou usuário inativo.");
            return;
        }
        SessaoUsuario.iniciarSessao(usuario);
        voltarFeed();
    }

    @FXML
    public void voltarFeed() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("FeedView.fxml"));
            Scene scene = new Scene(loader.load());
            Stage stage = (Stage) txtEmail.getScene().getWindow();
            stage.setTitle("Feed de Notícias - Museu Treze de Maio");
            stage.setScene(scene);
        } catch (IOException e) {
            lblMensagem.setText("Erro ao retornar ao Feed.");
        }
    }
}