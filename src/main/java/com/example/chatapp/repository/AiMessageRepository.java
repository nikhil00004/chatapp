package com.example.chatapp.repository;

import com.example.chatapp.model.AiMessage;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.List;

@Repository
public class AiMessageRepository {

    private final JdbcTemplate jdbc;

    public AiMessageRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private static final RowMapper<AiMessage> ROW_MAPPER = (rs, rowNum) -> {
        AiMessage m = new AiMessage();
        m.setId(rs.getLong("id"));
        m.setUserId(rs.getLong("user_id"));
        m.setUserMessage(rs.getString("user_message"));
        m.setAiResponse(rs.getString("ai_response"));
        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) m.setCreatedAt(createdAt.toLocalDateTime());
        return m;
    };

    public AiMessage save(AiMessage message) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO ai_messages (user_id, user_message, ai_response, created_at) VALUES (?, ?, ?, NOW())",
                    Statement.RETURN_GENERATED_KEYS);
            ps.setLong(1, message.getUserId());
            ps.setString(2, message.getUserMessage());
            ps.setString(3, message.getAiResponse());
            return ps;
        }, keyHolder);
        message.setId(keyHolder.getKey().longValue());
        return message;
    }

    public List<AiMessage> findByUserId(Long userId) {
        return jdbc.query("SELECT * FROM ai_messages WHERE user_id = ? ORDER BY created_at ASC", ROW_MAPPER, userId);
    }

    public void deleteAllForUser(Long userId) {
        jdbc.update("DELETE FROM ai_messages WHERE user_id = ?", userId);
    }
}
