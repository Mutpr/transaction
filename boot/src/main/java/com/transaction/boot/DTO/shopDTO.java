package com.transaction.boot.DTO;

import com.opencsv.bean.CsvBindByName;
import com.opencsv.bean.CsvDate;

import java.time.LocalDate;

public class shopDTO {

    public shopDTO() {
    }
    @CsvBindByName(column = "shop_id")
    private String shopID;

    @CsvBindByName(column = "shop_name")
    private String shopName;
    @CsvBindByName(column = "reg_date")
    @CsvDate("yyyy-MM-dd")
    private LocalDate regDate;

    public shopDTO(String shopID, String shopName, LocalDate regDate) {
        this.shopID = shopID;
        this.shopName = shopName;
        this.regDate = regDate;
    }

    public String getShopID() {
        return shopID;
    }

    public void setShopID(String shopID) {
        this.shopID = shopID;
    }

    public String getShopName() {
        return shopName;
    }

    public void setShopName(String shopName) {
        this.shopName = shopName;
    }

    public LocalDate getRegDate() {
        return regDate;
    }

    public void setRegDate(LocalDate regDate) {
        this.regDate = regDate;
    }
}
