package com.example.chatapp.repository;

import com.example.chatapp.model.Message;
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

@Repository
public class MessageRepository {

    private final JdbcTemplate jdbc;

    public MessageRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private static final RowMapper<Message> ROW_MAPPER = (rs, rowNum) -> {
        Message m = new Message();
        m.setId(rs.getLong("id"));
        m.setChatId(rs.getLong("chat_id"));
        m.setSenderId(rs.getLong("sender_id"));
        m.setMessage(rs.getString("message"));
        m.setRead(rs.getBoolean("is_read"));
        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) m.setCreatedAt(createdAt.toLocalDateTime());
        return m;
    };

    public Message save(Message message) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO messages (chat_id, sender_id, message, is_read, created_at) VALUES (?, ?, ?, FALSE, NOW())",
                    Statement.RETURN_GENERATED_KEYS);
            ps.setLong(1, message.getChatId());
            ps.setLong(2, message.getSenderId());
            ps.setString(3, message.getMessage());
            return ps;
        }, keyHolder);
        message.setId(keyHolder.getKey().longValue());
        return message;
    }

    public List<Message> findByChatId(Long chatId) {
        return jdbc.query("SELECT * FROM messages WHERE chat_id = ? ORDER BY created_at ASC", ROW_MAPPER, chatId);
    }

    public Optional<Message> findById(Long id) {
        List<Message> results = jdbc.query("SELECT * FROM messages WHERE id = ?", ROW_MAPPER, id);
        return results.stream().findFirst();
    }

    public void deleteById(Long id) {
        jdbc.update("DELETE FROM messages WHERE id = ?", id);
    }

    /** Marks every message in a chat NOT sent by `readerId` as read (i.e. the other person's messages). */
    public void markChatAsRead(Long chatId, Long readerId) {
        jdbc.update("UPDATE messages SET is_read = TRUE WHERE chat_id = ? AND sender_id <> ?", chatId, readerId);
    }
}
