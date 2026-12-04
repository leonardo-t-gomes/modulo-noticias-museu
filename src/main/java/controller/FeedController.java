package controller;

import br.com.museutrezedemaio.modulonoticiasmuseu.NavegadorView;
import br.com.museutrezedemaio.modulonoticiasmuseu.SessaoUsuario;
import dao.NoticiaDAO;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import model.CategoriaEnum;
import model.Noticia;
import model.PerfilAcessoEnum;
import model.Usuario;

public class FeedController {

    @FXML private Label lblUsuarioLogado;
    @FXML private Button btnNovaNoticia;
    @FXML private Button btnAcaoSessao;
    @FXML private TextField txtBusca;
    @FXML private ComboBox<CategoriaEnum> cbFiltroCategoria;
    @FXML private ListView<Noticia> listNoticias;
    @FXML private Label lblDetalheTitulo;
    @FXML private Label lblDetalheMeta;
    @FXML private HBox boxAcoesNoticia;
    @FXML private Button btnEditarNoticia;
    @FXML private Button btnExcluirNoticia;
    @FXML private ImageView imgDetalheCapa;
    @FXML private Label lblDetalheResumo;
    @FXML private TextArea txtDetalheTexto;

    private NoticiaDAO noticiaDAO;

    @FXML
    public void initialize() {
        this.noticiaDAO = new NoticiaDAO();

        configurarLista();
        configurarFiltroCategoria();
        atualizarEstadoSessao();
        limparDetalhe();
        carregarNoticias();

        listNoticias.getSelectionModel().selectedItemProperty().addListener((obs, antiga, nova) -> {
            mostrarDetalhe(nova);
        });
    }

