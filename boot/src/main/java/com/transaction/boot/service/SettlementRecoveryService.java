package com.transaction.boot.service;


import com.transaction.boot.DAO.SettlementRecoveryDAO;
import org.springframework.stereotype.Service;

@Service
public class SettlementRecoveryService {
    private final SettlementRecoveryDAO settlementRecoveryDAO;
    public SettlementRecoveryService(SettlementRecoveryDAO settlementRecoveryDAO){
        this.settlementRecoveryDAO = settlementRecoveryDAO;
    }
    public boolean isValidRecoveryAmount(String salesID, String amount, long pendingInFile) {
        long adjAmount;
        try {
            adjAmount = Long.parseLong(amount.trim().replace(",", ""));
        } catch (NumberFormatException e) {
            return false;
        }
        long salesAmount = settlementRecoveryDAO.findSalesAmount(salesID);
        long settled     = settlementRecoveryDAO.sumSettledAmount(salesID);
        long recovered   = settlementRecoveryDAO.sumRecoveredAmount(salesID);

        return settled + recovered + pendingInFile + adjAmount <= salesAmount;
    }
}
