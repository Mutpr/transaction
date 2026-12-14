package com.transaction.boot.DAO;

import com.transaction.boot.DTO.settlementDTO;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
public class SettlementDAO {

    private JdbcTemplate jdbcTemplate;
    public SettlementDAO(JdbcTemplate jdbcTemplate){
        this.jdbcTemplate = jdbcTemplate;
    }

    //실제로 있는 sales인지 확인
    public Set<String> findAllsalesIds(){
        String sql = "SELECT TRIM(SALESID) AS SALESID FROM SALES";
        return new HashSet<>(jdbcTemplate.query(sql, (rs, n) -> rs.getString("salesid")));
    }

    //거래 데이터보다 정산금액이 크면 안됨
    public long calSalesMoney(String shopId) {
        String sql = "SELECT COALESCE(SUM(amount), 0) FROM sales WHERE shopid = ?";
        Long sum = jdbcTemplate.queryForObject(sql, Long.class, shopId);
        return sum == null ? 0L : sum;
    }

    public void insertSettlement(List<settlementDTO> accepted) {
        String sql = "insert into settlement (SETTLEID, SHOPID, SALESID, SETTLEDATE, AMOUNT) " +
                "values (settlement_seq.NEXTVAL, ?, ?, TO_DATE(?, 'YYYY-MM-DD'), ?)";

        jdbcTemplate.batchUpdate(sql, accepted, accepted.size(), (ps, s) -> {
            ps.setString(1, s.getShopID());
            ps.setString(2, s.getSalesID());
            ps.setString(3, s.getSettledDate());
            ps.setLong(4, Long.parseLong(s.getAmount().replace(",", "")));
        });
    }

    public long findSalesAmount(String salesId) {
        String sql = "SELECT COALESCE(SUM(AMOUNT), 0) FROM SALES WHERE TRIM(SALESID) = ?";
        Long v = jdbcTemplate.queryForObject(sql, Long.class, salesId.trim());
        return v == null ? 0L : v;
    }

    // [12번용] 그 판매에 이미 들어간 최초 정산 합계
    public long sumSettledAmount(String salesId) {
        String sql = "SELECT COALESCE(SUM(AMOUNT), 0) FROM SETTLEMENT WHERE TRIM(SALESID) = ?";
        Long v = jdbcTemplate.queryForObject(sql, Long.class, salesId.trim());
        return v == null ? 0L : v;
    }
}
