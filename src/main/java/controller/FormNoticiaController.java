package controller;

import br.com.museutrezedemaio.modulonoticiasmuseu.NavegadorView;
import br.com.museutrezedemaio.modulonoticiasmuseu.SessaoUsuario;
import dao.NoticiaDAO;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.util.UUID;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputControl;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import model.CategoriaEnum;
import model.Noticia;
import model.PerfilAcessoEnum;
import model.SituacaoEnum;
import util.LimitesCampo;

/*
- Controller do formulário de criação, edição e exclusão de notícias. Ele valida a
- permissão do usuário logado, exibe uma tabela com todas as notícias (incluindo
- rascunhos) para seleção, alteração de situação e exclusão, configura limites e
- contadores de caracteres, permite escolher a imagem de capa e persiste os dados.
 */
public class FormNoticiaController {

    private static final Path PASTA_UPLOADS = Paths.get("uploads", "noticias");
    private static Noticia noticiaParaEditar;

    @FXML private Label lblTituloTela;
    @FXML private TextField txtTitulo;
    @FXML private TextField txtResumo;
    @FXML private ComboBox<CategoriaEnum> cbCategoria;
    @FXML private DatePicker dpDataPublicacao;
    @FXML private ComboBox<SituacaoEnum> cbSituacao;
    @FXML private CheckBox chkDestaque;
    @FXML private TextField txtCaminhoImagem;
    @FXML private ImageView imgPreview;
    @FXML private TextArea txtTexto;
    @FXML private Label lblContadorTitulo;
    @FXML private Label lblContadorResumo;
    @FXML private Label lblContadorTexto;
    @FXML private Label lblMensagem;

    @FXML private TableView<Noticia> tblNoticias;
    @FXML private TableColumn<Noticia, String> colTitulo;
    @FXML private TableColumn<Noticia, String> colSituacao;
    @FXML private TableColumn<Noticia, String> colCategoria;
    @FXML private TableColumn<Noticia, String> colData;
    @FXML private Button btnExcluirNoticia;

    private NoticiaDAO noticiaDAO;
    private File arquivoImagemSelecionado;
    private Noticia noticiaEmEdicao;
    private boolean sincronizandoTabela;

    // Guarda temporariamente a notícia escolhida para edição antes de abrir o formulário
    public static void prepararEdicao(Noticia noticia) {
        noticiaParaEditar = noticia;
    }

    // Verifica permissão, configura campos, combos e tabela, e preenche modo edição ou novo cadastro
    @FXML
    public void initialize() {
        // Bloqueia acesso direto ao formulário se não houver usuário autorizado na sessão
        if (!SessaoUsuario.estaLogado() || SessaoUsuario.getUsuarioLogado() == null || !podeGerenciarNoticia()) {
            noticiaParaEditar = null;
            Platform.runLater(this::voltarFeed);
            return;
        }

        this.noticiaDAO = new NoticiaDAO();
        this.noticiaEmEdicao = noticiaParaEditar;
        noticiaParaEditar = null;

        // Aplica limites de tamanho e contadores visuais aos campos de texto
        LimitesCampo.aplicarComContador(txtTitulo, lblContadorTitulo, LimitesCampo.TITULO_NOTICIA);
        LimitesCampo.aplicarComContador(txtResumo, lblContadorResumo, LimitesCampo.RESUMO_NOTICIA);
        LimitesCampo.aplicarComContador(txtTexto, lblContadorTexto, LimitesCampo.TEXTO_NOTICIA);

        // Popula os combos de categoria e situação e ajusta a renderização das opções
        cbCategoria.setItems(FXCollections.observableArrayList(CategoriaEnum.values()));
        configurarComboCategoria();

        cbSituacao.setItems(FXCollections.observableArrayList(SituacaoEnum.values()));
        configurarComboSituacao();

        configurarTabelaNoticias();
        carregarTabelaNoticias();

        // Carrega os dados da notícia em edição ou define valores padrão para uma nova notícia
        if (noticiaEmEdicao != null) {
            preencherFormularioEdicao(noticiaEmEdicao);
            selecionarNoticiaNaTabela(noticiaEmEdicao);
        } else {
            prepararNovoCadastro();
        }
    }

