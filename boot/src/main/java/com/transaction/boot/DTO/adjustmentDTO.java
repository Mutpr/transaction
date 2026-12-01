package com.transaction.boot.DTO;

import com.opencsv.bean.CsvBindByName;
import com.opencsv.bean.CsvDate;

import java.util.Date;

public class adjustmentDTO {

    public adjustmentDTO() {
    }
    private int adjID;
    @CsvBindByName(column = "shop_id")
    private String shopID;
    @CsvBindByName(column = "transaction_id")
    private String transID;

    @CsvBindByName(column = "settled_at")
    @CsvDate("yyyy-MM-dd")
    private Date settleDate;

    @CsvBindByName(column = "gross_amount")
    private int adjAmount;

    public adjustmentDTO(int adjID, String shopID, String transID, Date settleDate, int adjAmount) {
        this.adjID = adjID;
        this.shopID = shopID;
        this.transID = transID;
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

    public String getTransID() {
        return transID;
    }

    public void setTransID(String transID) {
        this.transID = transID;
    }

    public Date getSettleDate() {
        return settleDate;
    }

    public void setSettleDate(Date settleDate) {
        this.settleDate = settleDate;
    }

    public int getAdjAmount() {
        return adjAmount;
    }

    public void setAdjAmount(int adjAmount) {
        this.adjAmount = adjAmount;
    }
}
