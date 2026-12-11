package com.transaction.boot.DAO;


import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class ShopDAO {
    private final JdbcTemplate jdbcTemplate;

    public ShopDAO(JdbcTemplate jdbcTemplate){
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<String> findAllShopIds() {
        String sql = "select TRIM(shopId) as shopId from shop";   // CHAR 컬럼이면 공백 제거
        return jdbcTemplate.query(sql, (rs, n) -> rs.getString("shopId"));
    }

}
