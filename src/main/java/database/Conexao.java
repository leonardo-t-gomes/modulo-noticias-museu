package database;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;

/*
 * Classe responsável por carregar as configurações de banco de dados e abrir
 * conexões JDBC. Ela lê o arquivo config.properties (priorizando um arquivo
 * externo no diretório de execução e, se não existir, o recurso empacotado no
 * classpath), valida URL e usuário e retorna a Connection para os DAOs.
 */
public class Conexao {

    private static final String ARQUIVO_CONFIG = "config.properties";

    // Carrega as propriedades do config.properties, primeiro fora do JAR/classpath e depois dentro dele
    private Properties carregarConfig() {
        Properties props = new Properties();
        Path externo = Path.of(ARQUIVO_CONFIG).toAbsolutePath();

        try {
            // Prioriza um config.properties externo para facilitar ajustes sem recompilar o projeto
            if (Files.exists(externo)) {
                try (InputStream in = Files.newInputStream(externo)) {
                    props.load(in);
                    return props;
                }
            }

            // Fallback: lê o arquivo de configuração embutido na raiz do classpath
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

    // Lê as credenciais configuradas, valida os campos obrigatórios e abre uma conexão JDBC
    public Connection getConexao() {
        Properties props = carregarConfig();
        String url = props.getProperty("db.url");
        String user = props.getProperty("db.user");
        String password = props.getProperty("db.password", "");

        // Impede tentativa de conexão se URL ou usuário não estiverem definidos
        if (url == null || url.isBlank() || user == null || user.isBlank()) {
            System.out.println("Configure db.url e db.user no arquivo " + ARQUIVO_CONFIG
                    + " (procurado em: " + Path.of(ARQUIVO_CONFIG).toAbsolutePath() + ")");
            return null;
        }

        // Abre e retorna a conexão com o banco usando DriverManager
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