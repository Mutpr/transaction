package com.transaction.boot.DAO;


import com.transaction.boot.DTO.shopDTO;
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
        String sql = "select TRIM(shopId) as shopId from shop ORDER BY TRIM(SHOPID) ASC";   // CHAR 컬럼이면 공백 제거
        return jdbcTemplate.query(sql, (rs, n) -> rs.getString("shopId"));
    }

    public void insertShops(List<shopDTO> accepted) {
        String sql = "insert into shop (shopID, shopName, regDate) values (?, ?, TO_DATE(?, 'YYYY-MM-DD'))";
        for(shopDTO list: accepted){
            jdbcTemplate.update(sql, list.getShopID(), list.getShopName(), list.getRegDate());
        }
    }

    public List<String> findShopIdsByMonth(String month) {
        String sql = "SELECT DISTINCT TRIM(s.SHOPID) AS SHOPID " +
                "FROM SALES s " +
                "WHERE TO_CHAR(s.SOLDDATE, 'YYYY-MM') = ? " +
                "  AND EXISTS (SELECT 1 FROM SETTLEMENT st WHERE TRIM(st.SALESID) = TRIM(s.SALESID)) " +
                "ORDER BY SHOPID ASC";
        return jdbcTemplate.query(sql, (rs, n) -> rs.getString("SHOPID"), month);
    }
}
