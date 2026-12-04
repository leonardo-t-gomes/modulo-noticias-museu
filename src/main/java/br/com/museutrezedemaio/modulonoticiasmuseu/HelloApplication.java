package br.com.museutrezedemaio.modulonoticiasmuseu;

import java.net.URL;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import util.SeedBanco;

/*
 * Esta classe inicia a aplicação JavaFX e prepara o ambiente antes de mostrar
 * a tela principal. Primeiro ela dispara a carga inicial de dados padrão via
 * SeedBanco, depois localiza e carrega o FeedView.fxml e, por fim, monta a cena
 * e exibe a janela do sistema.
 */
public class HelloApplication extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        // Roda a carga inicial de dados antes de montar a interface
        inicializarDadosIniciais();

        // Procura o FXML pela raiz do classpath e, se não achar, no pacote atual
        URL fxmlUrl = HelloApplication.class.getResource("/view/FeedView.fxml");
        if (fxmlUrl == null) {
            fxmlUrl = HelloApplication.class.getResource("FeedView.fxml");
        }
        if (fxmlUrl == null) {
            throw new IllegalStateException("FeedView.fxml não encontrado no classpath.");
        }

        // Carrega o layout FXML, cria a cena e abre a janela principal
        FXMLLoader fxmlLoader = new FXMLLoader(fxmlUrl);
        Scene scene = new Scene(fxmlLoader.load());
        stage.setTitle("Museu Treze de Maio");
        stage.setScene(scene);
        stage.show();
    }

    private void inicializarDadosIniciais() {
        // Protege a inicialização para que eventuais falhas apenas avisem no console
        try {
            SeedBanco.inicializar();
        } catch (Exception e) {
            System.out.println("Aviso ao inicializar dados padrão: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        // Dispara o ciclo de vida do JavaFX e chama o método start
        launch();
    }
}