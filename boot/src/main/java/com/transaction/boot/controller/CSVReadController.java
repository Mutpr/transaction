package com.transaction.boot.controller;

import com.transaction.boot.DAO.SalesDAO;
import com.transaction.boot.DAO.SettlementDAO;
import com.transaction.boot.DAO.SettlementRecoveryDAO;
import com.transaction.boot.DAO.ShopDAO;
import com.transaction.boot.DTO.salesDTO;
import com.transaction.boot.DTO.settlementDTO;
import com.transaction.boot.DTO.settlementRecoveryDTO;
import com.transaction.boot.DTO.shopDTO;
import com.transaction.boot.service.*;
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
    private final SalesDAO salesDAO;
    private final SettlementDAO settlementDAO;
    private final SettlementService settlementService;
    private final SettlementRecoveryDAO settlementRecoveryDAO;
    private final SettlementRecoveryService settlementRecoveryService;

    public CSVReadController(CSVReadService csvReadService, CSVUploadService csvUploadService
                                , SettlementRecoveryService settlementRecoveryService
                                , ShopDAO shopDAO, SalesDAO salesDAO
                                , SettlementDAO settlementDAO, SettlementService settlementService, SettlementRecoveryDAO settlementRecoveryDAO) {
        this.csvReadService = csvReadService;
        this.csvUploadService = csvUploadService;
        this.settlementRecoveryService = settlementRecoveryService;
        this.shopDAO = shopDAO;
        this.salesDAO = salesDAO;
        this.settlementDAO = settlementDAO;
        this.settlementService = settlementService;
        this.settlementRecoveryDAO = settlementRecoveryDAO;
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

        Set<String> shopIds = salesDAO.findAllShopIds(); //여기서 shopid 목록 찾은거 accept로 넘어가야함

        List<salesDTO> uploadableSales = new ArrayList<>(); // 업로드 가능한 목록 리스트
        List<Map<String, String>> nonUploadableSales = new ArrayList<>(); // 업로드 불가능한 목록 리스트

        Map<String, Object> result = new LinkedHashMap<>();

        for (int i=0; i<sales.size(); i++) {
            salesDTO sale = sales.get(i);
            if (sale == null) {
                continue;
            }

            String soldDate = sale.getSoldDate();
            String shopID = sale.getShopID();
            String amount = sale.getAmount();

            Map<String, String> rejectedRow = new HashMap<>();
            rejectedRow.put("row", String.valueOf(i + 2)); // 첫 줄이 헤더인 경우

            boolean isValidDate = CsvValidationService.isValidRegDateFormat(soldDate);
            boolean isValidAmount = CsvValidationService.isValidAmountFormat(amount);
            boolean isValidShopID = CsvValidationService.isValidShopIdFormat(shopID);
            /**
             shopID, name, regDate 없는것부터 먼저 처리 후
             shopID 예외값 처리 1. shop-000x 형태 아닌 경우(정규식) 2. shopID 중복(set 이용)
             **/
            if (soldDate.isBlank()||shopID.isBlank()
                    || !isValidDate || !isValidAmount || !isValidShopID
                    || !shopIds.contains(shopID)){   // DB에 등록된 사업장 (1번만 조회).contains(shopID)) {
                Map<String, String> salesList = new HashMap<>();
                salesList.put("row", String.valueOf(i + 2));
                //transID 자체가 없는 경우
                //shopID 없는 경우(후에 오라클 데이터 넣으면서 추가)
                //날짜 데이터 오류
                if (!isValidDate) {
                    salesList.put("reason", "유효하지 않은 날짜");
                    //금액 데이터 오류
                } else if (!isValidAmount) {
                    salesList.put("reason", "유효하지 않은 금액");
                    //shopID 누락
                } else if (shopID.isBlank()) {
                    salesList.put("reason", "shopID 누락");
                    //transID 형식 오류
                } else if (!isValidShopID) {
                    salesList.put("reason", "shopID 형식 오류");
                    //없는 사업장 ID
                } else if(!shopIds.contains(shopID)){
                    salesList.put("reason", "없는 shop");
                }
                nonUploadableSales.add(salesList);
                continue; // 이 행 전체를 제외하고 다음 행 처리
            }
            uploadableSales.add(sale);
        }

        result.put("accepted", uploadableSales);
        result.put("accepted-count", uploadableSales.size());
        result.put("rejected", nonUploadableSales);
        result.put("rejected-count", nonUploadableSales.size());

        csvUploadService.insertSales(uploadableSales); //insert
        return result;
    }

    @PostMapping("/upload/settlement")
    public Map<String, Object> uploadSettlementFile (@RequestParam("settlement") MultipartFile settlementFile) throws Exception {
        List<settlementDTO> settlements = csvReadService.readCSVByHeader(settlementFile, settlementDTO.class);

        Set<String> salesList = new HashSet<>(settlementDAO.findAllsalesIds());
        Set<String> shopList = new HashSet<>(salesDAO.findAllShopIds());

        List<settlementDTO> uploadableSettlement = new ArrayList<>(); // 업로드 가능한 목록 리스트
        List<Map<String, String>> nonUploadableSettlement = new ArrayList<>(); // 업로드 불가능한 목록 리스트

        Map<String, Long> pendingSettlement = new HashMap<>();
        Map<String, Object> result = new LinkedHashMap<>();

        for (int i=0; i<settlements.size(); i++) {
            settlementDTO settlement = settlements.get(i);
            if (settlement == null) {
                continue;
            }

            String shopID = settlement.getShopID();
            String salesID = settlement.getSalesID();
            String settledDate = settlement.getSettledDate();
            String amount = settlement.getAmount();

            boolean isValidAmountFormat = CsvValidationService.isValidAmountFormat(amount);   // 기존 형식 검사

            long pending = (salesID == null) ? 0L : pendingSettlement.getOrDefault(salesID, 0L);
            boolean isValidSettleAmount = isValidAmountFormat
                    && CsvValidationService.isValidSalesID(salesID)
                    && settlementService.isValidAmount(salesID, amount, pending);

            // ★ 수정: 사유를 하나만 정하는 if-else 한 줄로 정리 (조건 목록과 사유 목록이 어긋나지 않게)
            String reason = null;
            if (isBlank(shopID)) {                                              // ★ 수정: null이어도 NPE 안 남
                reason = "shopID 누락";
            } else if (isBlank(salesID)) {
                reason = "transID 누락";
            } else if (isBlank(settledDate)) {
                reason = "settledDate 누락";
            } else if (isBlank(amount)) {
                reason = "금액 누락";
            } else if (!CsvValidationService.isValidRegDateFormat(settledDate)) {
                reason = "날짜 형식 오류";
            } else if (!CsvValidationService.isValidShopIdFormat(shopID)) {
                reason = "상점 ID 형식 오류";
            } else if (!CsvValidationService.isValidSalesID(salesID)) {
                reason = "거래 ID 형식 오류";
            } else if (!CsvValidationService.isValidAmountFormat(amount)) {
                reason = "금액 데이터 오류";
            } else if (!salesList.contains(salesID)) {                          // ★ 수정: shopID → salesID
                reason = "없는 거래 데이터";
            } else if (!shopList.contains(shopID)) {
                reason = "없는 사업장 데이터";
            } else if (!isValidSettleAmount) {      // ★ 수정: 형식 검사 통과 후에만 호출
                reason = "옳지 않은 정산 금액";
            }

            if (reason != null) {
                Map<String, String> settlementList = new LinkedHashMap<>();
                settlementList.put("row", String.valueOf(i+2));
                settlementList.put("reason", reason);
                nonUploadableSettlement.add(settlementList);
                continue; // 이 행 전체를 제외하고 다음 행 처리
            }
            uploadableSettlement.add(settlement);
            pendingSettlement.merge(salesID, Long.parseLong(amount.replace(",", "").trim()), Long::sum);
        }

        result.put("accepted", uploadableSettlement);
        result.put("accepted-rows", uploadableSettlement.size());
        result.put("rejected", nonUploadableSettlement);
        result.put("rejected-rows", nonUploadableSettlement.size());

        csvUploadService.insertSettlement(uploadableSettlement);

        return result;
    }

    // ★ 수정: 컨트롤러 클래스 안에 추가
    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    @PostMapping("/upload/settlement-recovery")
    public Map<String, Object> uploadSettlementRecoveryFile (@RequestParam("settlement-recovery") MultipartFile settlementRecoveryFile) throws Exception {
        List<settlementRecoveryDTO> settlementRecoveries = csvReadService.readCSVByHeader(settlementRecoveryFile, settlementRecoveryDTO.class);

        Set<String> shopList    = new HashSet<>(salesDAO.findAllShopIds());              // ★ [9]  사업장 목록
        Set<String> salesList   = new HashSet<>(settlementDAO.findAllsalesIds());        // ★ [10] 판매 ID 목록
        Set<String> settledList = settlementRecoveryDAO.findAllSettledSalesIds();                // ★ [11] 정산된 판매 ID 목록
        Map<String, Long> pendingRecovery = new HashMap<>();                             // ★ [12] 이번 파일에서 통과한 판매 ID별 누적액

        List<settlementRecoveryDTO> uploadableSettlementRecovery = new ArrayList<>();
        List<Map<String, String>> nonUploadableSettlementRecovery = new ArrayList<>(); // 업로드 불가능한 목록 리스트

        Map<String, Object> result = new LinkedHashMap<>();

        for (int i=0; i<settlementRecoveries.size(); i++) {
            settlementRecoveryDTO settlementRecovery = settlementRecoveries.get(i);
            if (settlementRecovery == null) {
                continue;
            }

            String shopID = settlementRecovery.getShopID();
            String salesID = settlementRecovery.getSalesID();
            String settledDate = settlementRecovery.getSettledDate();
            String amount = settlementRecovery.getAdjAmount();

            boolean isValidSettleDate = CsvValidationService.isValidRegDateFormat(settledDate);
            boolean isValidShopID = CsvValidationService.isValidShopIdFormat(shopID);
            boolean isValidSalesID = CsvValidationService.isValidSalesID(salesID);
            boolean isValidAmount = CsvValidationService.isValidAmountFormat(amount);

            boolean existsShop    = shopList.contains(shopID);                                // ★ [9]
            boolean existsSales   = salesList.contains(salesID);                              // ★ [10]
            boolean existsSettled = settledList.contains(salesID);                            // ★ [11]
            long pending = pendingRecovery.getOrDefault(salesID, 0L);
            boolean isValidRecovery = settlementRecoveryService.isValidRecoveryAmount(salesID, amount, pending);

            if(shopID == null || shopID.isBlank() ||
                    salesID == null || salesID.isBlank() ||
                    settledDate == null ||settledDate.isBlank() ||
                    amount == null || amount.isBlank() ||
                    !isValidSettleDate ||
                    !isValidShopID ||
                    !isValidSalesID ||
                    !isValidAmount ||
                    !existsShop || !existsSales || !existsSettled || !isValidRecovery){          // ★ 조건 추가
                Map<String, String> settlementList = new HashMap<>();
                settlementList.put("row", String.valueOf(i+2));
                if(shopID == null || shopID.isBlank()){                                       // ★ null 체크 추가
                    settlementList.put("reason","shopID 누락");
                }else if(salesID == null || salesID.isBlank()){                               // ★
                    settlementList.put("reason","transID 누락");
                } else if(settledDate == null || settledDate.isBlank()){                      // ★
                    settlementList.put("reason","settledDate 누락");
                }else if(amount == null || amount.isBlank()){                                 // ★
                    settlementList.put("reason","금액 누락");
                } else if(!isValidSettleDate){
                    settlementList.put("reason","날짜 형식 오류");
                }else if(!isValidShopID){
                    settlementList.put("reason", "상점 ID 형식 오류");
                }else if(!isValidSalesID){
                    settlementList.put("reason", "거래 ID 형식 오류");
                }else if(!isValidAmount){
                    settlementList.put("reason", "금액 데이터 오류");
                }else if(!existsShop){                                                        // ★ [9]
                    settlementList.put("reason", "없는 사업장 데이터");
                }else if(!existsSales){                                                       // ★ [10]
                    settlementList.put("reason", "없는 거래 데이터");
                }else if(!existsSettled){                                                     // ★ [11]
                    settlementList.put("reason", "정산 내역 없는 거래");
                }else if(!isValidRecovery){                                                   // ★ [12]
                    settlementList.put("reason", "추가 정산 금액 초과");
                }
                nonUploadableSettlementRecovery.add(settlementList);
                continue; // 이 행 전체를 제외하고 다음 행 처리
            }
            uploadableSettlementRecovery.add(settlementRecovery);
            pendingRecovery.merge(salesID, Long.valueOf(amount.replace(",","")), Long::sum);
        }

        result.put("accepted", uploadableSettlementRecovery);
        result.put("accepted-rows", uploadableSettlementRecovery.size());
        result.put("rejected", nonUploadableSettlementRecovery);
        result.put("rejected-rows", nonUploadableSettlementRecovery.size());

        csvUploadService.settlementRecoveryupload(uploadableSettlementRecovery);

        return result;
    }
}