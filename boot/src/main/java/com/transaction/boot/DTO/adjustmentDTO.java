package com.transaction.boot.DTO;

public class adjustmentDTO {
    private int adjID;
    private int settleID;
    private int transID;
    private int adjAmount;


    public adjustmentDTO(int adjID, int settleID, int transID, int adjAmount) {
        this.adjID = adjID;
        this.settleID = settleID;
        this.transID = transID;
        this.adjAmount = adjAmount;
    }

    public int getAdjID() {
        return adjID;
    }

    public void setAdjID(int adjID) {
        this.adjID = adjID;
    }

    public int getSettleID() {
        return settleID;
    }

    public void setSettleID(int settleID) {
        this.settleID = settleID;
    }

    public int getTransID() {
        return transID;
    }

    public void setTransID(int transID) {
        this.transID = transID;
    }

    public int getAdjAmount() {
        return adjAmount;
    }

    public void setAdjAmount(int adjAmount) {
        this.adjAmount = adjAmount;
    }
}
