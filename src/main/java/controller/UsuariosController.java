package controller;

import br.com.museutrezedemaio.modulonoticiasmuseu.NavegadorView;
import br.com.museutrezedemaio.modulonoticiasmuseu.SessaoUsuario;
import dao.UsuarioDAO;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.util.StringConverter;
import model.PerfilAcessoEnum;
import model.Usuario;
import util.LimitesCampo;

public class UsuariosController {

    @FXML private TextField txtNome;
    @FXML private TextField txtEmail;
    @FXML private PasswordField txtSenha;
    @FXML private ComboBox<PerfilAcessoEnum> cbPerfil;
    @FXML private ListView<Usuario> listUsuarios;
    @FXML private Label lblMensagem;

    private UsuarioDAO usuarioDAO;
    private final ObservableList<Usuario> usuariosObs = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        if (!SessaoUsuario.estaLogado() || SessaoUsuario.getUsuarioLogado().getPerfilAcesso() != PerfilAcessoEnum.ADMINISTRADOR) {
            voltarFeed();
            return;
        }

        this.usuarioDAO = new UsuarioDAO();
        LimitesCampo.aplicar(txtNome, LimitesCampo.NOME_USUARIO);
        LimitesCampo.aplicar(txtEmail, LimitesCampo.EMAIL_USUARIO);

        cbPerfil.setItems(FXCollections.observableArrayList(PerfilAcessoEnum.values()));
        cbPerfil.setConverter(new StringConverter<>() {
            @Override
            public String toString(PerfilAcessoEnum perfil) {
                if (perfil == null) {
                    return "";
                }
                return perfil.getCodigo() + " - " + perfil.getDescricao();
            }

            @Override
            public PerfilAcessoEnum fromString(String string) {
                return null;
            }
        });
        cbPerfil.getSelectionModel().select(PerfilAcessoEnum.EDITOR);

        listUsuarios.setItems(usuariosObs);
        listUsuarios.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Usuario u, boolean empty) {
                super.updateItem(u, empty);
                if (empty || u == null) {
                    setText(null);
                } else {
                    String perfilNome = u.getPerfilAcesso() != null ? u.getPerfilAcesso().getDescricao() : "Leitor";
                    String status = u.isAtivo() ? "ATIVO" : "INATIVO";
                    setText(u.getNome() + " (" + u.getEmail() + ")  •  Perfil: " + perfilNome + "  •  [" + status + "]");
                }
            }
        });

        carregarUsuarios();
    }

    private void carregarUsuarios() {
        usuariosObs.setAll(usuarioDAO.listarTodos());
    }

    @FXML
    public void cadastrarUsuario() {
        String nome = txtNome.getText() != null ? txtNome.getText().trim() : "";
        String email = txtEmail.getText() != null ? txtEmail.getText().trim() : "";
        String senha = txtSenha.getText() != null ? txtSenha.getText() : "";
        PerfilAcessoEnum perfilSel = cbPerfil.getValue();

        if (nome.isEmpty() || email.isEmpty() || senha.isEmpty() || perfilSel == null) {
            lblMensagem.setText("Preencha nome, e-mail, senha e perfil.");
            return;
        }
        if (senha.length() < 6) {
            lblMensagem.setText("A senha deve ter pelo menos 6 caracteres.");
            return;
        }
        if (usuarioDAO.emailJaExiste(email, 0)) {
            lblMensagem.setText("Já existe um usuário com este e-mail.");
            return;
        }

        Usuario novo = new Usuario();
        novo.setNome(nome);
        novo.setEmail(email);
        novo.setPerfilAcesso(perfilSel);
        novo.setAtivo(true);

        if (usuarioDAO.inserir(novo, senha)) {
            txtNome.clear();
            txtEmail.clear();
            txtSenha.clear();
            cbPerfil.getSelectionModel().select(PerfilAcessoEnum.EDITOR);
            lblMensagem.setText("Usuário cadastrado com sucesso.");
            carregarUsuarios();
        } else {
            lblMensagem.setText("Erro ao cadastrar usuário.");
        }
    }

    @FXML
    public void alternarStatusSelecionado() {
        Usuario selecionado = listUsuarios.getSelectionModel().getSelectedItem();
        if (selecionado == null) {
            lblMensagem.setText("Selecione um usuário na lista.");
            return;
        }
        if (selecionado.getId() == SessaoUsuario.getUsuarioLogado().getId()) {
            lblMensagem.setText("Você não pode desativar sua própria conta logada.");
            return;
        }

        boolean novoStatus = !selecionado.isAtivo();
        if (usuarioDAO.alterarStatusAtivo(selecionado.getId(), novoStatus)) {
            lblMensagem.setText("Status de " + selecionado.getNome() + " atualizado para " + (novoStatus ? "ATIVO" : "INATIVO") + ".");
            carregarUsuarios();
        } else {
            lblMensagem.setText("Erro ao alterar status.");
        }
    }

    @FXML
    public void voltarFeed() {
        NavegadorView.irPara(listUsuarios, "FeedView.fxml", "Feed de Notícias - Museu Treze de Maio");
    }
}