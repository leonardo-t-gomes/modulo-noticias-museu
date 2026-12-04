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

/*
 * Controller da tela administrativa de gerenciamento de usuários. Ele garante que
 * apenas um ADMINISTRADOR logado acesse a tela, configura limites de campos,
 * formata o combo de perfis e a lista de usuários, cadastra novos usuários com
 * validação e permite ativar ou desativar contas de outros usuários.
 */
public class UsuariosController {

    @FXML private TextField txtNome;
    @FXML private TextField txtEmail;
    @FXML private PasswordField txtSenha;
    @FXML private ComboBox<PerfilAcessoEnum> cbPerfil;
    @FXML private ListView<Usuario> listUsuarios;
    @FXML private Label lblMensagem;

    private UsuarioDAO usuarioDAO;
    private final ObservableList<Usuario> usuariosObs = FXCollections.observableArrayList();

    // Valida permissão de administrador, configura campos, combo e lista, e carrega os usuários
    @FXML
    public void initialize() {
        // Redireciona de volta ao feed se não houver sessão ou se o perfil não for ADMINISTRADOR
        if (!SessaoUsuario.estaLogado() || SessaoUsuario.getUsuarioLogado().getPerfilAcesso() != PerfilAcessoEnum.ADMINISTRADOR) {
            voltarFeed();
            return;
        }

        this.usuarioDAO = new UsuarioDAO();
        LimitesCampo.aplicar(txtNome, LimitesCampo.NOME_USUARIO);
        LimitesCampo.aplicar(txtEmail, LimitesCampo.EMAIL_USUARIO);

        // Preenche o ComboBox de perfis, formata sua exibição e deixa EDITOR selecionado por padrão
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

        // Vincula a lista observável à ListView e define como cada usuário é exibido na linha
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

    // Atualiza a lista observável com todos os usuários cadastrados no banco
    private void carregarUsuarios() {
        usuariosObs.setAll(usuarioDAO.listarTodos());
    }

    // Valida os dados informados, insere o novo usuário ativo e limpa o formulário se der certo
    @FXML
    public void cadastrarUsuario() {
        String nome = txtNome.getText() != null ? txtNome.getText().trim() : "";
        String email = txtEmail.getText() != null ? txtEmail.getText().trim() : "";
        String senha = txtSenha.getText() != null ? txtSenha.getText() : "";
        PerfilAcessoEnum perfilSel = cbPerfil.getValue();

        // Verifica campos obrigatórios, tamanho mínimo da senha e duplicidade de e-mail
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

        // Cria o usuário já ativo e envia para persistência via UsuarioDAO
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

    // Alterna entre ATIVO e INATIVO o usuário selecionado, impedindo auto-desativação
    @FXML
    public void alternarStatusSelecionado() {
        Usuario selecionado = listUsuarios.getSelectionModel().getSelectedItem();
        if (selecionado == null) {
            lblMensagem.setText("Selecione um usuário na lista.");
            return;
        }
        // Evita que o administrador bloqueie a própria conta durante a sessão atual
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

    // Navega de volta para a tela principal do feed de notícias
    @FXML
    public void voltarFeed() {
        NavegadorView.irPara(listUsuarios, "FeedView.fxml", "Feed de Notícias - Museu Treze de Maio");
    }
}