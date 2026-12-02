package controller;

import br.com.museutrezedemaio.modulonoticiasmuseu.NavegadorView;
import br.com.museutrezedemaio.modulonoticiasmuseu.SessaoUsuario;
import dao.UsuarioDAO;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import model.Usuario;
import util.LimitesCampo;

public class PerfilController {

    @FXML private TextField txtNome;
    @FXML private TextField txtEmail;
    @FXML private PasswordField txtNovaSenha;
    @FXML private PasswordField txtConfirmarSenha;
    @FXML private Label lblMensagem;

    private UsuarioDAO usuarioDAO;

    @FXML
    public void initialize() {
        if (!SessaoUsuario.estaLogado()) {
            voltarFeed();
            return;
        }
        this.usuarioDAO = new UsuarioDAO();
        LimitesCampo.aplicar(txtNome, LimitesCampo.NOME_USUARIO);
        LimitesCampo.aplicar(txtEmail, LimitesCampo.EMAIL_USUARIO);

        Usuario logado = SessaoUsuario.getUsuarioLogado();
        txtNome.setText(logado.getNome());
        txtEmail.setText(logado.getEmail());
    }

    @FXML
    public void salvarPerfil() {
        Usuario logado = SessaoUsuario.getUsuarioLogado();
        if (logado == null) {
            return;
        }

        String nome = txtNome.getText() != null ? txtNome.getText().trim() : "";
        String email = txtEmail.getText() != null ? txtEmail.getText().trim() : "";
        String novaSenha = txtNovaSenha.getText() != null ? txtNovaSenha.getText() : "";
        String confirmar = txtConfirmarSenha.getText() != null ? txtConfirmarSenha.getText() : "";

        if (nome.isEmpty() || email.isEmpty()) {
            lblMensagem.setText("Nome e e-mail são obrigatórios.");
            return;
        }
        if (usuarioDAO.emailJaExiste(email, logado.getId())) {
            lblMensagem.setText("Este e-mail já está em uso por outro usuário.");
            return;
        }
        if (!novaSenha.isEmpty()) {
            if (novaSenha.length() < 6) {
                lblMensagem.setText("A nova senha deve ter pelo menos 6 caracteres.");
                return;
            }
            if (!novaSenha.equals(confirmar)) {
                lblMensagem.setText("A confirmação de senha não confere.");
                return;
            }
        }

        if (usuarioDAO.atualizarProprioPerfil(logado.getId(), nome, email, novaSenha)) {
            logado.setNome(nome);
            logado.setEmail(email);
            voltarFeed();
        } else {
            lblMensagem.setText("Erro ao atualizar dados.");
        }
    }

    @FXML
    public void voltarFeed() {
        NavegadorView.irPara(txtNome, "FeedView.fxml", "Feed de Notícias - Museu Treze de Maio");
    }
}