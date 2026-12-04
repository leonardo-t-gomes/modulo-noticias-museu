package br.com.museutrezedemaio.modulonoticiasmuseu;

import javafx.application.Application;

/*
 * Classe auxiliar de inicialização usada para disparar a aplicação JavaFX
 * repassando a classe HelloApplication e os argumentos de linha de comando.
 */
public class Launcher {
    // Repassa os argumentos recebidos e inicia o ciclo de vida do HelloApplication
    public static void main(String[] args) {
        Application.launch(HelloApplication.class, args);
    }
}