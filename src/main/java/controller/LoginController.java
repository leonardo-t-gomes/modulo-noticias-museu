package controller;

import br.com.museutrezedemaio.modulonoticiasmuseu.SessaoUsuario;
import dao.UsuarioDAO;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import model.Usuario;

import java.io.IOException;
import java.net.URL;

public class LoginController {

    @FXML
    private TextField txtEmail;

    @FXML
    private PasswordField txtSenha;

    @FXML
    private Label lblMensagem;

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    @FXML
    private void fazerLogin(ActionEvent event) {
        String email = (txtEmail != null && txtEmail.getText() != null)
                ? txtEmail.getText().trim().toLowerCase()
                : "";
        String senha = (txtSenha != null && txtSenha.getText() != null)
                ? txtSenha.getText()
                : "";

        if (email.isEmpty() || senha.isEmpty()) {
            if (lblMensagem != null) {
                lblMensagem.setText("Preencha e-mail e senha.");
            }
            return;
        }

        Usuario usuario = usuarioDAO.autenticar(email, senha);

        if (usuario != null) {
            SessaoUsuario.iniciarSessao(usuario);
            if (lblMensagem != null) {
                lblMensagem.setText("");
            }
            voltarFeed(event);
        } else if (lblMensagem != null) {
            lblMensagem.setText("E-mail, senha inválidos ou usuário inativo.");
        }
    }

    @FXML
    private void voltarFeed(ActionEvent event) {
        String caminhoFxml = "/br/com/museutrezedemaio/modulonoticiasmuseu/FeedView.fxml";
        URL fxmlLocation = getClass().getResource(caminhoFxml);

        if (fxmlLocation == null) {
            throw new IllegalStateException("Arquivo FXML não encontrado no classpath: " + caminhoFxml);
        }

        try {
            FXMLLoader loader = new FXMLLoader(fxmlLocation);
            Parent root = loader.load();

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            throw new RuntimeException("Erro ao carregar a tela do feed: " + caminhoFxml, e);
        }
    }
}