    private void configurarLista() {
        listNoticias.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Noticia item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    String data = item.getDataPublicacao() != null ? item.getDataPublicacao().toString() : "Sem data";
                    setText(item.getTitulo() + " (" + data + ")");
                }
            }
        });
    }

    private void configurarFiltroCategoria() {
        cbFiltroCategoria.setItems(FXCollections.observableArrayList(CategoriaEnum.values()));
        cbFiltroCategoria.setPromptText("Todas as categorias");
    }

    private void atualizarEstadoSessao() {
        boolean logado = SessaoUsuario.estaLogado() && SessaoUsuario.getUsuarioLogado() != null;
        if (logado) {
            Usuario usuario = SessaoUsuario.getUsuarioLogado();
            String perfilDesc = usuario.getPerfilAcesso() != null ? usuario.getPerfilAcesso().getDescricao() : "";
            lblUsuarioLogado.setText(usuario.getNome() + (perfilDesc.isBlank() ? "" : " (" + perfilDesc + ")"));
            btnAcaoSessao.setText("Sair");
        } else {
            lblUsuarioLogado.setText("Visitante");
            btnAcaoSessao.setText("Entrar");
        }

        boolean podeGerenciar = usuarioPodeGerenciar();
        btnNovaNoticia.setVisible(podeGerenciar);
        btnNovaNoticia.setManaged(podeGerenciar);
    }

    @FXML
    public void acaoSessao() {
        if (SessaoUsuario.estaLogado() && SessaoUsuario.getUsuarioLogado() != null) {
            SessaoUsuario.encerrarSessao();
            atualizarEstadoSessao();
            mostrarDetalhe(listNoticias.getSelectionModel().getSelectedItem());
        } else {
            NavegadorView.irPara(btnAcaoSessao, "LoginView.fxml", "Login - Museu Treze de Maio");
        }
    }

    private boolean usuarioPodeGerenciar() {
        if (!SessaoUsuario.estaLogado() || SessaoUsuario.getUsuarioLogado() == null) {
            return false;
        }
        PerfilAcessoEnum perfil = SessaoUsuario.getUsuarioLogado().getPerfilAcesso();
        return perfil == PerfilAcessoEnum.ADMINISTRADOR || perfil == PerfilAcessoEnum.EDITOR;
    }

    private void carregarNoticias() {
        List<Noticia> noticias = noticiaDAO.getNoticia();
        listNoticias.setItems(FXCollections.observableArrayList(noticias));
    }

    @FXML
    public void buscarNoticias() {
        String termo = txtBusca.getText() != null ? txtBusca.getText().trim() : "";
        List<Noticia> resultado = termo.isEmpty()
                ? noticiaDAO.getNoticia()
                : noticiaDAO.getNoticiaTitulo(termo);

        CategoriaEnum categoriaFiltro = cbFiltroCategoria.getValue();
        if (categoriaFiltro != null) {
            resultado = resultado.stream()
                    .filter(n -> n.getCategoria() == categoriaFiltro.getCodigo())
                    .toList();
        }

        listNoticias.setItems(FXCollections.observableArrayList(resultado));
        limparDetalhe();
    }

    @FXML
    public void limparBusca() {
        txtBusca.clear();
        cbFiltroCategoria.setValue(null);
        carregarNoticias();
        limparDetalhe();
    }

    private void mostrarDetalhe(Noticia noticia) {
        if (noticia == null) {
            limparDetalhe();
            return;
        }

        lblDetalheTitulo.setText(noticia.getTitulo());

        String categoriaNome = CategoriaEnum.buscarPorCodigo(noticia.getCategoria()).getDescricao();
        String dataStr = noticia.getDataPublicacao() != null ? noticia.getDataPublicacao().toString() : "Sem data";
        String situacaoStr = noticia.getSituacao() != null ? noticia.getSituacao().getDescricao() : "";
        lblDetalheMeta.setText("Categoria: " + categoriaNome + " | Data: " + dataStr + " | Situação: " + situacaoStr);

        lblDetalheResumo.setText(noticia.getResumo());
        txtDetalheTexto.setText(noticia.getTexto());
        carregarImagemCapa(noticia.getImagemCapa());

        boolean mostrarAcoes = usuarioPodeGerenciar();
        boxAcoesNoticia.setVisible(mostrarAcoes);
        boxAcoesNoticia.setManaged(mostrarAcoes);
    }

    private void carregarImagemCapa(String caminho) {
        imgDetalheCapa.setImage(null);
        if (caminho == null || caminho.isBlank()) {
            return;
        }
        try {
            Path path = Paths.get(caminho);
            if (path.toFile().exists()) {
                String uri = path.isAbsolute() ? path.toUri().toString() : path.toFile().toURI().toString();
                imgDetalheCapa.setImage(new Image(uri));
            }
        } catch (Exception ignored) {
        }
    }

    private void limparDetalhe() {
        lblDetalheTitulo.setText("Selecione uma notícia na lista");
        lblDetalheMeta.setText("");
        lblDetalheResumo.setText("");
        txtDetalheTexto.clear();
        imgDetalheCapa.setImage(null);
        boxAcoesNoticia.setVisible(false);
        boxAcoesNoticia.setManaged(false);
    }

    @FXML
    public void abrirNovaNoticia() {
        FormNoticiaController.prepararEdicao(null);
        NavegadorView.irPara(listNoticias, "FormNoticiaView.fxml", "Nova Notícia - Museu Treze de Maio");
    }

    @FXML
    public void editarNoticiaSelecionada() {
        Noticia selecionada = listNoticias.getSelectionModel().getSelectedItem();
        if (selecionada == null || !usuarioPodeGerenciar()) {
            return;
        }
        FormNoticiaController.prepararEdicao(selecionada);
        NavegadorView.irPara(listNoticias, "FormNoticiaView.fxml", "Editar Notícia - Museu Treze de Maio");
    }

    @FXML
    public void excluirNoticiaSelecionada() {
        Noticia selecionada = listNoticias.getSelectionModel().getSelectedItem();
        if (selecionada == null || !usuarioPodeGerenciar()) {
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmar exclusão");
        alert.setHeaderText("Excluir notícia");
        alert.setContentText("Deseja excluir \"" + selecionada.getTitulo() + "\"?");

        if (alert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            noticiaDAO.excluir(selecionada.getId());
            carregarNoticias();
            limparDetalhe();
        }
    }
}