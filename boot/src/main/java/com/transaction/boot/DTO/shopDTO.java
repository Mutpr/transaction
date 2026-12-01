package com.transaction.boot.DTO;

import com.opencsv.bean.CsvBindByName;
import com.opencsv.bean.CsvDate;

import java.util.Date;

public class shopDTO {

    public shopDTO() {
    }
    @CsvBindByName(column = "shop_id")
    private String shopID;

    @CsvBindByName(column = "shop_name")
    private String shopName;
    @CsvBindByName(column = "reg_date")
    @CsvDate("yyyy-MM-dd")
    private Date regDate;

    public shopDTO(String shopID, String shopName, Date regDate) {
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

    public Date getRegDate() {
        return regDate;
    }

    public void setRegDate(Date regDate) {
        this.regDate = regDate;
    }
}
