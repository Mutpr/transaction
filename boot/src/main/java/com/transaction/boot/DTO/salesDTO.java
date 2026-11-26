package com.transaction.boot.DTO;

import com.opencsv.bean.CsvBindByName;
import com.opencsv.bean.CsvDate;

import java.util.Date;

public class salesDTO {

    public salesDTO() {
    }

    private int salesID;
    @CsvBindByName(column = "transaction_id")
    private String transID;
    @CsvBindByName(column = "sold_at")
    @CsvDate("yyyy-MM-dd")
    private Date soldDate;
    @CsvBindByName(column = "shop_id")
    private String shopID;
    @CsvBindByName(column = "gross_amount")
    private int amount;

    public salesDTO(int salesID, String transID, Date soldDate, String shopID, int amount) {
        this.salesID = salesID;
        this.transID = transID;
        this.soldDate = soldDate;
        this.shopID = shopID;
        this.amount = amount;
    }

    public salesDTO(int salesID) {
        this.salesID = salesID;
    }

    public salesDTO(String transID) {
        this.transID = transID;
    }

    public salesDTO(Date soldDate) {
        this.soldDate = soldDate;
    }

    public int getSalesID() {
        return salesID;
    }

    public void setSalesID(int salesID) {
        this.salesID = salesID;
    }

    public String getTransID() {
        return transID;
    }

    public void setTransID(String transID) {
        this.transID = transID;
    }

    public Date getSoldDate() {
        return soldDate;
    }

    public void setSoldDate(Date soldDate) {
        this.soldDate = soldDate;
    }

    public String getShopID() {
        return shopID;
    }

    public void setShopID(String shopID) {
        this.shopID = shopID;
    }

    public int getAmount() {
        return amount;
    }

    public void setAmount(int amount) {
        this.amount = amount;
    }
}