    // Configura as colunas e o listener de seleção da tabela de notícias (incluindo rascunhos)
    private void configurarTabelaNoticias() {
        if (tblNoticias == null) {
            return;
        }

        if (colTitulo != null) {
            colTitulo.setCellValueFactory(cell ->
                    new SimpleStringProperty(cell.getValue().getTitulo() != null ? cell.getValue().getTitulo() : ""));
        }

        if (colSituacao != null) {
            colSituacao.setCellValueFactory(cell -> {
                SituacaoEnum sit = cell.getValue().getSituacao();
                return new SimpleStringProperty(sit != null ? sit.getDescricao() : "");
            });
        }

        if (colCategoria != null) {
            colCategoria.setCellValueFactory(cell -> {
                CategoriaEnum cat = CategoriaEnum.buscarPorCodigo(cell.getValue().getCategoria());
                return new SimpleStringProperty(cat != null ? cat.getDescricao() : "");
            });
        }

        if (colData != null) {
            colData.setCellValueFactory(cell -> {
                LocalDate data = cell.getValue().getDataPublicacao();
                return new SimpleStringProperty(data != null ? data.toString() : "Sem data");
            });
        }

        tblNoticias.getSelectionModel().selectedItemProperty().addListener((obs, antiga, selecionada) -> {
            atualizarEstadoBotaoExcluir(selecionada != null);
            if (sincronizandoTabela || selecionada == null) {
                return;
            }
            this.noticiaEmEdicao = selecionada;
            this.arquivoImagemSelecionado = null;
            if (lblMensagem != null) {
                lblMensagem.setText("");
            }
            preencherFormularioEdicao(selecionada);
        });
    }

    // Habilita ou desabilita o botão de exclusão conforme haja linha selecionada na tabela
    private void atualizarEstadoBotaoExcluir(boolean temSelecao) {
        if (btnExcluirNoticia != null) {
            btnExcluirNoticia.setDisable(!temSelecao);
        }
    }

    // Recarrega todas as notícias (rascunhos, publicadas e arquivadas) na TableView
    private void carregarTabelaNoticias() {
        if (tblNoticias == null || noticiaDAO == null) {
            return;
        }
        sincronizandoTabela = true;
        try {
            tblNoticias.setItems(FXCollections.observableArrayList(noticiaDAO.getTodasNoticias()));
            atualizarEstadoBotaoExcluir(false);
        } finally {
            sincronizandoTabela = false;
        }
    }

    // Seleciona na tabela a notícia correspondente ao ID informado, se ela estiver listada
    private void selecionarNoticiaNaTabela(Noticia alvo) {
        if (tblNoticias == null || alvo == null) {
            return;
        }
        sincronizandoTabela = true;
        try {
            for (Noticia n : tblNoticias.getItems()) {
                if (n.getId() == alvo.getId()) {
                    tblNoticias.getSelectionModel().select(n);
                    atualizarEstadoBotaoExcluir(true);
                    break;
                }
            }
        } finally {
            sincronizandoTabela = false;
        }
    }

    // Limpa os campos e restaura o formulário para cadastrar uma notícia nova
    @FXML
    public void prepararNovoCadastro() {
        this.noticiaEmEdicao = null;
        this.arquivoImagemSelecionado = null;

        if (tblNoticias != null) {
            sincronizandoTabela = true;
            try {
                tblNoticias.getSelectionModel().clearSelection();
                atualizarEstadoBotaoExcluir(false);
            } finally {
                sincronizandoTabela = false;
            }
        }

        lblTituloTela.setText("Nova Notícia - Museu Treze de Maio");
        txtTitulo.clear();
        txtResumo.clear();
        txtTexto.clear();
        txtCaminhoImagem.clear();
        imgPreview.setImage(null);
        dpDataPublicacao.setValue(LocalDate.now());
        cbCategoria.setValue(CategoriaEnum.EXPOSICAO);
        cbSituacao.setValue(SituacaoEnum.RASCUNHO);
        if (chkDestaque != null) {
            chkDestaque.setSelected(false);
        }
        if (lblMensagem != null) {
            lblMensagem.setText("");
        }
    }

