package com.transaction.boot.controller;

import com.transaction.boot.DAO.ShopDAO;
import com.transaction.boot.DTO.salesDTO;
import com.transaction.boot.DTO.settlementDTO;
import com.transaction.boot.DTO.settlementRecoveryDTO;
import com.transaction.boot.DTO.shopDTO;
import com.transaction.boot.service.CSVReadService;
import com.transaction.boot.service.CSVUploadService;
import com.transaction.boot.service.CsvValidationService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;

@RestController
@RequestMapping("/api")
public class CSVReadController {
    private final CSVReadService csvReadService;
    private final CSVUploadService csvUploadService;
    private final ShopDAO shopDAO;

    public CSVReadController(CSVReadService csvReadService, CSVUploadService csvUploadService
                                , ShopDAO shopDAO) {
        this.csvReadService = csvReadService;
        this.csvUploadService = csvUploadService;
        this.shopDAO = shopDAO;
    }

    //한꺼번에 다 upload할 때
    @PostMapping("/upload")
    public Map<String, Map<String, Object>> uploadAll(
            @RequestParam("shop") MultipartFile shopFile
            , @RequestParam("sales") MultipartFile salesFile
            , @RequestParam("settlement") MultipartFile settlementFile
            , @RequestParam("settlement-recovery") MultipartFile settlementRecoveryFile
    ) throws Exception {
        Map<String, Map<String, Object>> result = new HashMap<>();

        result.put("shop-data",uploadShopFile(shopFile));
        result.put("sales-data",uploadSaleFile(salesFile));
        result.put("settlement-data", uploadSettlementFile(settlementFile));
        result.put("settlement-recovery-data",uploadSettlementRecoveryFile(settlementRecoveryFile));

        csvUploadService.upload(result);
        return result;
    }


    @PostMapping("/upload/shops")
    //사업장 파일 업로드
    public Map<String, Object> uploadShopFile(@RequestParam("shop") MultipartFile shopsFile) throws Exception {
        List<shopDTO> shops = csvReadService.readCSVByHeader(shopsFile, shopDTO.class);

        Set<String> ids = new HashSet<>();
        Set<String> existingIds = new HashSet<>(shopDAO.findAllShopIds());

        List<shopDTO> uploadableShops = new ArrayList<>(); // 업로드 가능한 목록 리스트
        List<Map<String, String>> nonUploadableShops = new ArrayList<>(); // 업로드 불가능한 목록 리스트

        Map<String, Object> result = new LinkedHashMap<>();

        for (int i=0; i<shops.size(); i++) {
            shopDTO shop = shops.get(i);
            if (shop == null) {
                continue;
            }

            String shopId = shop.getShopID();
            String shopName = shop.getShopName();
            String shopRegDate = shop.getRegDate();

            Map<String, String> rejectedRow = new HashMap<>();
            rejectedRow.put("row", String.valueOf(i + 2)); // 첫 줄이 헤더인 경우
            rejectedRow.put("shopId", shopId == null ? "" : shopId);

            boolean isValidShopID = CsvValidationService.isValidShopIdFormat(shopId); // shopID 유효한지 검사
            boolean isValidDate = CsvValidationService.isValidRegDateFormat(shopRegDate); // regDate 유효한지 검사

            /**
            shopID, name, regDate 없는것부터 먼저 처리 후
            shopID 예외값 처리 1. shop-000x 형태 아닌 경우(정규식) 2. shopID 중복(set 이용)
             **/
            if (shopId.isBlank()
                    || shopName == null
                    || shopName.isBlank()
                    || shopRegDate == null
                    || shopRegDate.isBlank()
                    || !isValidShopID
                    || !isValidDate
                    || existingIds.contains(shopId)) {
                Map<String, String> shopList = new HashMap<>();
                shopList.put("row", String.valueOf(i+2));
                shopList.put("shopId", shop.getShopID());
                //ID 자체가 없는 경우
                if(shopId.isBlank()){
                    shopList.put("reason", "아이디 누락");
                }
                //유효하지 않은 아이디인 경우
                else if(!isValidShopID){
                    shopList.put("reason", "유효하지 않은 아이디");
                }
                //유효하지 않은 날짜인 경우
                else if(!isValidDate){
                    shopList.put("reason", "유효하지 않은 날짜");
                }
                //DB에 이미 존재하는 ID인 경우
                else if(existingIds.contains(shopId)){
                    shopList.put("reason", "DB에 이미 존재하는 아이디");
                }
                nonUploadableShops.add(shopList);
                continue; // 이 행 전체를 제외하고 다음 행 처리
            }

            // 앞의 검증을 통과한 ID만 확인하고, 이 줄에서 딱 한 번 호출
            if (!ids.add(shopId)) {
                rejectedRow.put("reason", "중복된 아이디");
                nonUploadableShops.add(rejectedRow);
                continue;
            }
            uploadableShops.add(shop);

            result.put("accepted", uploadableShops);
            result.put("rejected", nonUploadableShops);
        }
        csvUploadService.insertShops(uploadableShops);
        //insert 문 추가
        return result;
    }

