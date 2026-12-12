package com.transaction.boot.service;

import com.transaction.boot.DAO.SalesDAO;
import com.transaction.boot.DAO.ShopDAO;
import com.transaction.boot.DTO.salesDTO;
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

    public CSVUploadService(CSVReadService csvReadService, ShopDAO shopDAO, SalesDAO salesDAO) {
        this.csvReadService = csvReadService;
        this.shopDAO = shopDAO;
        this.salesDAO = salesDAO;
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
    public void settlementUpload(Map<String, Map<String, Object>> shop){
        //settlementService 에서 작업해야할 거 있음
    }

    public void settlementRecoveryupload(Map<String, Map<String, Object>> shop){
        //settlementRecoveryService에서 작업해야할 거 있음
    }


}