    // Exclui a notícia selecionada na tabela mediante confirmação e atualiza o formulário
    @FXML
    public void excluirNoticiaSelecionada() {
        if (!SessaoUsuario.estaLogado() || SessaoUsuario.getUsuarioLogado() == null || !podeGerenciarNoticia()) {
            lblMensagem.setText("Sem permissão para excluir notícias.");
            return;
        }

        Noticia selecionada = tblNoticias != null ? tblNoticias.getSelectionModel().getSelectedItem() : null;
        if (selecionada == null) {
            lblMensagem.setText("Selecione uma notícia na tabela para excluir.");
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmar exclusão");
        alert.setHeaderText("Excluir notícia");
        alert.setContentText("Deseja excluir \"" + selecionada.getTitulo() + "\"?");

        if (alert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            noticiaDAO.excluir(selecionada.getId());
            carregarTabelaNoticias();
            prepararNovoCadastro();
            lblMensagem.setStyle("-fx-text-fill: #15803d; -fx-font-weight: bold;");
            lblMensagem.setText("Notícia excluída com sucesso.");
        }
    }

    // Preenche os campos da tela com os valores atuais da notícia selecionada para edição
    private void preencherFormularioEdicao(Noticia noticia) {
        lblTituloTela.setText("Editar Notícia (#" + noticia.getId() + ") - Museu Treze de Maio");
        txtTitulo.setText(noticia.getTitulo());
        txtResumo.setText(noticia.getResumo());
        cbCategoria.setValue(CategoriaEnum.buscarPorCodigo(noticia.getCategoria()));
        dpDataPublicacao.setValue(noticia.getDataPublicacao() != null ? noticia.getDataPublicacao() : LocalDate.now());
        cbSituacao.setValue(noticia.getSituacao() != null ? noticia.getSituacao() : SituacaoEnum.RASCUNHO);
        if (chkDestaque != null) {
            chkDestaque.setSelected(noticia.isDestaque());
        }
        txtTexto.setText(noticia.getTexto());

        // Exibe o caminho e a prévia da capa já cadastrada, se existir
        imgPreview.setImage(null);
        txtCaminhoImagem.clear();
        if (noticia.getImagemCapa() != null && !noticia.getImagemCapa().isBlank()) {
            txtCaminhoImagem.setText(noticia.getImagemCapa());
            carregarPreviewExistente(noticia.getImagemCapa());
        }
    }

    // Carrega na prévia uma imagem já salva anteriormente no caminho informado
    private void carregarPreviewExistente(String caminho) {
        try {
            Path path = Paths.get(caminho);
            String uri = path.isAbsolute() ? path.toUri().toString() : path.toFile().toURI().toString();
            if (path.toFile().exists()) {
                imgPreview.setImage(new Image(uri));
            }
        } catch (Exception ignored) {
        }
    }

    // Confirma se o usuário logado possui perfil de administrador ou editor
    private boolean podeGerenciarNoticia() {
        if (SessaoUsuario.getUsuarioLogado() == null) {
            return false;
        }
        PerfilAcessoEnum perfil = SessaoUsuario.getUsuarioLogado().getPerfilAcesso();
        return perfil == PerfilAcessoEnum.ADMINISTRADOR || perfil == PerfilAcessoEnum.EDITOR;
    }

    // Configura a exibição da descrição das categorias tanto na lista suspensa quanto no item selecionado
    private void configurarComboCategoria() {
        cbCategoria.setCellFactory(lv -> criarCelulaCategoria());
        cbCategoria.setButtonCell(criarCelulaCategoria());
    }

    // Cria uma célula de ListView para exibir a descrição legível de CategoriaEnum
    private ListCell<CategoriaEnum> criarCelulaCategoria() {
        return new ListCell<>() {
            @Override
            protected void updateItem(CategoriaEnum item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getDescricao());
            }
        };
    }

    // Configura a exibição da descrição das situações tanto na lista suspensa quanto no item selecionado
    private void configurarComboSituacao() {
        cbSituacao.setCellFactory(lv -> criarCelulaSituacao());
        cbSituacao.setButtonCell(criarCelulaSituacao());
    }

