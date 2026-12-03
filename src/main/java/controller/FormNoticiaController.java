package controller;

import dao.NoticiaDAO;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.util.UUID;

import br.com.museutrezedemaio.modulonoticiasmuseu.NavegadorView;
import br.com.museutrezedemaio.modulonoticiasmuseu.SessaoUsuario;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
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

public class FormNoticiaController {

    private static final Path PASTA_UPLOADS = Paths.get("uploads", "noticias");

    @FXML private TextField txtTitulo;
    @FXML private TextField txtResumo;
    @FXML private ComboBox<CategoriaEnum> cbCategoria;
    @FXML private DatePicker dpDataPublicacao;
    @FXML private ComboBox<SituacaoEnum> cbSituacao;
    @FXML private TextField txtCaminhoImagem;
    @FXML private CheckBox chkDestaque;
    @FXML private ImageView imgPreview;
    @FXML private TextArea txtTexto;
    @FXML private Label lblContadorTitulo;
    @FXML private Label lblContadorResumo;
    @FXML private Label lblContadorTexto;
    @FXML private Label lblMensagem;

    private NoticiaDAO noticiaDAO;
    private File arquivoImagemSelecionado;

    @FXML
    public void initialize() {
        if (!SessaoUsuario.estaLogado() || !podeCriarNoticia()) {
            voltarFeed();
            return;
        }

        this.noticiaDAO = new NoticiaDAO();
        dpDataPublicacao.setValue(LocalDate.now());

        LimitesCampo.aplicarComContador(txtTitulo, lblContadorTitulo, LimitesCampo.TITULO_NOTICIA);
        LimitesCampo.aplicarComContador(txtResumo, lblContadorResumo, LimitesCampo.RESUMO_NOTICIA);
        LimitesCampo.aplicarComContador(txtTexto, lblContadorTexto, LimitesCampo.TEXTO_NOTICIA);

        cbCategoria.setItems(FXCollections.observableArrayList(CategoriaEnum.values()));
        cbCategoria.setValue(CategoriaEnum.EXPOSICAO);
        configurarComboCategoria();

        cbSituacao.setItems(FXCollections.observableArrayList(SituacaoEnum.values()));
        cbSituacao.setValue(SituacaoEnum.PUBLICADO);
        configurarComboSituacao();
    }

    private boolean podeCriarNoticia() {
        PerfilAcessoEnum perfil = SessaoUsuario.getUsuarioLogado().getPerfilAcesso();
        return perfil == PerfilAcessoEnum.ADMINISTRADOR || perfil == PerfilAcessoEnum.EDITOR;
    }

    private void configurarComboCategoria() {
        cbCategoria.setCellFactory(lv -> criarCelulaCategoria());
        cbCategoria.setButtonCell(criarCelulaCategoria());
    }

    private ListCell<CategoriaEnum> criarCelulaCategoria() {
        return new ListCell<>() {
            @Override
            protected void updateItem(CategoriaEnum item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getDescricao());
            }
        };
    }

    private void configurarComboSituacao() {
        cbSituacao.setCellFactory(lv -> criarCelulaSituacao());
        cbSituacao.setButtonCell(criarCelulaSituacao());
    }

    private ListCell<SituacaoEnum> criarCelulaSituacao() {
        return new ListCell<>() {
            @Override
            protected void updateItem(SituacaoEnum item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getDescricao());
            }
        };
    }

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

    private String salvarImagemNoDisco(File origem) throws IOException {
        Files.createDirectories(PASTA_UPLOADS);
        String nomeOriginal = origem.getName();
        String extensao = nomeOriginal.contains(".") ? nomeOriginal.substring(nomeOriginal.lastIndexOf('.')) : "";
        Path destino = PASTA_UPLOADS.resolve(UUID.randomUUID() + extensao);
        Files.copy(origem.toPath(), destino, StandardCopyOption.REPLACE_EXISTING);
        return destino.toString().replace('\\', '/');
    }

    @FXML
    public void salvarNoticia() {
        if (!SessaoUsuario.estaLogado() || !podeCriarNoticia()) {
            lblMensagem.setText("Sem permissão para criar notícias.");
            return;
        }

        String titulo = textoLimpo(txtTitulo);
        String resumo = textoLimpo(txtResumo);
        CategoriaEnum categoriaSelecionada = cbCategoria.getValue();
        String texto = textoLimpo(txtTexto);
        LocalDate dataPublicacao = dpDataPublicacao.getValue();
        SituacaoEnum situacao = cbSituacao.getValue();

        if (titulo.isEmpty() || resumo.isEmpty() || texto.isEmpty() || situacao == null || categoriaSelecionada == null) {
            lblMensagem.setText("Preencha título, resumo, categoria, texto e situação.");
            return;
        }

        int categoria = categoriaSelecionada.getCodigo();

        String caminhoParaBanco = null;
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

        Noticia novaNoticia = new Noticia(
                titulo,
                resumo,
                texto,
                caminhoParaBanco,
                categoria,
                SessaoUsuario.getUsuarioLogado().getId(),
                dataPublicacao,
                situacao,
                0
        );

        int idNoticiaGerado = noticiaDAO.inserirRetornandoId(novaNoticia);
        if (idNoticiaGerado <= 0) {
            lblMensagem.setText("Erro ao salvar a notícia no banco de dados.");
            return;
        }

        voltarFeed();
    }

    private String textoLimpo(TextInputControl campo) {
        return campo.getText() != null ? campo.getText().trim() : "";
    }

    @FXML
    public void voltarFeed() {
        NavegadorView.irPara(txtTitulo, "FeedView.fxml", "Feed de Notícias - Museu Treze de Maio");
    }
}