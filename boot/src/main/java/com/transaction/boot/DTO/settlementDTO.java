package com.transaction.boot.DTO;

import com.opencsv.bean.CsvBindByName;
import com.opencsv.bean.CsvDate;

import java.time.LocalDate;

public class settlementDTO {

    public settlementDTO() {
    }
    private int settleID;
    @CsvBindByName(column = "shop_id")
    private String shopID;
    @CsvBindByName(column = "transaction_id")
    private String transID;
    @CsvBindByName(column = "settled_at")
    @CsvDate("yyyy-MM-dd")
    private LocalDate settledDate;
    @CsvBindByName(column = "gross_amount")
    private int amount;

    public settlementDTO(int settleID, String shopID, String transID, LocalDate settledDate, int amount) {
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

    public LocalDate getSettledDate() {
        return settledDate;
    }

    public void setSettledDate(LocalDate settledDate) {
        this.settledDate = settledDate;
    }

    public int getAmount() {
        return amount;
    }

    public void setAmount(int amount) {
        this.amount = amount;
    }
}
