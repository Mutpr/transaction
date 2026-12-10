package com.transaction.boot.service;

import com.transaction.boot.DAO.ShopDAO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.Set;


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
        Object shop = result.get("shop");
        Object sales = result.get("sales");
        Object settlement = result.get("settlement");
        Object settlementRecovery = result.get("settlement-recovery");
    }

    @Transactional
    public void shopUpload(Map<String, Object> shop){
        Object shopList = shop.get("shop");
        System.out.println("shopList: "+shopList);
        Set<String> result = shopDAO.findAllShopIds();
        if(!result.isEmpty()){ //id에 중복값이 있으면 제외시키는 코드 만들어져야함(controller 참고)
            for(String id: result){
                System.out.println("id: "+id);
            }
        }else{ // 중복값 없으면 전부 shopDAO 통해서 insert 시킬수 있도록 해야함

        }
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
