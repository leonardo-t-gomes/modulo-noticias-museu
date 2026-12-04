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

/*
 * Controller da tela de login. Ele lê e normaliza os campos de e-mail e senha,
 * valida o preenchimento, consulta o UsuarioDAO para autenticar o usuário,
 * registra a sessão ativa em SessaoUsuario quando o login dá certo e retorna
 * para a tela do feed (ou exibe mensagem de erro em caso de falha).
 */
public class LoginController {

    @FXML
    private TextField txtEmail;

    @FXML
    private PasswordField txtSenha;

    @FXML
    private Label lblMensagem;

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    // Valida os campos, autentica o usuário no banco, inicia a sessão e redireciona ao feed
    @FXML
    private void fazerLogin(ActionEvent event) {
        // Normaliza o e-mail (sem espaços e em minúsculas) e lê a senha digitada
        String email = (txtEmail != null && txtEmail.getText() != null)
                ? txtEmail.getText().trim().toLowerCase()
                : "";
        String senha = (txtSenha != null && txtSenha.getText() != null)
                ? txtSenha.getText()
                : "";

        // Exige que ambos os campos estejam preenchidos antes de consultar o banco
        if (email.isEmpty() || senha.isEmpty()) {
            if (lblMensagem != null) {
                lblMensagem.setText("Preencha e-mail e senha.");
            }
            return;
        }

        // Autentica as credenciais e, se válido, abre a sessão e volta para o feed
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

    // Localiza o FXML do feed, carrega a nova cena e troca o conteúdo da janela atual
    @FXML
    private void voltarFeed(ActionEvent event) {
        // Busca o arquivo FXML do feed a partir da raiz do classpath
        String caminhoFxml = "/br/com/museutrezedemaio/modulonoticiasmuseu/FeedView.fxml";
        URL fxmlLocation = getClass().getResource(caminhoFxml);

        if (fxmlLocation == null) {
            throw new IllegalStateException("Arquivo FXML não encontrado no classpath: " + caminhoFxml);
        }

        try {
            // Carrega o layout da tela do feed e aplica na janela obtida pelo evento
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