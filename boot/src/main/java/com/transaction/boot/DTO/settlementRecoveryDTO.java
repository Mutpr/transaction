package com.transaction.boot.DTO;

import com.opencsv.bean.CsvBindByName;

public class settlementRecoveryDTO {

    public settlementRecoveryDTO() {
    }
    private int adjID;
    @CsvBindByName(column = "shop_id")
    private String shopID;
    @CsvBindByName(column = "sales_id")
    private String salesID;

    @CsvBindByName(column = "settled_at")
    private String settleDate;

    @CsvBindByName(column = "amount")
    private String adjAmount;

    public settlementRecoveryDTO(int adjID, String shopID, String salesID, String settleDate, String adjAmount) {
        this.adjID = adjID;
        this.shopID = shopID;
        this.salesID = salesID;
        this.settleDate = settleDate;
        this.adjAmount = adjAmount;
    }

    public int getAdjID() {
        return adjID;
    }

    public void setAdjID(int adjID) {
        this.adjID = adjID;
    }

    public String getShopID() {
        return shopID;
    }

    public void setShopID(String shopID) {
        this.shopID = shopID;
    }

    public String getSalesID() {
        return salesID;
    }

    public void setSalesID(String transID) {
        this.salesID = transID;
    }

    public String getSettledDate() {
        return settleDate;
    }

    public void setSettledDate(String settleDate) {
        this.settleDate = settleDate;
    }

    public String getAdjAmount() {
        return adjAmount;
    }

    public void setAdjAmount(String adjAmount) {
        this.adjAmount = adjAmount;
    }
}