    @PostMapping("/upload/sales")
    //사업장 파일 업로드
    public Map<String, Object> uploadSaleFile(@RequestParam("sales") MultipartFile salesFile) throws Exception {
        List<salesDTO> sales = csvReadService.readCSVByHeader(salesFile, salesDTO.class);
        Set<String> ids = new HashSet<>();

        List<salesDTO> uploadableSales = new ArrayList<>(); // 업로드 가능한 목록 리스트
        List<Map<String, String>> nonUploadableSales = new ArrayList<>(); // 업로드 불가능한 목록 리스트

        Map<String, Object> result = new LinkedHashMap<>();


        for (int i=0; i<sales.size(); i++) {
            salesDTO sale = sales.get(i);
            if (sale == null) {
                continue;
            }

            String soldDate = sale.getSoldDate();
            String transID = sale.getTransID();
            String shopID = sale.getShopID();
            String amount = sale.getAmount();

            Map<String, String> rejectedRow = new HashMap<>();
            rejectedRow.put("row", String.valueOf(i + 2)); // 첫 줄이 헤더인 경우

            boolean isValidDate = CsvValidationService.isValidRegDateFormat(soldDate);
            boolean isValidAmount = CsvValidationService.isValidAmountFormat(amount);
            boolean isValidTransID = CsvValidationService.isValidTransID(transID);
            boolean isValidShopID = CsvValidationService.isValidShopIdFormat(shopID);
            /**
             shopID, name, regDate 없는것부터 먼저 처리 후
             shopID 예외값 처리 1. shop-000x 형태 아닌 경우(정규식) 2. shopID 중복(set 이용)
             **/
            if (soldDate.isBlank()|| transID.isBlank()||shopID.isBlank()
                    || !isValidDate || !isValidAmount || !isValidTransID || !isValidShopID) {
                Map<String, String> salesList = new HashMap<>();
                salesList.put("row", String.valueOf(i+2));
                //transID 자체가 없는 경우
                if(transID.isBlank()){
                    salesList.put("reason", "transID 누락");
                //shopID 없는 경우(후에 오라클 데이터 넣으면서 추가)
                //날짜 데이터 오류
                }else if(!isValidDate){
                    salesList.put("reason", "유효하지 않은 날짜");
                //금액 데이터 오류
                }else if(!isValidAmount){
                    salesList.put("reason", "유효하지 않은 금액");
                //shopID 누락
                } else if (shopID.isBlank()) {
                    salesList.put("reason", "shopID 누락");
                //transID 형식 오류
                } else if (!isValidTransID) {
                    salesList.put("reason", "transID 형식 오류");
                }else if (!isValidShopID){
                    salesList.put("reason", "shopID 형식 오류");
                }
                nonUploadableSales.add(salesList);
                continue; // 이 행 전체를 제외하고 다음 행 처리
            }

            // 앞의 검증을 통과한 ID만 확인하고, 이 줄에서 딱 한 번 호출
            //transID 중복
            if (!ids.add(transID)) {
                rejectedRow.put("reason", "중복된 아이디");
                nonUploadableSales.add(rejectedRow);
                continue;
            }
            uploadableSales.add(sale);
        }

        result.put("accepted", uploadableSales);
        result.put("rejected", nonUploadableSales);

        return result;
    }

    @PostMapping("/upload/settlement")
    public Map<String, Object> uploadSettlementFile (@RequestParam("settlement") MultipartFile settlementFile) throws Exception {
        List<settlementDTO> settlements = csvReadService.readCSVByHeader(settlementFile, settlementDTO.class);
        Set<String> ids = new HashSet<>();

        List<settlementDTO> uploadableSettlement = new ArrayList<>(); // 업로드 가능한 목록 리스트
        List<Map<String, String>> nonUploadableSettlement = new ArrayList<>(); // 업로드 불가능한 목록 리스트

        Map<String, Object> result = new LinkedHashMap<>();

        for (int i=0; i<settlements.size(); i++) {
            settlementDTO settlement = settlements.get(i);
            if (settlement == null) {
                continue;
            }

            String shopID = settlement.getShopID();
            String transID = settlement.getTransID();
            String settledDate = settlement.getSettledDate();
            String amount = settlement.getAmount();

            boolean isValidSettleDate = CsvValidationService.isValidRegDateFormat(settledDate);
            boolean isValidShopID = CsvValidationService.isValidShopIdFormat(shopID);
            boolean isValidTransID = CsvValidationService.isValidTransID(transID);
            boolean isValidAmount = CsvValidationService.isValidAmountFormat(amount);

            //기본값 검증
            if(shopID.isBlank() || transID.isBlank() || settledDate.isBlank() || amount.isBlank()
                    || !isValidSettleDate ||!isValidShopID || !isValidTransID || !isValidAmount){
                Map<String, String> settlementList = new HashMap<>();
                settlementList.put("row", String.valueOf(i+2));
                if(shopID.isBlank()){
                    settlementList.put("reason","shopID 누락");
                }else if(transID.isBlank()){
                    settlementList.put("reason","transID 누락");
                } else if(settledDate.isBlank()){
                    settlementList.put("reason","settledDate 누락");
                }else if(amount.isBlank()){
                    settlementList.put("reason","금액 누락");
                } else if(!isValidSettleDate){
                    settlementList.put("reason","날짜 형식 오류");
                }else if(!isValidShopID){
                    settlementList.put("reason", "상점 ID 형식 오류");
                }else if(!isValidTransID){
                    settlementList.put("reason", "거래 ID 형식 오류");
                }else if(!isValidAmount){
                    settlementList.put("reason", "금액 데이터 오류");
                }
                //상점데이터랑 매치 데이터 없는 경우 오라클 추가하고 넣어야됨
                //거래데이터랑 매치 데이터 없는 경우 오라클 추가하고 넣어야됨
                //거래데이터(sales) 보다 큰 숫자 안 나와야 함 (서비스로 빼서 추가)
                nonUploadableSettlement.add(settlementList);
                continue; // 이 행 전체를 제외하고 다음 행 처리
            }

            uploadableSettlement.add(settlement);
        }

        result.put("accepted", uploadableSettlement);
        result.put("accepted-rows", uploadableSettlement.size());
        result.put("rejected", nonUploadableSettlement);
        result.put("rejected-rows", nonUploadableSettlement.size());

        return result;
    }

