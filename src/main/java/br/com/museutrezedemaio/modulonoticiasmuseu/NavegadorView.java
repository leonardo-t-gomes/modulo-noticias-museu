package br.com.museutrezedemaio.modulonoticiasmuseu;

import java.io.IOException;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.stage.Stage;

/*
 * Classe utilitária final responsável por trocar a tela exibida na janela atual.
 * A partir de um componente visual de origem, ela carrega o novo arquivo FXML,
 * monta uma nova Scene, atualiza o título e o conteúdo do Stage e propaga erro
 * em caso de falha na leitura da interface.
 */
public final class NavegadorView {

    // Construtor privado para impedir instanciação, já que a navegação é estática
    private NavegadorView() {
    }

    // Carrega o FXML indicado e troca a cena da janela associada ao componente de origem
    public static void irPara(Node origem, String fxml, String titulo) {
        try {
            // Localiza e carrega o layout FXML para criar a próxima cena da aplicação
            FXMLLoader loader = new FXMLLoader(NavegadorView.class.getResource(fxml));
            Scene scene = new Scene(loader.load());

            // Recupera a janela atual pela origem e aplica o novo título e a nova cena
            Stage stage = (Stage) origem.getScene().getWindow();
            stage.setTitle(titulo);
            stage.setScene(scene);
        } catch (IOException e) {
            // Interrompe com erro contextualizado caso o FXML não possa ser carregado
            throw new IllegalStateException("Erro ao carregar view: " + fxml, e);
        }
    }
}