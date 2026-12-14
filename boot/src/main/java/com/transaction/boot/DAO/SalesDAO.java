package com.transaction.boot.DAO;


import com.transaction.boot.DTO.salesDTO;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Repository
public class SalesDAO {

    private JdbcTemplate jdbcTemplate;
    public SalesDAO(JdbcTemplate jdbcTemplate){
        this.jdbcTemplate = jdbcTemplate;
    }

    //실제 존재하는 shopID인지 확인
    public Set<String> findAllShopIds() {
        String sql = "SELECT TRIM(shopid) AS shopid FROM shop order by TRIM(shopid) ASC";
        return new HashSet<>(jdbcTemplate.query(sql, (rs, n) -> rs.getString("shopid")));
    }

    //insert
    public void insertSales(List<salesDTO> acceptedList){
        String sql = "insert into sales (shopid, solddate, amount)" +
                "values(?,?,?)";
        for(salesDTO sales: acceptedList){
            String amount = sales.getAmount().replace(",","");
            jdbcTemplate.update(sql, sales.getShopID(), sales.getSoldDate(), amount);
        }
    }

    public

}
