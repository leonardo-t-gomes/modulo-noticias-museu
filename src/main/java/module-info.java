/*
 * Descritor de módulo do Java (JPMS) do projeto. Ele declara as dependências
 * de módulos necessárias (JavaFX para interface e FXML, e java.sql para JDBC),
 * abre pacotes aos frameworks que usam reflexão (como o carregamento de FXML)
 * e exporta os pacotes públicos da aplicação.
 */
module br.com.museutrezedemaio.modulonoticiasmuseu {
    // Exige os módulos do JavaFX para controles visuais e carregamento de telas FXML
    requires javafx.controls;
    requires javafx.fxml;
    // Exige o módulo padrão de acesso a banco de dados relacional (JDBC)
    requires java.sql;

    // Permite que o javafx.fxml acesse via reflexão os controllers no pacote principal
    opens br.com.museutrezedemaio.modulonoticiasmuseu to javafx.fxml;
    // Permite que o javafx.fxml injete campos (@FXML) e métodos nos controllers da camada controller
    opens controller to javafx.fxml;

    // Expõe os pacotes públicos da aplicação para outros módulos do projeto ou consumidores externos
    exports br.com.museutrezedemaio.modulonoticiasmuseu;
    exports model;
    exports dao;
}