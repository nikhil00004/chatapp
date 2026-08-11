package com.example.chatapp.repository;

import com.example.chatapp.model.Chat;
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
public class ChatRepository {

    private final JdbcTemplate jdbc;

    public ChatRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private static final RowMapper<Chat> ROW_MAPPER = (rs, rowNum) -> {
        Chat c = new Chat();
        c.setId(rs.getLong("id"));
        c.setUser1Id(rs.getLong("user1_id"));
        c.setUser2Id(rs.getLong("user2_id"));
        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) c.setCreatedAt(createdAt.toLocalDateTime());
        return c;
    };

    public Optional<Chat> findBetweenUsers(Long userA, Long userB) {
        List<Chat> results = jdbc.query(
                "SELECT * FROM chats WHERE (user1_id = ? AND user2_id = ?) OR (user1_id = ? AND user2_id = ?)",
                ROW_MAPPER, userA, userB, userB, userA);
        return results.stream().findFirst();
    }

    public Chat save(Long user1Id, Long user2Id) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO chats (user1_id, user2_id, created_at) VALUES (?, ?, NOW())",
                    Statement.RETURN_GENERATED_KEYS);
            ps.setLong(1, user1Id);
            ps.setLong(2, user2Id);
            return ps;
        }, keyHolder);
        Chat c = new Chat();
        c.setId(keyHolder.getKey().longValue());
        c.setUser1Id(user1Id);
        c.setUser2Id(user2Id);
        return c;
    }

    public Optional<Chat> findById(Long id) {
        List<Chat> results = jdbc.query("SELECT * FROM chats WHERE id = ?", ROW_MAPPER, id);
        return results.stream().findFirst();
    }

    /**
     * Chat list for a user: joins in the other participant's profile plus the
     * most recent message and an unread count, so the frontend can render the
     * left-hand chat list in a single call.
     */
    public List<Chat> findChatListForUser(Long userId) {
        String sql = """
            SELECT c.id, c.user1_id, c.user2_id, c.created_at,
                   ou.id AS other_id, ou.username AS other_username,
                   ou.profile_image AS other_profile_image, ou.status AS other_status,
                   lm.message AS last_message, lm.created_at AS last_message_at,
                   (SELECT COUNT(*) FROM messages m2
                      WHERE m2.chat_id = c.id AND m2.sender_id <> ? AND m2.is_read = FALSE) AS unread_count
            FROM chats c
            JOIN users ou ON ou.id = CASE WHEN c.user1_id = ? THEN c.user2_id ELSE c.user1_id END
            LEFT JOIN messages lm ON lm.id = (
                SELECT id FROM messages WHERE chat_id = c.id ORDER BY created_at DESC LIMIT 1
            )
            WHERE c.user1_id = ? OR c.user2_id = ?
            ORDER BY COALESCE(lm.created_at, c.created_at) DESC
            """;
        return jdbc.query(sql, (rs, rowNum) -> {
            Chat c = new Chat();
            c.setId(rs.getLong("id"));
            c.setUser1Id(rs.getLong("user1_id"));
            c.setUser2Id(rs.getLong("user2_id"));
            Timestamp createdAt = rs.getTimestamp("created_at");
            if (createdAt != null) c.setCreatedAt(createdAt.toLocalDateTime());
            c.setOtherUserId(rs.getLong("other_id"));
            c.setOtherUsername(rs.getString("other_username"));
            c.setOtherProfileImage(rs.getString("other_profile_image"));
            c.setOtherStatus(rs.getString("other_status"));
            c.setLastMessage(rs.getString("last_message"));
            Timestamp lastMsgAt = rs.getTimestamp("last_message_at");
            if (lastMsgAt != null) c.setLastMessageAt(lastMsgAt.toLocalDateTime());
            c.setUnreadCount(rs.getInt("unread_count"));
            return c;
        }, userId, userId, userId, userId);
    }
}
