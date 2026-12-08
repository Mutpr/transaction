package com.transaction.boot.DTO;

import com.opencsv.bean.CsvBindByName;

public class settlementDTO {

    public settlementDTO() {
    }
    private int settleID;
    @CsvBindByName(column = "shop_id")
    private String shopID;
    @CsvBindByName(column = "transaction_id")
    private String transID;
    @CsvBindByName(column = "settled_at")
    private String settledDate;
    @CsvBindByName(column = "amount")
    private String amount;

    public settlementDTO(int settleID, String shopID, String transID, String settledDate, String amount) {
        this.settleID = settleID;
        this.shopID = shopID;
        this.transID = transID;
        this.settledDate = settledDate;
        this.amount = amount;
    }

    public int getSettleID() {
        return settleID;
    }

    public void setSettleID(int settleID) {
        this.settleID = settleID;
    }

    public String getShopID() {
        return shopID;
    }

    public void setShopID(String shopID) {
        this.shopID = shopID;
    }

    public String getTransID() {
        return transID;
    }

    public void setTransID(String transID) {
        this.transID = transID;
    }

    public String getSettledDate() {
        return settledDate;
    }

    public void setSettledDate(String settledDate) {
        this.settledDate = settledDate;
    }

    public String getAmount() {
        return amount;
    }

    public void setAmount(String amount) {
        this.amount = amount;
    }
}
