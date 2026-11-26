package com.transaction.boot;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
class OracleConnectionTest {

        @Autowired
        private JdbcTemplate jdbcTemplate;

        @Test
        void connectsToOracle() {
                Integer result = jdbcTemplate.queryForObject(
                        "SELECT 1 FROM dual", Integer.class
                );

                assertEquals(Integer.valueOf(1), result);
        }
}