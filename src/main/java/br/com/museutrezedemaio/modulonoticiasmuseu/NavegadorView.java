package br.com.museutrezedemaio.modulonoticiasmuseu;

import java.io.IOException;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.stage.Stage;

public final class NavegadorView {

    private NavegadorView() {
    }

    public static void irPara(Node origem, String fxml, String titulo) {
        try {
            FXMLLoader loader = new FXMLLoader(NavegadorView.class.getResource(fxml));
            Scene scene = new Scene(loader.load());
            Stage stage = (Stage) origem.getScene().getWindow();
            stage.setTitle(titulo);
            stage.setScene(scene);
        } catch (IOException e) {
            throw new IllegalStateException("Erro ao carregar view: " + fxml, e);
        }
    }
}