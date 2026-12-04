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

/*
 * Controller da tela principal do feed de notícias. Ele coordena a listagem,
 * a filtragem por título e categoria, a exibição completa da notícia selecionada
 * (com imagem de capa quando disponível), o controle de sessão do usuário e
 * as ações de criar, editar ou excluir notícias para perfis autorizados.
 */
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

    // Inicializa o DAO, prepara os componentes da tela, carrega o feed e escuta seleções na lista
    @FXML
    public void initialize() {
        this.noticiaDAO = new NoticiaDAO();

        configurarLista();
        configurarFiltroCategoria();
        atualizarEstadoSessao();
        limparDetalhe();
        carregarNoticias();

        // Atualiza o painel de detalhes sempre que o usuário escolhe outra notícia na lista
        listNoticias.getSelectionModel().selectedItemProperty().addListener((obs, antiga, nova) -> {
            mostrarDetalhe(nova);
        });
    }

    // Define como cada item Noticia aparece na ListView (título e data de publicação)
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

    // Preenche o ComboBox de categorias com os valores do enum e define o texto placeholder
    private void configurarFiltroCategoria() {
        cbFiltroCategoria.setItems(FXCollections.observableArrayList(CategoriaEnum.values()));
        cbFiltroCategoria.setPromptText("Todas as categorias");
    }

    // Ajusta rótulos, botão de login/logout e visibilidade de criação conforme a sessão ativa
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

    // Encerra a sessão se estiver logado ou navega para a tela de login caso seja visitante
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

    // Verifica se o usuário logado tem perfil de administrador ou editor para gerenciar notícias
    private boolean usuarioPodeGerenciar() {
        if (!SessaoUsuario.estaLogado() || SessaoUsuario.getUsuarioLogado() == null) {
            return false;
        }
        PerfilAcessoEnum perfil = SessaoUsuario.getUsuarioLogado().getPerfilAcesso();
        return perfil == PerfilAcessoEnum.ADMINISTRADOR || perfil == PerfilAcessoEnum.EDITOR;
    }

    // Busca todas as notícias disponíveis no DAO e atualiza a lista visual
    private void carregarNoticias() {
        List<Noticia> noticias = noticiaDAO.getNoticia();
        listNoticias.setItems(FXCollections.observableArrayList(noticias));
    }

    // Filtra as notícias por termo de busca e categoria selecionada, limpando os detalhes em seguida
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

    // Limpa os campos de filtro, recarrega todas as notícias e esvazia o painel de detalhes
    @FXML
    public void limparBusca() {
        txtBusca.clear();
        cbFiltroCategoria.setValue(null);
        carregarNoticias();
        limparDetalhe();
    }

    // Exibe título, metadados, resumo, texto completo, capa e botões de ação da notícia escolhida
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

    // Carrega a imagem de capa a partir de um caminho de arquivo local se ele existir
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

    // Restaura o painel lateral/inferior de detalhes para o estado vazio inicial
    private void limparDetalhe() {
        lblDetalheTitulo.setText("Selecione uma notícia na lista");
        lblDetalheMeta.setText("");
        lblDetalheResumo.setText("");
        txtDetalheTexto.clear();
        imgDetalheCapa.setImage(null);
        boxAcoesNoticia.setVisible(false);
        boxAcoesNoticia.setManaged(false);
    }

    // Prepara o formulário para criação de nova notícia e navega para FormNoticiaView.fxml
    @FXML
    public void abrirNovaNoticia() {
        FormNoticiaController.prepararEdicao(null);
        NavegadorView.irPara(listNoticias, "FormNoticiaView.fxml", "Nova Notícia - Museu Treze de Maio");
    }

    // Envia a notícia selecionada para edição caso o usuário tenha permissão de gerenciamento
    @FXML
    public void editarNoticiaSelecionada() {
        Noticia selecionada = listNoticias.getSelectionModel().getSelectedItem();
        if (selecionada == null || !usuarioPodeGerenciar()) {
            return;
        }
        FormNoticiaController.prepararEdicao(selecionada);
        NavegadorView.irPara(listNoticias, "FormNoticiaView.fxml", "Editar Notícia - Museu Treze de Maio");
    }

    // Pede confirmação ao usuário e, se aprovado, exclui a notícia selecionada e atualiza a tela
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