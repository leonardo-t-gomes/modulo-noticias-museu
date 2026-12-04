package util;

import javafx.scene.control.Label;
import javafx.scene.control.TextFormatter;
import javafx.scene.control.TextInputControl;

/*
 * Classe utilitária final que centraliza os limites máximos de caracteres dos
 * campos do sistema e aplica bloqueio de digitação via TextFormatter em
 * controles de texto JavaFX, com suporte opcional a um Label contador ao vivo.
 */
public final class LimitesCampo {

    public static final int TITULO_NOTICIA = 255;
    public static final int RESUMO_NOTICIA = 255;
    public static final int TEXTO_NOTICIA = 65000;
    public static final int CATEGORIA_NOTICIA = 10;
    public static final int CAMINHO_ARQUIVO = 255;
    public static final int NOME_USUARIO = 255;
    public static final int EMAIL_USUARIO = 255;

    // Construtor privado para impedir instanciação da classe utilitária
    private LimitesCampo() {
    }

    // Bloqueia alterações no texto caso o novo tamanho ultrapasse o limite máximo
    public static void aplicar(TextInputControl campo, int maximo) {
        campo.setTextFormatter(new TextFormatter<String>(change ->
                change.getControlNewText().length() <= maximo ? change : null
        ));
    }

    // Aplica o limite ao campo, inicializa o contador e atualiza o Label a cada mudança de texto
    public static void aplicarComContador(TextInputControl campo, Label contador, int maximo) {
        aplicar(campo, maximo);
        atualizarContador(campo, contador, maximo);
        campo.textProperty().addListener((obs, oldVal, newVal) ->
                atualizarContador(campo, contador, maximo)
        );
    }

    // Atualiza o texto do contador no formato "atual / maximo"
    private static void atualizarContador(TextInputControl campo, Label contador, int maximo) {
        int atual = campo.getText() != null ? campo.getText().length() : 0;
        contador.setText(atual + " / " + maximo);
    }
}