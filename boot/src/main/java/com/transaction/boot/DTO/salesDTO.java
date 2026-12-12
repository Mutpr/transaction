package com.transaction.boot.DTO;

import com.opencsv.bean.CsvBindByName;

public class salesDTO {

    public salesDTO() {
    }

    private int salesID;
    @CsvBindByName(column = "sold_at")
    private String soldDate;
    @CsvBindByName(column = "shop_id")
    private String shopID;
    @CsvBindByName(column = "gross_amount")
    private String amount;

    public salesDTO(int salesID, String soldDate, String shopID, String amount) {
        this.salesID = salesID;
        this.soldDate = soldDate;
        this.shopID = shopID;
        this.amount = amount;
    }

    public salesDTO(int salesID) {
        this.salesID = salesID;
    }

    public int getSalesID() {
        return salesID;
    }

    public void setSalesID(int salesID) {
        this.salesID = salesID;
    }

    public String getSoldDate() {
        return soldDate;
    }

    public void setSoldDate(String soldDate) {
        this.soldDate = soldDate;
    }

    public String getShopID() {
        return shopID;
    }

    public void setShopID(String shopID) {
        this.shopID = shopID;
    }

    public String getAmount() {
        return amount;
    }

    public void setAmount(String amount) {
        this.amount = amount;
    }
}
