package com.example.client;

import com.example.model.User;
import com.example.model.Post;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;

public class JsonPlaceholderClient {
    private static final String BASE_URL = "https://jsonplaceholder.typicode.com";
    private final HttpClient httpClient;
    private final Gson gson;

    public JsonPlaceholderClient() {
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
        this.gson = new Gson();
    }

    public List<User> fetchUsers() throws IOException, InterruptedException {
        String url = BASE_URL + "/users";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(30))
                .header("Accept", "application/json")
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new RuntimeException("Erro ao buscar usuários. Status: " + response.statusCode());
        }

        String jsonResponse = response.body();
        return gson.fromJson(jsonResponse, new TypeToken<List<User>>() {
        }.getType());
    }

    public List<Post> fetchPosts() throws IOException, InterruptedException {
        String url = BASE_URL + "/posts";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(30))
                .header("Accept", "application/json")
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new RuntimeException("Erro ao buscar posts. Status: " + response.statusCode());
        }

        String jsonResponse = response.body();
        return gson.fromJson(jsonResponse, new TypeToken<List<Post>>() {
        }.getType());
    }

    public User fetchUserById(int id) throws IOException, InterruptedException {
        String url = BASE_URL + "/users/" + id;

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(30))
                .header("Accept", "application/json")
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new RuntimeException("Erro ao buscar usuário. Status: " + response.statusCode());
        }

        String jsonResponse = response.body();
        return gson.fromJson(jsonResponse, User.class);
    }

    public List<Post> fetchPostsByUserId(int userId) throws IOException, InterruptedException {
        String url = BASE_URL + "/users/" + userId + "/posts";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(30))
                .header("Accept", "application/json")
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new RuntimeException("Erro ao buscar posts do usuário. Status: " + response.statusCode());
        }

        String jsonResponse = response.body();
        return gson.fromJson(jsonResponse, new TypeToken<List<Post>>() {
        }.getType());
    }
}
