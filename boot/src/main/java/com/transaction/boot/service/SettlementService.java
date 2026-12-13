package com.transaction.boot.service;

import com.transaction.boot.DAO.SettlementDAO;
import org.springframework.stereotype.Service;

@Service
public class SettlementService {
    private SettlementDAO settlementDAO;
    public SettlementService(SettlementDAO settlementDAO){
        this.settlementDAO = settlementDAO;
    }

    //실제 거래 금액보다 정산 금액이 큰지 아닌지 판별하는 메소드
    public boolean isValidAmount(String shopID, String amount) {
        if (amount == null || amount.isBlank()) return false;
        long totalAmount = settlementDAO.calSalesMoney(shopID.trim());
        long settledAmount;
        try {
            settledAmount = Long.parseLong(amount.trim().replace(",", ""));
        } catch (NumberFormatException e) {
            return false;
        }
        return settledAmount >= 0 && totalAmount >= settledAmount;
    }
}
