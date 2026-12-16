package com.transaction.boot.service;

import com.transaction.boot.DAO.SettlementDAO;
import com.transaction.boot.DAO.SettlementRecoveryDAO;
import org.springframework.stereotype.Service;

@Service
public class SettlementService {
    private SettlementDAO settlementDAO;
    private SettlementRecoveryDAO settlementRecoveryDAO;
    public SettlementService(SettlementDAO settlementDAO, SettlementRecoveryDAO settlementRecoveryDAO){
        this.settlementDAO = settlementDAO;
        this.settlementRecoveryDAO = settlementRecoveryDAO;
    }

    //실제 거래 금액보다 정산 금액이 큰지 아닌지 판별하는 메소드
    public boolean isValidAmount(String salesID, String amount, long pendingInFile) {
        long adj      = Long.parseLong(amount.replace(",", "").trim());
        long sales    = settlementDAO.findSalesAmount(salesID);
        long settled  = settlementDAO.sumSettledAmount(salesID);
        long recovered = settlementRecoveryDAO.sumRecoveredAmount(salesID);   // 추가 정산 합계도 포함
        return settled + recovered + pendingInFile + adj <= sales;
    }
}
