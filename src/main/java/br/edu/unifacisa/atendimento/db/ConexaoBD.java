package br.edu.unifacisa.atendimento.db;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class ConexaoBD {
    private ConexaoBD() {}

    public static Connection getConnection() throws SQLException, IOException {
        Properties propriedades = new Properties();
        try (InputStream entrada = ConexaoBD.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (entrada == null) {
                throw new IOException("Arquivo db.properties não encontrado. Copie db.properties.example e configure a senha.");
            }
            propriedades.load(entrada);
        }

        String url = propriedades.getProperty("db.url");
        String usuario = propriedades.getProperty("db.usuario");
        String senha = propriedades.getProperty("db.senha");

        if (url == null || usuario == null || senha == null) {
            throw new IOException("Confira db.url, db.usuario e db.senha no db.properties.");
        }
        return DriverManager.getConnection(url, usuario, senha);
    }
}
