package com.example.chatapp.repository;

import com.example.chatapp.model.User;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

/**
 * Plain JDBC data access for the users table. Every query uses a
 * PreparedStatement (via JdbcTemplate) so user input is never concatenated
 * into SQL - this is what prevents SQL injection.
 */
@Repository
public class UserRepository {

    private final JdbcTemplate jdbc;

    public UserRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private static final RowMapper<User> ROW_MAPPER = (rs, rowNum) -> {
        User u = new User();
        u.setId(rs.getLong("id"));
        u.setUsername(rs.getString("username"));
        u.setEmail(rs.getString("email"));
        u.setPassword(rs.getString("password"));
        u.setProfileImage(rs.getString("profile_image"));
        u.setStatus(rs.getString("status"));
        Timestamp lastSeen = rs.getTimestamp("last_seen");
        if (lastSeen != null) u.setLastSeen(lastSeen.toLocalDateTime());
        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) u.setCreatedAt(createdAt.toLocalDateTime());
        return u;
    };

    public User save(User user) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO users (username, email, password, status, created_at) VALUES (?, ?, ?, 'offline', NOW())",
                    Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, user.getUsername());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getPassword());
            return ps;
        }, keyHolder);
        user.setId(keyHolder.getKey().longValue());
        return user;
    }

    public Optional<User> findById(Long id) {
        List<User> results = jdbc.query("SELECT * FROM users WHERE id = ?", ROW_MAPPER, id);
        return results.stream().findFirst();
    }

    public Optional<User> findByUsername(String username) {
        List<User> results = jdbc.query("SELECT * FROM users WHERE username = ?", ROW_MAPPER, username);
        return results.stream().findFirst();
    }

    public Optional<User> findByEmail(String email) {
        List<User> results = jdbc.query("SELECT * FROM users WHERE email = ?", ROW_MAPPER, email);
        return results.stream().findFirst();
    }

    public boolean existsByUsernameOrEmail(String username, String email) {
        Integer count = jdbc.queryForObject(
                "SELECT COUNT(*) FROM users WHERE username = ? OR email = ?",
                Integer.class, username, email);
        return count != null && count > 0;
    }

    /** Search users by username, excluding the requester. Used for "start a conversation". */
    public List<User> searchByUsername(String query, Long excludeUserId) {
        String like = "%" + query + "%";
        return jdbc.query(
                "SELECT * FROM users WHERE username LIKE ? AND id <> ? ORDER BY username LIMIT 30",
                ROW_MAPPER, like, excludeUserId);
    }

    public List<User> findAllExcept(Long excludeUserId) {
        return jdbc.query("SELECT * FROM users WHERE id <> ? ORDER BY username", ROW_MAPPER, excludeUserId);
    }

    public void updateStatus(Long userId, String status) {
        jdbc.update("UPDATE users SET status = ?, last_seen = NOW() WHERE id = ?", status, userId);
    }
}
