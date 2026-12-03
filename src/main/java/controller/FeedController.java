package controller;

import dao.NoticiaDAO;
import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.format.DateTimeFormatter;
import java.util.List;

import br.com.museutrezedemaio.modulonoticiasmuseu.NavegadorView;
import br.com.museutrezedemaio.modulonoticiasmuseu.SessaoUsuario;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import model.Noticia;
import model.PerfilAcessoEnum;
import model.SituacaoEnum;

public class FeedController {

    @FXML private TextField txtBusca;
    @FXML private Button btnNovaNoticia;
    @FXML private Button btnUsuarios;
    @FXML private Button btnMeuPerfil;
    @FXML private Button btnLogin;
    @FXML private ListView<Noticia> listNoticias;
    @FXML private Label lblTituloDetalhe;
    @FXML private Label lblMetaDetalhe;
    @FXML private Label lblResumoDetalhe;
    @FXML private ImageView imgCapaDetalhe;
    @FXML private TextArea txtTextoDetalhe;

    private NoticiaDAO noticiaDAO;
    private final ObservableList<Noticia> noticiasObs = FXCollections.observableArrayList();
    private static final DateTimeFormatter FORMATADOR_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @FXML
    public void initialize() {
        this.noticiaDAO = new NoticiaDAO();

        listNoticias.setItems(noticiasObs);
        listNoticias.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Noticia item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    String dataStr = item.getDataPublicacao() != null
                            ? item.getDataPublicacao().format(FORMATADOR_DATA)
                            : "Sem data";
                    String situacaoStr = item.getSituacao() != null
                            ? item.getSituacao().getDescricao()
                            : "";
                    setText(item.getTitulo() + "\n" + dataStr + "  •  " + situacaoStr);
                }
            }
        });

        listNoticias.getSelectionModel().selectedItemProperty().addListener((obs, antiga, nova) -> mostrarDetalhes(nova));

        atualizarEstadoSessao();
        carregarTodasNoticias();
    }

    private void atualizarEstadoSessao() {
        boolean logado = SessaoUsuario.estaLogado();

        if (!logado) {
            configurarVisibilidade(btnNovaNoticia, false);
            configurarVisibilidade(btnUsuarios, false);
            configurarVisibilidade(btnMeuPerfil, false);
            btnLogin.setText("Login");
            return;
        }

        PerfilAcessoEnum perfil = SessaoUsuario.getUsuarioLogado().getPerfilAcesso();
        String nome = SessaoUsuario.getUsuarioLogado().getNome();

        boolean podeCriar = perfil == PerfilAcessoEnum.ADMINISTRADOR || perfil == PerfilAcessoEnum.EDITOR;
        boolean isAdmin = perfil == PerfilAcessoEnum.ADMINISTRADOR;

        configurarVisibilidade(btnNovaNoticia, podeCriar);
        configurarVisibilidade(btnUsuarios, isAdmin);
        configurarVisibilidade(btnMeuPerfil, true);
        btnLogin.setText("Logout (" + nome + ")");
    }

    private void configurarVisibilidade(Button botao, boolean visivel) {
        if (botao != null) {
            botao.setVisible(visivel);
            botao.setManaged(visivel);
        }
    }

    private List<Noticia> filtrarApenasPublicadas(List<Noticia> lista) {
        if (lista == null) {
            return List.of();
        }
        return lista.stream()
                .filter(n -> n != null && n.getSituacao() == SituacaoEnum.PUBLICADO)
                .toList();
    }

    private void carregarTodasNoticias() {
        List<Noticia> publicadas = filtrarApenasPublicadas(noticiaDAO.getNoticia());
        noticiasObs.setAll(publicadas);
        if (!publicadas.isEmpty()) {
            listNoticias.getSelectionModel().selectFirst();
        } else {
            mostrarDetalhes(null);
        }
    }

    @FXML
    public void buscarNoticias() {
        String termo = txtBusca.getText() != null ? txtBusca.getText().trim() : "";
        if (termo.isEmpty()) {
            carregarTodasNoticias();
            return;
        }
        List<Noticia> filtradas = filtrarApenasPublicadas(noticiaDAO.getNoticiaTitulo(termo));
        noticiasObs.setAll(filtradas);
        if (!filtradas.isEmpty()) {
            listNoticias.getSelectionModel().selectFirst();
        } else {
            mostrarDetalhes(null);
        }
    }

    @FXML
    public void limparBusca() {
        txtBusca.clear();
        carregarTodasNoticias();
    }

    private void mostrarDetalhes(Noticia noticia) {
        if (noticia == null) {
            lblTituloDetalhe.setText("Nenhuma notícia selecionada");
            lblMetaDetalhe.setText("");
            lblResumoDetalhe.setText("");
            txtTextoDetalhe.clear();
            exibirImagemCapa(null);
            return;
        }

        lblTituloDetalhe.setText(noticia.getTitulo());
        String dataStr = noticia.getDataPublicacao() != null
                ? noticia.getDataPublicacao().format(FORMATADOR_DATA)
                : "Sem data";
        String situacaoStr = noticia.getSituacao() != null
                ? noticia.getSituacao().getDescricao()
                : "";

        lblMetaDetalhe.setText("Publicado em " + dataStr + "  •  " + situacaoStr + "  •  Autor #" + noticia.getIdAutor());
        lblResumoDetalhe.setText(noticia.getResumo());
        txtTextoDetalhe.setText(noticia.getTexto());
        exibirImagemCapa(noticia.getImagemCapa());
    }

    private void exibirImagemCapa(String caminho) {
        if (imgCapaDetalhe == null) {
            return;
        }

        if (caminho == null || caminho.isBlank()) {
            ocultarImagem();
            return;
        }

        String valor = caminho.trim();

        try {
            String uri;
            if (valor.startsWith("http://") || valor.startsWith("https://") || valor.startsWith("file:")) {
                uri = valor;
            } else {
                Path path = Paths.get(valor);
                if (!path.isAbsolute()) {
                    // Se o caminho for relativo, tenta resolver a partir do diretório atual ou classpath
                    var resourceUrl = getClass().getResource(valor.startsWith("/") ? valor : "/" + valor);
                    if (resourceUrl != null) {
                        uri = resourceUrl.toExternalForm();
                    } else {
                        File arquivoRelativo = path.toFile();
                        if (!arquivoRelativo.exists()) {
                            System.out.println("Imagem de capa não encontrada: " + valor);
                            ocultarImagem();
                            return;
                        }
                        uri = arquivoRelativo.toURI().toString();
                    }
                } else {
                    File arquivoAbsoluto = path.toFile();
                    if (!arquivoAbsoluto.exists()) {
                        System.out.println("Imagem de capa não encontrada no disco: " + valor);
                        ocultarImagem();
                        return;
                    }
                    uri = arquivoAbsoluto.toURI().toString();
                }
            }

            Image imagem = new Image(uri, true);
            imagem.errorProperty().addListener((obs, erroAntigo, temErro) -> {
                if (Boolean.TRUE.equals(temErro)) {
                    System.out.println("Falha ao decodificar imagem (" + uri + "): " +
                            (imagem.getException() != null ? imagem.getException().getMessage() : "erro desconhecido"));
                    ocultarImagem();
                }
            });

            imgCapaDetalhe.setImage(imagem);
            imgCapaDetalhe.setVisible(true);
            imgCapaDetalhe.setManaged(true);
        } catch (Exception e) {
            System.out.println("Erro ao carregar imagem de capa (" + valor + "): " + e.getMessage());
            ocultarImagem();
        }
    }

    private void ocultarImagem() {
        imgCapaDetalhe.setImage(null);
        imgCapaDetalhe.setVisible(false);
        imgCapaDetalhe.setManaged(false);
    }

    @FXML
    public void alternarSessao() {
        if (SessaoUsuario.estaLogado()) {
            SessaoUsuario.encerrarSessao();
            atualizarEstadoSessao();
        } else {
            NavegadorView.irPara(btnLogin, "LoginView.fxml", "Login - Museu Treze de Maio");
        }
    }

    @FXML
    public void abrirNovaNoticia() {
        NavegadorView.irPara(btnNovaNoticia, "FormNoticiaView.fxml", "Nova Notícia - Museu Treze de Maio");
    }

    @FXML
    public void abrirUsuarios() {
        NavegadorView.irPara(btnUsuarios, "UsuariosView.fxml", "Gerenciar Usuários - Museu Treze de Maio");
    }

    @FXML
    public void abrirMeuPerfil() {
        NavegadorView.irPara(btnMeuPerfil, "PerfilView.fxml", "Meu Perfil - Museu Treze de Maio");
    }
}