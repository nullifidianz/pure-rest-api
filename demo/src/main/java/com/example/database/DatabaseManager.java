package com.example.database;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

public class DatabaseManager {
    private static final String PROPERTIES_FILE = "db.properties";
    private static DatabaseManager instance;
    private Properties properties;
    private String url;
    private String username;
    private String password;

    private DatabaseManager() {
        loadProperties();
    }

    public static synchronized DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }

    private void loadProperties() {
        properties = new Properties();
        try (InputStream input = getClass().getClassLoader().getResourceAsStream(PROPERTIES_FILE)) {
            if (input == null) {
                throw new RuntimeException("Arquivo " + PROPERTIES_FILE + " não encontrado!");
            }
            properties.load(input);

            url = properties.getProperty("db.url");
            username = properties.getProperty("db.username");
            password = properties.getProperty("db.password");

            // Carrega o driver H2
            Class.forName(properties.getProperty("db.driver"));

        } catch (IOException | ClassNotFoundException e) {
            throw new RuntimeException("Erro ao carregar configurações do banco", e);
        }
    }

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, username, password);
    }

    public void initializeDatabase() {
        try (Connection conn = getConnection();
                Statement stmt = conn.createStatement()) {

            // Criar tabela de usuários
            String createUsersTable = """
                        CREATE TABLE IF NOT EXISTS users (
                            id INT PRIMARY KEY,
                            name VARCHAR(255) NOT NULL,
                            username VARCHAR(100) NOT NULL,
                            email VARCHAR(255) NOT NULL,
                            phone VARCHAR(50),
                            website VARCHAR(255)
                        )
                    """;

            // Criar tabela de posts
            String createPostsTable = """
                        CREATE TABLE IF NOT EXISTS posts (
                            id INT PRIMARY KEY,
                            user_id INT NOT NULL,
                            title VARCHAR(500) NOT NULL,
                            body TEXT NOT NULL,
                            FOREIGN KEY (user_id) REFERENCES users(id)
                        )
                    """;

            stmt.execute(createUsersTable);
            stmt.execute(createPostsTable);

            System.out.println("Banco de dados inicializado com sucesso!");

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao inicializar banco de dados", e);
        }
    }

    public void closeDatabase() {
        try (Connection conn = getConnection();
                Statement stmt = conn.createStatement()) {
            stmt.execute("SHUTDOWN");
            System.out.println("Banco de dados fechado com sucesso!");
        } catch (SQLException e) {
            System.err.println("Erro ao fechar banco de dados: " + e.getMessage());
        }
    }
}