    // Cria uma célula de ListView para exibir a descrição legível de SituacaoEnum
    private ListCell<SituacaoEnum> criarCelulaSituacao() {
        return new ListCell<>() {
            @Override
            protected void updateItem(SituacaoEnum item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getDescricao());
            }
        };
    }

    // Abre o seletor de arquivos de imagem, guarda o arquivo escolhido e atualiza a prévia
    @FXML
    public void escolherImagem() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Selecionar Imagem da Notícia");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Imagens (*.png, *.jpg, *.jpeg, *.webp)", "*.png", "*.jpg", "*.jpeg", "*.webp")
        );

        Stage stage = (Stage) txtTitulo.getScene().getWindow();
        File arquivo = fileChooser.showOpenDialog(stage);

        if (arquivo != null) {
            this.arquivoImagemSelecionado = arquivo;
            txtCaminhoImagem.setText(arquivo.getAbsolutePath());
            imgPreview.setImage(new Image(arquivo.toURI().toString()));
            lblMensagem.setText("");
        }
    }

    // Copia a imagem escolhida para a pasta de uploads com nome único (UUID) e retorna o caminho
    private String salvarImagemNoDisco(File origem) throws IOException {
        Files.createDirectories(PASTA_UPLOADS);
        String nomeOriginal = origem.getName();
        String extensao = nomeOriginal.contains(".") ? nomeOriginal.substring(nomeOriginal.lastIndexOf('.')) : "";
        Path destino = PASTA_UPLOADS.resolve(UUID.randomUUID() + extensao);
        Files.copy(origem.toPath(), destino, StandardCopyOption.REPLACE_EXISTING);
        return destino.toString().replace('\\', '/');
    }

    // Valida os campos obrigatórios, salva a imagem se houver nova seleção e insere ou atualiza a notícia
    @FXML
    public void salvarNoticia() {
        lblMensagem.setStyle("-fx-text-fill: #dc2626; -fx-font-weight: bold;");

        // Garante que a permissão ainda é válida no momento de salvar
        if (!SessaoUsuario.estaLogado() || SessaoUsuario.getUsuarioLogado() == null || !podeGerenciarNoticia()) {
            lblMensagem.setText("Sem permissão para salvar notícias.");
            return;
        }

        String titulo = textoLimpo(txtTitulo);
        String resumo = textoLimpo(txtResumo);
        CategoriaEnum categoriaSelecionada = cbCategoria.getValue();
        String texto = textoLimpo(txtTexto);
        LocalDate dataPublicacao = dpDataPublicacao.getValue();
        SituacaoEnum situacao = cbSituacao.getValue();
        boolean destaque = chkDestaque != null && chkDestaque.isSelected();

        // Impede salvar se algum campo obrigatório estiver vazio ou sem seleção
        if (titulo.isEmpty() || resumo.isEmpty() || texto.isEmpty() || situacao == null || categoriaSelecionada == null) {
            lblMensagem.setText("Preencha título, resumo, categoria, texto e situação.");
            return;
        }

        // Mantém a imagem anterior na edição, ou copia a nova imagem selecionada para o disco
        String caminhoParaBanco = noticiaEmEdicao != null ? noticiaEmEdicao.getImagemCapa() : null;
        if (arquivoImagemSelecionado != null) {
            try {
                caminhoParaBanco = salvarImagemNoDisco(arquivoImagemSelecionado);
                if (caminhoParaBanco.length() > LimitesCampo.CAMINHO_ARQUIVO) {
                    lblMensagem.setText("Caminho do arquivo excede 255 caracteres.");
                    return;
                }
            } catch (IOException e) {
                lblMensagem.setText("Erro ao copiar a imagem selecionada: " + e.getMessage());
                return;
            }
        }

        int categoria = categoriaSelecionada.getCodigo();
        int idAutor = noticiaEmEdicao != null ? noticiaEmEdicao.getIdAutor() : SessaoUsuario.getUsuarioLogado().getId();

        // Atualiza o registro existente ou cria uma nova notícia no banco via DAO
        if (noticiaEmEdicao != null) {
            noticiaEmEdicao.setTitulo(titulo);
            noticiaEmEdicao.setResumo(resumo);
            noticiaEmEdicao.setTexto(texto);
            noticiaEmEdicao.setImagemCapa(caminhoParaBanco);
            noticiaEmEdicao.setCategoria(categoria);
            noticiaEmEdicao.setIdAutor(idAutor);
            noticiaEmEdicao.setDataPublicacao(dataPublicacao);
            noticiaEmEdicao.setSituacao(situacao);
            noticiaEmEdicao.setDestaque(destaque);

            noticiaDAO.atualizar(noticiaEmEdicao);
        } else {
            Noticia novaNoticia = new Noticia(
                    titulo,
                    resumo,
                    texto,
                    caminhoParaBanco,
                    categoria,
                    idAutor,
                    dataPublicacao,
                    situacao,
                    destaque
            );
            noticiaDAO.inserir(novaNoticia);
        }

        voltarFeed();
    }

    // Retorna o texto de um campo de entrada sem espaços nas extremidades (ou vazio se for null)
    private String textoLimpo(TextInputControl campo) {
        return campo.getText() != null ? campo.getText().trim() : "";
    }

    // Navega de volta para a tela principal do feed caso a cena esteja disponível
    @FXML
    public void voltarFeed() {
        if (txtTitulo != null && txtTitulo.getScene() != null) {
            NavegadorView.irPara(txtTitulo, "FeedView.fxml", "Feed de Notícias - Museu Treze de Maio");
        }
    }
}