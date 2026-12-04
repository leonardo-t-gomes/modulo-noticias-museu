package database;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;

public class Conexao {

    private static final String ARQUIVO_CONFIG = "config.properties";

    private Properties carregarConfig() {
        Properties props = new Properties();
        Path externo = Path.of(ARQUIVO_CONFIG).toAbsolutePath();

        try {
            if (Files.exists(externo)) {
                try (InputStream in = Files.newInputStream(externo)) {
                    props.load(in);
                    return props;
                }
            }

            try (InputStream in = Conexao.class.getResourceAsStream("/" + ARQUIVO_CONFIG)) {
                if (in != null) {
                    props.load(in);
                }
            }
        } catch (Exception e) {
            Logger.getLogger(Conexao.class.getName()).log(Level.SEVERE, "Erro ao ler " + ARQUIVO_CONFIG, e);
        }
        return props;
    }

    public Connection getConexao() {
        Properties props = carregarConfig();
        String url = props.getProperty("db.url");
        String user = props.getProperty("db.user");
        String password = props.getProperty("db.password", "");

        if (url == null || url.isBlank() || user == null || user.isBlank()) {
            System.out.println("Configure db.url e db.user no arquivo " + ARQUIVO_CONFIG
                    + " (procurado em: " + Path.of(ARQUIVO_CONFIG).toAbsolutePath() + ")");
            return null;
        }

        try {
            Connection conn = DriverManager.getConnection(url.trim(), user.trim(), password);
            System.out.println("Conexão efetuada!");
            return conn;
        } catch (Exception e) {
            System.out.println("Erro ao conectar no BD: " + e.getMessage());
            Logger.getLogger(Conexao.class.getName()).log(Level.SEVERE, null, e);
            return null;
        }
    }
}