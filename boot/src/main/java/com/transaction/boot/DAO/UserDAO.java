package com.transaction.boot.DAO;

import com.transaction.boot.DTO.userDTO;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class UserDAO {
    private final JdbcTemplate jdbcTemplate;

    public UserDAO(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }
    private static final RowMapper<userDTO> mapper = (rs, rowNum) -> new userDTO
            (rs.getString("user_id")
                    , rs.getString("password_hash")
                    , rs.getString("user_name")
                    , rs.getString("role")
                    , rs.getString("enabled")
                    , rs.getString("created_at"));

    public List<userDTO> findUserByID(String userID) {
        String sql = "SELECT * FROM APP_USER WHERE USER_ID = ?";
        return jdbcTemplate.query(sql, mapper, userID);
    }
}
