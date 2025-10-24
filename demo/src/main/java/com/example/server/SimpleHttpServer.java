package com.example.server;

import com.example.database.UserRepository;
import com.example.database.PostRepository;
import com.example.model.User;
import com.example.model.Post;
import com.google.gson.Gson;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.sql.SQLException;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

public class SimpleHttpServer {
    private final HttpServer server;
    private final UserRepository userRepository;
    private final PostRepository postRepository;
    private final Gson gson;

    public SimpleHttpServer(int port) throws IOException {
        this.server = HttpServer.create(new InetSocketAddress(port), 0);
        this.userRepository = new UserRepository();
        this.postRepository = new PostRepository();
        this.gson = new Gson();

        setupRoutes();
    }

    private void setupRoutes() {
        // Listar todos os usuários
        server.createContext("/users", new HttpHandler() {
            @Override
            public void handle(HttpExchange exchange) throws IOException {
                if ("GET".equals(exchange.getRequestMethod())) {
                    try {
                        List<User> users = userRepository.findAll();
                        String response = gson.toJson(users);
                        sendResponse(exchange, 200, response, "application/json");
                    } catch (SQLException e) {
                        sendErrorResponse(exchange, 500, "Erro interno do servidor: " + e.getMessage());
                    }
                } else {
                    sendErrorResponse(exchange, 405, "Método não permitido");
                }
            }
        });

        // Buscar usuário por ID
        server.createContext("/users/", new HttpHandler() {
            @Override
            public void handle(HttpExchange exchange) throws IOException {
                if ("GET".equals(exchange.getRequestMethod())) {
                    try {
                        String path = exchange.getRequestURI().getPath();
                        Integer userId = extractIdFromPath(path, "/users/");

                        if (userId == null) {
                            sendErrorResponse(exchange, 400, "ID inválido");
                            return;
                        }

                        User user = userRepository.findById(userId);
                        if (user != null) {
                            String response = gson.toJson(user);
                            sendResponse(exchange, 200, response, "application/json");
                        } else {
                            sendErrorResponse(exchange, 404, "Usuário não encontrado");
                        }
                    } catch (SQLException e) {
                        sendErrorResponse(exchange, 500, "Erro interno do servidor: " + e.getMessage());
                    }
                } else {
                    sendErrorResponse(exchange, 405, "Método não permitido");
                }
            }
        });

        // Listar todos os posts
        server.createContext("/posts", new HttpHandler() {
            @Override
            public void handle(HttpExchange exchange) throws IOException {
                if ("GET".equals(exchange.getRequestMethod())) {
                    try {
                        List<Post> posts = postRepository.findAll();
                        String response = gson.toJson(posts);
                        sendResponse(exchange, 200, response, "application/json");
                    } catch (SQLException e) {
                        sendErrorResponse(exchange, 500, "Erro interno do servidor: " + e.getMessage());
                    }
                } else {
                    sendErrorResponse(exchange, 405, "Método não permitido");
                }
            }
        });

        // Buscar post por ID
        server.createContext("/posts/", new HttpHandler() {
            @Override
            public void handle(HttpExchange exchange) throws IOException {
                if ("GET".equals(exchange.getRequestMethod())) {
                    try {
                        String path = exchange.getRequestURI().getPath();
                        Integer postId = extractIdFromPath(path, "/posts/");

                        if (postId == null) {
                            sendErrorResponse(exchange, 400, "ID inválido");
                            return;
                        }

                        Post post = postRepository.findById(postId);
                        if (post != null) {
                            String response = gson.toJson(post);
                            sendResponse(exchange, 200, response, "application/json");
                        } else {
                            sendErrorResponse(exchange, 404, "Post não encontrado");
                        }
                    } catch (SQLException e) {
                        sendErrorResponse(exchange, 500, "Erro interno do servidor: " + e.getMessage());
                    }
                } else {
                    sendErrorResponse(exchange, 405, "Método não permitido");
                }
            }
        });

        // Endpoint raiz com informações da API
        server.createContext("/", new HttpHandler() {
            @Override
            public void handle(HttpExchange exchange) throws IOException {
                if ("GET".equals(exchange.getRequestMethod())) {
                    String response = """
                            {
                                "message": "API REST Java - Consumindo JSONPlaceholder",
                                "endpoints": {
                                    "GET /users": "Lista todos os usuários",
                                    "GET /users/{id}": "Busca usuário por ID",
                                    "GET /posts": "Lista todos os posts",
                                    "GET /posts/{id}": "Busca post por ID"
                                }
                            }
                            """;
                    sendResponse(exchange, 200, response, "application/json");
                } else {
                    sendErrorResponse(exchange, 405, "Método não permitido");
                }
            }
        });
    }

    private Integer extractIdFromPath(String path, String prefix) {
        Pattern pattern = Pattern.compile(prefix + "(\\d+)");
        Matcher matcher = pattern.matcher(path);

        if (matcher.find()) {
            try {
                return Integer.parseInt(matcher.group(1));
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return null;
    }

    private void sendResponse(HttpExchange exchange, int statusCode, String response, String contentType)
            throws IOException {
        exchange.getResponseHeaders().set("Content-Type", contentType);
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        exchange.sendResponseHeaders(statusCode, response.getBytes().length);

        try (OutputStream os = exchange.getResponseBody()) {
            os.write(response.getBytes());
        }
    }

    private void sendErrorResponse(HttpExchange exchange, int statusCode, String message) throws IOException {
        String errorResponse = gson.toJson(new ErrorResponse(statusCode, message));
        sendResponse(exchange, statusCode, errorResponse, "application/json");
    }

    public void start() {
        server.start();
        System.out.println("Servidor HTTP iniciado na porta " + server.getAddress().getPort());
        System.out.println("Acesse: http://localhost:" + server.getAddress().getPort());
    }

    public void stop() {
        server.stop(0);
        System.out.println("Servidor HTTP parado");
    }

    private static class ErrorResponse {
        private final int status;
        private final String message;

        public ErrorResponse(int status, String message) {
            this.status = status;
            this.message = message;
        }

        public int getStatus() {
            return status;
        }

        public String getMessage() {
            return message;
        }
    }
}
