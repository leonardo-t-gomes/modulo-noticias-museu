package br.com.museutrezedemaio.modulonoticiasmuseu;

import java.net.URL;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import util.SeedBanco;

public class HelloApplication extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        inicializarDadosIniciais();

        URL fxmlUrl = HelloApplication.class.getResource("/view/FeedView.fxml");
        if (fxmlUrl == null) {
            fxmlUrl = HelloApplication.class.getResource("FeedView.fxml");
        }
        if (fxmlUrl == null) {
            throw new IllegalStateException("FeedView.fxml não encontrado no classpath.");
        }

        FXMLLoader fxmlLoader = new FXMLLoader(fxmlUrl);
        Scene scene = new Scene(fxmlLoader.load());
        stage.setTitle("Museu Treze de Maio");
        stage.setScene(scene);
        stage.show();
    }

    private void inicializarDadosIniciais() {
        try {
            SeedBanco.inicializar();
        } catch (Exception e) {
            System.out.println("Aviso ao inicializar dados padrão: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        launch();
    }
}