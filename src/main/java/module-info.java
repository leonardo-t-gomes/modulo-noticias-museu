// module br.com.museutrezedemaio.modulonoticiasmuseu {
//     requires javafx.controls;
//     requires javafx.fxml;
//     requires java.sql;

//     opens br.com.museutrezedemaio.modulonoticiasmuseu to javafx.fxml;
//     exports br.com.museutrezedemaio.modulonoticiasmuseu;
//     exports model;
//     exports dao;
// }

module br.com.museutrezedemaio.modulonoticiasmuseu {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens br.com.museutrezedemaio.modulonoticiasmuseu to javafx.fxml;
    opens controller to javafx.fxml;

    exports br.com.museutrezedemaio.modulonoticiasmuseu;
    exports model;
    exports dao;
}