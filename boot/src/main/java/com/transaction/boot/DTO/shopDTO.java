package com.transaction.boot.DTO;

import java.util.Date;

public class shopDTO {
    private String shopID;
    private String shopName;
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
