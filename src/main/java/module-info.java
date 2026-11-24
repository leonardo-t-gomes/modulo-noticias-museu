module br.com.museutrezedemaio.modulonoticiasmuseu {
    requires javafx.controls;
    requires javafx.fxml;


    opens br.com.museutrezedemaio.modulonoticiasmuseu to javafx.fxml;
    exports br.com.museutrezedemaio.modulonoticiasmuseu;
}