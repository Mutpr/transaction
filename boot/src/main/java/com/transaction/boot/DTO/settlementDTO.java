package com.transaction.boot.DTO;

import java.util.Date;

public class settlementDTO {
    private int settleID;
    private String shopID;
    private String transID;
    private Date settledDate;
    private int amount;

    public settlementDTO(int settleID, String shopID, String transID, Date settledDate, int amount) {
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

    public Date getSettledDate() {
        return settledDate;
    }

    public void setSettledDate(Date settledDate) {
        this.settledDate = settledDate;
    }

    public int getAmount() {
        return amount;
    }

    public void setAmount(int amount) {
        this.amount = amount;
    }
}
