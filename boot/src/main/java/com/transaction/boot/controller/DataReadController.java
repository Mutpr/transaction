package com.transaction.boot.controller;

import com.transaction.boot.DAO.SalesDAO;
import com.transaction.boot.DAO.ShopDAO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
public class DataReadController {
    private final SalesDAO salesDAO;
    private final ShopDAO shopDAO;
    public DataReadController(SalesDAO salesDAO, ShopDAO shopDAO){
        this.salesDAO = salesDAO;
        this.shopDAO = shopDAO;
    }

    @GetMapping("/api/shop")
    public List<String> getShopListByMonth(@RequestParam("month") String month){
        return shopDAO.findShopIdsByMonth(month);
    }

    @GetMapping("/api/months")
    public List<Map<String, String>> getMonthList(){
        List<String> sqlResult = salesDAO.getAccessibleMonth();
        List<Map<String, String>> result = new ArrayList<>();
        for(String item: sqlResult){
            Map<String, String> month = new HashMap<>();
            month.put("value", item);
            result.add(month);
        }
        return result;
    }
    @GetMapping("/api/sales")
    public List<Map<String, Object>> getSalesStatus(@RequestParam("month") String month){
        return salesDAO.findSalesStatus(month);
    }

}
