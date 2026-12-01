package br.com.museutrezedemaio.modulonoticiasmuseu;

import javafx.scene.control.Label;
import javafx.scene.control.TextFormatter;
import javafx.scene.control.TextInputControl;

public final class LimitesCampo {

    public static final int TITULO_NOTICIA = 255;
    public static final int RESUMO_NOTICIA = 255;
    public static final int TEXTO_NOTICIA = 65000;
    public static final int CATEGORIA_NOTICIA = 10;
    public static final int CAMINHO_ARQUIVO = 255;
    public static final int NOME_USUARIO = 255;
    public static final int EMAIL_USUARIO = 255;

    private LimitesCampo() {
    }

    public static void aplicar(TextInputControl campo, int maximo) {
        campo.setTextFormatter(new TextFormatter<String>(change ->
                change.getControlNewText().length() <= maximo ? change : null
        ));
    }

    public static void aplicarComContador(TextInputControl campo, Label contador, int maximo) {
        aplicar(campo, maximo);
        atualizarContador(campo, contador, maximo);
        campo.textProperty().addListener((obs, oldVal, newVal) ->
                atualizarContador(campo, contador, maximo)
        );
    }

    private static void atualizarContador(TextInputControl campo, Label contador, int maximo) {
        int atual = campo.getText() != null ? campo.getText().length() : 0;
        contador.setText(atual + " / " + maximo);
    }
}