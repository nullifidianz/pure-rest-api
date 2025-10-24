package com.example.database;

import com.example.model.Post;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PostRepository {
    private final DatabaseManager dbManager;

    public PostRepository() {
        this.dbManager = DatabaseManager.getInstance();
    }

    public void save(Post post) throws SQLException {
        String sql = "INSERT INTO posts (id, user_id, title, body) VALUES (?, ?, ?, ?)";

        try (Connection conn = dbManager.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, post.getId());
            stmt.setInt(2, post.getUserId());
            stmt.setString(3, post.getTitle());
            stmt.setString(4, post.getBody());

            stmt.executeUpdate();
        }
    }

    public void saveAll(List<Post> posts) throws SQLException {
        String sql = "INSERT INTO posts (id, user_id, title, body) VALUES (?, ?, ?, ?)";

        try (Connection conn = dbManager.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            for (Post post : posts) {
                stmt.setInt(1, post.getId());
                stmt.setInt(2, post.getUserId());
                stmt.setString(3, post.getTitle());
                stmt.setString(4, post.getBody());

                stmt.addBatch();
            }

            stmt.executeBatch();
        }
    }

    public List<Post> findAll() throws SQLException {
        String sql = "SELECT * FROM posts ORDER BY id";
        List<Post> posts = new ArrayList<>();

        try (Connection conn = dbManager.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Post post = mapResultSetToPost(rs);
                posts.add(post);
            }
        }

        return posts;
    }

    public Post findById(int id) throws SQLException {
        String sql = "SELECT * FROM posts WHERE id = ?";

        try (Connection conn = dbManager.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToPost(rs);
                }
            }
        }

        return null;
    }

    public List<Post> findByUserId(int userId) throws SQLException {
        String sql = "SELECT * FROM posts WHERE user_id = ? ORDER BY id";
        List<Post> posts = new ArrayList<>();

        try (Connection conn = dbManager.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Post post = mapResultSetToPost(rs);
                    posts.add(post);
                }
            }
        }

        return posts;
    }

    public void deleteAll() throws SQLException {
        String sql = "DELETE FROM posts";

        try (Connection conn = dbManager.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.executeUpdate();
        }
    }

    private Post mapResultSetToPost(ResultSet rs) throws SQLException {
        Post post = new Post();
        post.setId(rs.getInt("id"));
        post.setUserId(rs.getInt("user_id"));
        post.setTitle(rs.getString("title"));
        post.setBody(rs.getString("body"));
        return post;
    }
}
