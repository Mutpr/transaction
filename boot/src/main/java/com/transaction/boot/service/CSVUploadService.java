package com.transaction.boot.service;

import com.transaction.boot.DAO.SalesDAO;
import com.transaction.boot.DAO.SettlementDAO;
import com.transaction.boot.DAO.SettlementRecoveryDAO;
import com.transaction.boot.DAO.ShopDAO;
import com.transaction.boot.DTO.salesDTO;
import com.transaction.boot.DTO.settlementDTO;
import com.transaction.boot.DTO.settlementRecoveryDTO;
import com.transaction.boot.DTO.shopDTO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;


//업로드전 2차 검증작업
@Service
public class CSVUploadService {
    private final CSVReadService csvReadService;
    private final ShopDAO shopDAO;
    private final SalesDAO salesDAO;
    private final SettlementDAO settlementDAO;
    private final SettlementRecoveryDAO settlementRecoveryDAO;

    public CSVUploadService(CSVReadService csvReadService
                            , ShopDAO shopDAO, SalesDAO salesDAO, SettlementDAO settlementDAO
                            , SettlementRecoveryDAO settlementRecoveryDAO) {
        this.csvReadService = csvReadService;
        this.shopDAO = shopDAO;
        this.salesDAO = salesDAO;
        this.settlementDAO = settlementDAO;
        this.settlementRecoveryDAO = settlementRecoveryDAO;
    }
    @Transactional
    public void upload(Map<String, Map<String, Object>> result){
        Map<String, Object> shop = result.get("shop");
        Map<String, Object> sales = result.get("sales");
        Map<String, Object> settlement = result.get("settlement");
        Map<String, Object> settlementRecovery = result.get("settlement-recovery");
    }
    @Transactional
    public void insertShops(List<shopDTO> shops) {
        if (!shops.isEmpty()) {
            shopDAO.insertShops(shops);
        }
    }


    @Transactional
    public void insertSales(List<salesDTO> sales){
        if(!sales.isEmpty()){
            salesDAO.insertSales(sales);
        }
    }

    @Transactional
    public void insertSettlement(List<settlementDTO>settlement){
        if(!settlement.isEmpty()){
            settlementDAO.insertSettlement(settlement);
        }
    }

    @Transactional
    public void settlementRecoveryupload(List<settlementRecoveryDTO> settlementRecovery){
        if(!settlementRecovery.isEmpty()){
            settlementRecoveryDAO.insertSettlementRecovery(settlementRecovery);
        }
    }


}
