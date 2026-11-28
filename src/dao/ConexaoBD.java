package dao;

import exception.RegraQuizException;
import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class ConexaoBD {

    private static final String ARQUIVO_CONFIG = "config.properties";

    public static Connection obterConexao() {
        Properties props = new Properties();
        try (FileInputStream fis = new FileInputStream(ARQUIVO_CONFIG)) {
            props.load(fis);
            String url = props.getProperty("db.url");
            String usuario = props.getProperty("db.usuario");
            String senha = props.getProperty("db.senha");

            return DriverManager.getConnection(url, usuario, senha);
        } catch (IOException e) {
            throw new RegraQuizException("Erro ao ler config.properties. Verifique se o arquivo existe na raiz do projeto.");
        } catch (SQLException e) {
            throw new RegraQuizException("Banco de dados indisponível: " + e.getMessage());
        }
    }
}
