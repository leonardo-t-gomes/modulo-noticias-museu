package br.com.museutrezedemaio.modulonoticiasmuseu;

import javafx.fxml.FXML;
import javafx.scene.control.Label;

/*
 * Controller básico gerado para conectar componentes da interface FXML ao código
 * JavaFX. Ele recebe a referência de um Label declarado no layout e altera seu
 * texto quando o evento de clique associado ao método é disparado.
 */
public class HelloController {
    // Injeta o componente Label correspondente ao fx:id="welcomeText" do FXML
    @FXML
    private Label welcomeText;

    // Responde ao evento de clique configurado no FXML e atualiza o texto na tela
    @FXML
    protected void onHelloButtonClick() {
        welcomeText.setText("Welcome to JavaFX Application!");
    }
}