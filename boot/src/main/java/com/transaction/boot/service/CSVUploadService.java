package com.transaction.boot.service;

import com.transaction.boot.DAO.ShopDAO;
import com.transaction.boot.DTO.shopDTO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;


//업로드전 2차 검증작업
@Service
public class CSVUploadService {
    private final CSVReadService csvReadService;
    private final ShopDAO shopDAO;

    public CSVUploadService(CSVReadService csvReadService, ShopDAO shopDAO) {
        this.csvReadService = csvReadService;
        this.shopDAO = shopDAO;
    }
    @Transactional
    public void upload(Map<String, Map<String, Object>> result){
        Map<String, Object> shop = result.get("shop");
        Map<String, Object> sales = result.get("sales");
        Map<String, Object> settlement = result.get("settlement");
        Map<String, Object> settlementRecovery = result.get("settlement-recovery");
    }

    @Transactional
    public List<Map<String, String>> shopUpload(List<shopDTO> uploadableShops){
        List<String> result = shopDAO.findAllShopIds();
        List<Map<String, String>> nonUploadableShops = new ArrayList<>();
        for(int i=0; i<uploadableShops.size(); i++){
            shopDTO shop = uploadableShops.get(i);
        }
        for(String row: result){
            System.out.println(row);
        }
        return nonUploadableShops;
    }


    @Transactional
    public void salesUpload(Map<String, Map<String, Object>> shop){

    }

    @Transactional
    public void settlementUpload(Map<String, Map<String, Object>> shop){
        //settlementService 에서 작업해야할 거 있음
    }

    public void settlementRecoveryupload(Map<String, Map<String, Object>> shop){
        //settlementRecoveryService에서 작업해야할 거 있음
    }


}
