package br.com.museutrezedemaio.modulonoticiasmuseu;

import dao.NoticiaDAO;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import model.Noticia;

public class FeedController {

    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @FXML private TextField txtBusca;
    @FXML private Button btnNovaNoticia;
    @FXML private Button btnLogin;
    @FXML private ListView<Noticia> listNoticias;
    @FXML private Label lblStatus;
    @FXML private Label lblTituloDetalhe;
    @FXML private Label lblMetaDetalhe;
    @FXML private Label lblResumoDetalhe;
    @FXML private TextArea txtTextoDetalhe;

    private NoticiaDAO noticiaDAO;
    private final ObservableList<Noticia> noticiasObs = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        this.noticiaDAO = new NoticiaDAO();
        listNoticias.setItems(noticiasObs);
        atualizarEstadoSessao();

        listNoticias.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Noticia item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    String dataStr = item.getDataPublicacao() != null
                            ? item.getDataPublicacao().format(FORMATO_DATA)
                            : "Sem data";
                    String situacaoStr = item.getSituacao() != null
                            ? item.getSituacao().getDescricao()
                            : "";
                    setText(item.getTitulo() + "\n" + dataStr + (situacaoStr.isEmpty() ? "" : " • " + situacaoStr));
                }
            }
        });

        listNoticias.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, novaSelecionada) -> {
            exibirDetalhe(novaSelecionada);
        });

        carregarTodasNoticias();
    }

    public void carregarTodasNoticias() {
        List<Noticia> lista = noticiaDAO.getNoticia();
        atualizarLista(lista, "Nenhuma notícia encontrada.");
    }

    @FXML
    public void buscarNoticias() {
        String termo = txtBusca.getText() != null ? txtBusca.getText().trim() : "";
        if (termo.isEmpty()) {
            carregarTodasNoticias();
            return;
        }
        List<Noticia> filtradas = noticiaDAO.getNoticiaTitulo(termo);
        atualizarLista(filtradas, "Nenhuma notícia encontrada para \"" + termo + "\".");
    }

    @FXML
    public void limparBusca() {
        txtBusca.clear();
        carregarTodasNoticias();
    }

    private void atualizarLista(List<Noticia> lista, String msgVazia) {
        noticiasObs.clear();
        if (lista == null) {
            lblStatus.setText("Erro ao carregar notícias do banco.");
            exibirDetalhe(null);
            return;
        }
        noticiasObs.addAll(lista);
        lblStatus.setText("Total: " + noticiasObs.size());

        if (!noticiasObs.isEmpty()) {
            listNoticias.getSelectionModel().selectFirst();
        } else {
            exibirDetalhe(null);
            lblStatus.setText(msgVazia);
        }
    }

    private void exibirDetalhe(Noticia n) {
        if (n == null) {
            lblTituloDetalhe.setText("Selecione uma notícia");
            lblMetaDetalhe.setText("");
            lblResumoDetalhe.setText("");
            txtTextoDetalhe.clear();
            return;
        }
        lblTituloDetalhe.setText(n.getTitulo());

        String dataStr = n.getDataPublicacao() != null
                ? n.getDataPublicacao().format(FORMATO_DATA)
                : "Sem data";
        String sitStr = n.getSituacao() != null ? n.getSituacao().getDescricao() : "N/A";
        lblMetaDetalhe.setText("Publicado em: " + dataStr + " | Situação: " + sitStr + " | Autor ID: " + n.getIdAutor());

        lblResumoDetalhe.setText(n.getResumo() != null ? n.getResumo() : "");
        txtTextoDetalhe.setText(n.getTexto() != null ? n.getTexto() : "");
    }

    @FXML
    public void abrirNovaNoticia() {
        navegarPara("FormNoticiaView.fxml", "Nova Notícia - Museu Treze de Maio");
    }

    private void navegarPara(String fxml, String tituloJanela) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxml));
            Scene scene = new Scene(loader.load());
            Stage stage = (Stage) listNoticias.getScene().getWindow();
            stage.setTitle(tituloJanela);
            stage.setScene(scene);
        } catch (IOException e) {
            lblStatus.setText("Tela " + fxml + " ainda não criada.");
        }
    }

    private void atualizarEstadoSessao() {
        boolean logado = SessaoUsuario.estaLogado();
        btnNovaNoticia.setVisible(logado);
        btnNovaNoticia.setManaged(logado);

        if (logado) {
            btnLogin.setText("Sair (" + SessaoUsuario.getUsuarioLogado().getNome() + ")");
        } else {
            btnLogin.setText("Login");
        }
    }

    @FXML
    public void abrirLogin() {
        if (SessaoUsuario.estaLogado()) {
            SessaoUsuario.encerrarSessao();
            atualizarEstadoSessao();
            lblStatus.setText("Sessão encerrada.");
            return;
        }
        navegarPara("LoginView.fxml", "Login - Museu Treze de Maio");
    }
}