    @PostMapping("/upload/settlement-recovery")
    public Map<String, Object> uploadSettlementRecoveryFile (@RequestParam("settlement-recovery") MultipartFile settlementRecoveryFile) throws Exception {
        List<settlementRecoveryDTO> settlementRecoveries = csvReadService.readCSVByHeader(settlementRecoveryFile, settlementRecoveryDTO.class);
        Set<String> ids = new HashSet<>();

        List<settlementRecoveryDTO> uploadableSettlementRecovery = new ArrayList<>(); // 업로드 가능한 목록 리스트
        List<Map<String, String>> nonUploadableSettlementRecovery = new ArrayList<>(); // 업로드 불가능한 목록 리스트

        Map<String, Object> result = new LinkedHashMap<>();

        for (int i=0; i<settlementRecoveries.size(); i++) {
            settlementRecoveryDTO settlementRecovery = settlementRecoveries.get(i);
            if (settlementRecovery == null) {
                continue;
            }

            String shopID = settlementRecovery.getShopID();
            String transID = settlementRecovery.getTransID();
            String settledDate = settlementRecovery.getSettledDate();
            String amount = settlementRecovery.getAdjAmount();

            boolean isValidSettleDate = CsvValidationService.isValidRegDateFormat(settledDate);
            boolean isValidShopID = CsvValidationService.isValidShopIdFormat(shopID);
            boolean isValidTransID = CsvValidationService.isValidTransID(transID);
            boolean isValidAmount = CsvValidationService.isValidAmountFormat(amount);

            //기본값 검증
            if(shopID == null || shopID.isBlank() ||
                    transID == null || transID.isBlank() ||
                    settledDate == null ||settledDate.isBlank() ||
                    amount == null || amount.isBlank() ||
                    !isValidSettleDate ||
                    !isValidShopID ||
                    !isValidTransID ||
                    !isValidAmount){
                Map<String, String> settlementList = new HashMap<>();
                settlementList.put("row", String.valueOf(i+2));
                if(shopID.isBlank()){
                    settlementList.put("reason","shopID 누락");
                }else if(transID.isBlank()){
                    settlementList.put("reason","transID 누락");
                } else if(settledDate.isBlank()){
                    settlementList.put("reason","settledDate 누락");
                }else if(amount.isBlank()){
                    settlementList.put("reason","금액 누락");
                } else if(!isValidSettleDate){
                    settlementList.put("reason","날짜 형식 오류");
                }else if(!isValidShopID){
                    settlementList.put("reason", "상점 ID 형식 오류");
                }else if(!isValidTransID){
                    settlementList.put("reason", "거래 ID 형식 오류");
                }else if(!isValidAmount){
                    settlementList.put("reason", "금액 데이터 오류");
                }
                //상점 데이터랑 매치 데이터 없는 경우 오라클 추가하고 넣어야 됨
                //거래 데이터랑 매치 데이터 없는 경우 오라클 추가하고 넣어야 됨
                //정산 데이터랑 매치 데이터 없는 경우 오라클 추가하고 넣어야 됨
                // 정산(settlement) 데이터와 추가정산(settlement-recovery) 데이터 더했을때 거래(sales) 데이터보다 숫자 크지 않아야 함(서비스로 추가)
                nonUploadableSettlementRecovery.add(settlementList);
                continue; // 이 행 전체를 제외하고 다음 행 처리
            }

            uploadableSettlementRecovery.add(settlementRecovery);
        }

        result.put("accepted", uploadableSettlementRecovery);
        result.put("accepted-rows", uploadableSettlementRecovery.size());
        result.put("rejected", nonUploadableSettlementRecovery);
        result.put("rejected-rows", nonUploadableSettlementRecovery.size());

        return result;
    }
}