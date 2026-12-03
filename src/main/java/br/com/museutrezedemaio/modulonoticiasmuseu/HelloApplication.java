package br.com.museutrezedemaio.modulonoticiasmuseu;

import dao.UsuarioDAO;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import model.PerfilAcessoEnum;
import model.Usuario;

public class HelloApplication extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        garantirAdministradorInicial();

        FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("/view/FeedView.fxml"));
        Scene scene = new Scene(fxmlLoader.load());
        stage.setTitle("Museu Treze de Maio");
        stage.setScene(scene);
        stage.show();
    }

    private void garantirAdministradorInicial() {
        try {
            UsuarioDAO usuarioDAO = new UsuarioDAO();
            if (!usuarioDAO.listarTodos().isEmpty()) {
                return;
            }

            Usuario admin = new Usuario();
            admin.setNome("Administrador");
            admin.setEmail("admin@museutrezedemaio.org.br");
            admin.setPerfilAcesso(PerfilAcessoEnum.ADMINISTRADOR);
            admin.setAtivo(true);

            usuarioDAO.inserir(admin, "Admin@123");
        } catch (Exception e) {
            System.out.println("Aviso ao verificar administrador inicial: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        launch();
    }
}