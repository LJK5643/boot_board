package com.self.boot_board.repository;

import com.self.boot_board.model.User;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;

@Repository
public class UserRepositoryImpl implements UserRepository {
    private final JdbcTemplate jdbcTemplate;

    public UserRepositoryImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<User> userRowMapper = (rs, rowNum) -> {
        User user = new User();
        user.setId(rs.getLong("id"));
        user.setUsername(rs.getString("username"));
        user.setPassword(rs.getString("password"));
        user.setName(rs.getString("name"));
        user.setEmail(rs.getString("email"));
        user.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        user.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
        return user;
    };


    @Override
    public boolean existsByUsername(String username) {
        return false;
    }

    @Override
    public boolean existsByEmail(String email) {
        return false;
    }

    @Override
    public User save(User user) {
        if(user.getId() == null) {
            return insertUser(user);
        } else {
            return updateUser(user);
        }
    }

    @Override
    public Optional<User> findByUsername(String username) {
        String sql = "SELECT * FROM users WHERE username = ?";
        try {
            User user = jdbcTemplate.queryForObject(sql, userRowMapper, username);
            return Optional.ofNullable(user);
        } catch(EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

    private User insertUser(User user) {
        String sql = "INSERT INTO users (username, password, name, email, created_at, updated_at) VALUES (?, ?, ?, ?, ?, ?)";

        KeyHolder keyHolder = new GeneratedKeyHolder();
        LocalDateTime now = LocalDateTime.now();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, user.getUsername());
            ps.setString(2, user.getPassword());
            ps.setString(3, user.getName());
            ps.setString(4, user.getEmail());
            ps.setTimestamp(5, java.sql.Timestamp.valueOf(now));
            ps.setTimestamp(6, java.sql.Timestamp.valueOf(now));
            return ps;
        }, keyHolder);

        Map<String, Object> keys = keyHolder.getKeys();
        if(keys != null) {
            Object idValue = keys.getOrDefault("ID", keys.get("id"));
            if (idValue instanceof Number) {
                user.setId(((Number) idValue).longValue());
            }else {
                throw new IllegalStateException("Failed to retrieve generated ID");
            }
        }else {
            throw new IllegalStateException("Failed to retrieve generated key");
        }

        user.setCreatedAt(now);
        user.setUpdatedAt(now);

        return user;
    }

    private User updateUser(User user) {
        String sql = "UPDATE users SET name = ?, email = ?, updated_at = ? WHERE id = ?";
        LocalDateTime now = LocalDateTime.now();

        jdbcTemplate.update(sql,
                user.getName(),
                user.getEmail(),
                Timestamp.valueOf(now),
                user.getId()
        );

        user.setUpdatedAt(now);
        return user;
    }
}
