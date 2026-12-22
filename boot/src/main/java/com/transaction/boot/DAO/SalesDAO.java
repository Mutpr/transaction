package com.transaction.boot.DAO;


import com.transaction.boot.DTO.salesDTO;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Repository
public class SalesDAO {

    private final JdbcTemplate jdbcTemplate;
    public SalesDAO(JdbcTemplate jdbcTemplate){
        this.jdbcTemplate = jdbcTemplate;
    }

    //실제 존재하는 shopID인지 확인
    public Set<String> findAllShopIds() {
        String sql = "SELECT TRIM(shopid) AS shopid FROM shop order by TRIM(shopid) ASC";
        return new HashSet<>(jdbcTemplate.query(sql, (rs, n) -> rs.getString("shopid")));
    }

    //이미 저장된 CSV 원본 거래 ID (재업로드 중복 확인)
    public Set<String> findAllSourceTxIds() {
        String sql = "SELECT TRIM(SOURCE_TXID) AS TXID FROM SALES WHERE SOURCE_TXID IS NOT NULL";
        return new HashSet<>(jdbcTemplate.query(sql, (rs, n) -> rs.getString("TXID")));
    }

    //insert
    public void insertSales(List<salesDTO> acceptedList){
        String sql = "insert into sales (shopid, solddate, amount, source_txid) " +
                "values (?, TO_DATE(?, 'YYYY-MM-DD'), ?, ?)";
        for(salesDTO sales: acceptedList){
            String amount = sales.getAmount().replace(",","");
            jdbcTemplate.update(sql, sales.getShopID(), sales.getSoldDate(), amount, sales.getTransactionID().trim());
        }
    }

    public List<String> getAccessibleMonth(){
        String sql = "SELECT DISTINCT TO_CHAR(s.SOLDDATE, 'YYYY-MM') AS sold_month\n" +
                "FROM SALES s\n" +
                "WHERE s.SOLDDATE IS NOT NULL\n" +
                "ORDER BY sold_month DESC";
        return jdbcTemplate.query(sql, (rs, n) -> rs.getString("sold_month"));
    }

    public List<Map<String, Object>> findSalesStatus(String month) {
        String sql =
                "SELECT TRIM(s.SHOPID) AS \"shop\", TRIM(s.SALESID) AS \"id\", " +
                        "       TO_CHAR(s.SOLDDATE, 'YYYY-MM-DD') AS \"date\", s.AMOUNT AS \"amt\", " +
                        "       NVL(st.SETTLED, 0) AS \"init\", NVL(rc.RECOVERED, 0) AS \"add\" " +
                        "FROM SALES s " +
                        "LEFT JOIN (SELECT TRIM(SALESID) AS SALESID, SUM(AMOUNT) AS SETTLED " +
                        "             FROM SETTLEMENT GROUP BY TRIM(SALESID)) st ON st.SALESID = TRIM(s.SALESID) " +
                        "LEFT JOIN (SELECT TRIM(SALESID) AS SALESID, SUM(ADJAMOUNT) AS RECOVERED " +
                        "             FROM SETTLEMENTRECOVERY GROUP BY TRIM(SALESID)) rc ON rc.SALESID = TRIM(s.SALESID) " +
                        "WHERE TO_CHAR(s.SOLDDATE, 'YYYY-MM') = ? " +
                        "ORDER BY s.SOLDDATE, s.SALESID";
        return jdbcTemplate.queryForList(sql, month);
    }



}
