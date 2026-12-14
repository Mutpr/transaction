package com.transaction.boot.controller;

import com.transaction.boot.DAO.SalesDAO;
import com.transaction.boot.DAO.ShopDAO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class DataReadController {
    private final SalesDAO salesDAO;
    private final ShopDAO shopDAO;
    public DataReadController(SalesDAO salesDAO, ShopDAO shopDAO){
        this.salesDAO = salesDAO;
        this.shopDAO = shopDAO;
    }

    @GetMapping("/api/shops")
    public List<String> getShopList(){
        List<String> salesList = shopDAO.findAllShopIds();
        return salesList;
    }
}
