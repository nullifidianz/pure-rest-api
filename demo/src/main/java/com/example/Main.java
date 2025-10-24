package com.example;

import com.example.client.JsonPlaceholderClient;
import com.example.database.DatabaseManager;
import com.example.database.UserRepository;
import com.example.database.PostRepository;
import com.example.model.User;
import com.example.model.Post;
import com.example.server.SimpleHttpServer;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        System.out.println("=== Iniciando aplicação Java REST API Consumer ===");

        try {
            // 1. Inicializar banco de dados
            System.out.println("1. Inicializando banco de dados H2...");
            DatabaseManager dbManager = DatabaseManager.getInstance();
            dbManager.initializeDatabase();

            // 2. Consumir API JSONPlaceholder
            System.out.println("2. Consumindo API ...");
            JsonPlaceholderClient apiClient = new JsonPlaceholderClient();

            // Buscar usuários
            System.out.println("   - Buscando usuários...");
            List<User> users = apiClient.fetchUsers();
            System.out.println("   - Encontrados " + users.size() + " usuários");

            // Buscar posts
            System.out.println("   - Buscando posts...");
            List<Post> posts = apiClient.fetchPosts();
            System.out.println("   - Encontrados " + posts.size() + " posts");

            // 3. Salvar dados no banco H2
            System.out.println("3. Salvando dados no banco H2...");
            UserRepository userRepo = new UserRepository();
            PostRepository postRepo = new PostRepository();

            // Limpar dados existentes
            userRepo.deleteAll();
            postRepo.deleteAll();

            // Salvar usuários
            userRepo.saveAll(users);
            System.out.println("   - Usuários salvos com sucesso");

            // Salvar posts
            postRepo.saveAll(posts);
            System.out.println("   - Posts salvos com sucesso");

            // 4. Iniciar servidor HTTP
            System.out.println("4. Iniciando servidor HTTP...");
            SimpleHttpServer httpServer = new SimpleHttpServer(8080);
            httpServer.start();

            System.out.println("\n=== Aplicação iniciada com sucesso! ===");
            System.out.println("Servidor rodando em: http://localhost:8080");
            System.out.println("Endpoints disponíveis:");
            System.out.println("  - GET /users - Lista todos os usuários");
            System.out.println("  - GET /users/{id} - Busca usuário por ID");
            System.out.println("  - GET /posts - Lista todos os posts");
            System.out.println("  - GET /posts/{id} - Busca post por ID");
            System.out.println("\nPressione Ctrl+C para parar o servidor...");

            // Manter aplicação rodando
            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                System.out.println("\n=== Parando aplicação ===");
                httpServer.stop();
                dbManager.closeDatabase();
                System.out.println("Aplicação finalizada!");
            }));

            // Aguardar indefinidamente
            Thread.currentThread().join();

        } catch (IOException e) {
            System.err.println("Erro de I/O: " + e.getMessage());
            e.printStackTrace();
        } catch (SQLException e) {
            System.err.println("Erro de banco de dados: " + e.getMessage());
            e.printStackTrace();
        } catch (InterruptedException e) {
            System.err.println("Aplicação interrompida: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("Erro inesperado: " + e.getMessage());
            e.printStackTrace();
        }
    }
}