package com.transaction.boot.DAO;

import com.transaction.boot.DTO.settlementRecoveryDTO;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Repository
public class SettlementRecoveryDAO {
    private final JdbcTemplate jdbcTemplate;
    public SettlementRecoveryDAO(JdbcTemplate jdbcTemplate){
        this.jdbcTemplate = jdbcTemplate;
    }
    // [9·10·11번용] 최초 정산이 한 번이라도 있는 판매 ID 목록
    public Set<String> findAllSettledSalesIds() {
        String sql = "SELECT DISTINCT TRIM(SALESID) AS SALESID FROM SETTLEMENT";
        return new HashSet<>(jdbcTemplate.query(sql, (rs, n) -> rs.getString("SALESID")));
    }

    // [12번용] 판매 한 건의 거래 금액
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

    // [12번용] 그 판매에 이미 저장된 추가 정산 합계
    public long sumRecoveredAmount(String salesId) {
        String sql = "SELECT COALESCE(SUM(ADJAMOUNT), 0) FROM SETTLEMENTRECOVERY WHERE TRIM(SALESID) = ?";
        Long v = jdbcTemplate.queryForObject(sql, Long.class, salesId.trim());
        return v == null ? 0L : v;
    }

    //이미 저장된 추가 정산 키 (판매ID|정산일|금액) - 재업로드 중복 확인
    public Set<String> findAllRecoveryKeys() {
        String sql = "SELECT TRIM(SALESID) || '|' || TO_CHAR(SETTLEDATE, 'YYYY-MM-DD') || '|' || ADJAMOUNT AS K FROM SETTLEMENTRECOVERY";
        return new HashSet<>(jdbcTemplate.query(sql, (rs, n) -> rs.getString("K")));
    }

    public void insertSettlementRecovery(List<settlementRecoveryDTO> list) {
        String sql = "INSERT INTO SETTLEMENTRECOVERY "
                + "(ADJID, SHOPID, SALESID, SETTLEDATE, ADJAMOUNT) "
                + "VALUES (settlement_recovery_seq.NEXTVAL, ?, ?, TO_DATE(?, 'YYYY-MM-DD'), ?)";

        jdbcTemplate.batchUpdate(sql, list, list.size(), (ps, r) -> {
            ps.setString(1, r.getShopID().trim());
            ps.setString(2, r.getSalesID().trim());
            ps.setString(3, r.getSettledDate().trim());
            ps.setLong(4, Long.parseLong(r.getAdjAmount().replace(",", "").trim()));
        });
    }
}
