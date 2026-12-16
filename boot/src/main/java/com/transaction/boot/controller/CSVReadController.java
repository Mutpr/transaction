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
import org.springframework.transaction.annotation.Transactional;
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
    private final CSVValidationService csvValidationService;

    public CSVReadController(CSVReadService csvReadService, CSVUploadService csvUploadService
                                , SettlementRecoveryService settlementRecoveryService
                                , ShopDAO shopDAO, SalesDAO salesDAO
                                , SettlementDAO settlementDAO, SettlementService settlementService, SettlementRecoveryDAO settlementRecoveryDAO
                                , CSVValidationService csvValidationService) {
        this.csvReadService = csvReadService;
        this.csvUploadService = csvUploadService;
        this.settlementRecoveryService = settlementRecoveryService;
        this.shopDAO = shopDAO;
        this.salesDAO = salesDAO;
        this.settlementDAO = settlementDAO;
        this.settlementService = settlementService;
        this.settlementRecoveryDAO = settlementRecoveryDAO;
        this.csvValidationService = csvValidationService;
    }

    //한꺼번에 다 upload할 때
    @PostMapping("/upload")
    @Transactional(rollbackFor = Exception.class)   // 네 파일 중 하나라도 실패하면 전체 롤백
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

            // 검사: 통과면 null, 반려면 {row, shopId, reason}
            Map<String, String> rejected = CSVValidationService.checkShop(i + 2, shop, existingIds, ids);  // 첫 줄이 헤더라 +2
            if (rejected != null) {
                nonUploadableShops.add(rejected);
                continue; // 이 행 전체를 제외하고 다음 행 처리
            }
            uploadableShops.add(shop);
        }
        result.put("accepted", uploadableShops);
        result.put("rejected", nonUploadableShops);

        csvUploadService.insertShops(uploadableShops);
        //insert 문 추가
        return result;
    }

    @PostMapping("/upload/sales")
    //사업장 파일 업로드
    public Map<String, Object> uploadSaleFile(@RequestParam("sales") MultipartFile salesFile) throws Exception {
        List<salesDTO> sales = csvReadService.readCSVByHeader(salesFile, salesDTO.class);

        Set<String> shopIds = salesDAO.findAllShopIds(); //여기서 shopid 목록 찾은거 accept로 넘어가야함
        Set<String> existingTxIds = salesDAO.findAllSourceTxIds();   // DB에 이미 있는 원본 거래 ID
        Set<String> seenTxIds = new HashSet<>();                      // 이 파일에서 통과한 원본 거래 ID

        List<salesDTO> uploadableSales = new ArrayList<>(); // 업로드 가능한 목록 리스트
        List<Map<String, String>> nonUploadableSales = new ArrayList<>(); // 업로드 불가능한 목록 리스트

        Map<String, Object> result = new LinkedHashMap<>();

        for (int i=0; i<sales.size(); i++) {
            salesDTO sale = sales.get(i);
            if (sale == null) {
                continue;
            }

            // 검사: 통과면 null, 반려면 {row, reason}
            Map<String, String> rejected = CSVValidationService.checkSales(i + 2, sale, shopIds, existingTxIds, seenTxIds);  // 첫 줄이 헤더라 +2
            if (rejected != null) {
                nonUploadableSales.add(rejected);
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
        Set<String> existingSettleKeys = settlementDAO.findAllSettlementKeys();   // DB에 이미 있는 정산 (판매ID|정산일|금액)
        Set<String> seenSettleKeys = new HashSet<>();                            // 이 파일에서 통과한 정산
        Map<String, Object> result = new LinkedHashMap<>();

        for (int i=0; i<settlements.size(); i++) {
            settlementDTO settlement = settlements.get(i);
            if (settlement == null) {
                continue;
            }

            String salesID = settlement.getSalesID();
            long pending = (salesID == null) ? 0L : pendingSettlement.getOrDefault(salesID, 0L);

            // 검사: 통과면 null, 반려면 {row, reason}
            Map<String, String> rejected = csvValidationService.checkSettlement(i + 2, settlement, shopList, salesList, pending,
                    existingSettleKeys, seenSettleKeys);
            if (rejected != null) {
                nonUploadableSettlement.add(rejected);
                continue; // 이 행 전체를 제외하고 다음 행 처리
            }
            uploadableSettlement.add(settlement);
            pendingSettlement.merge(salesID, Long.parseLong(settlement.getAmount().replace(",", "").trim()), Long::sum);
        }

        result.put("accepted", uploadableSettlement);
        result.put("accepted-rows", uploadableSettlement.size());
        result.put("rejected", nonUploadableSettlement);
        result.put("rejected-rows", nonUploadableSettlement.size());

        csvUploadService.insertSettlement(uploadableSettlement);

        return result;
    }

    @PostMapping("/upload/settlement-recovery")
    public Map<String, Object> uploadSettlementRecoveryFile (@RequestParam("settlement-recovery") MultipartFile settlementRecoveryFile) throws Exception {
        List<settlementRecoveryDTO> settlementRecoveries = csvReadService.readCSVByHeader(settlementRecoveryFile, settlementRecoveryDTO.class);

        Set<String> shopList    = new HashSet<>(salesDAO.findAllShopIds());              // ★ [9]  사업장 목록
        Set<String> salesList   = new HashSet<>(settlementDAO.findAllsalesIds());        // ★ [10] 판매 ID 목록
        Set<String> settledList = settlementRecoveryDAO.findAllSettledSalesIds();                // ★ [11] 정산된 판매 ID 목록
        Set<String> existingRecoveryKeys = settlementRecoveryDAO.findAllRecoveryKeys();   // DB에 이미 있는 추가 정산 (판매ID|정산일|금액)
        Set<String> seenRecoveryKeys = new HashSet<>();                                  // 이 파일에서 통과한 추가 정산
        Map<String, Long> pendingRecovery = new HashMap<>();                             // ★ [12] 이번 파일에서 통과한 판매 ID별 누적액

        List<settlementRecoveryDTO> uploadableSettlementRecovery = new ArrayList<>();
        List<Map<String, String>> nonUploadableSettlementRecovery = new ArrayList<>(); // 업로드 불가능한 목록 리스트

        Map<String, Object> result = new LinkedHashMap<>();

        for (int i=0; i<settlementRecoveries.size(); i++) {
            settlementRecoveryDTO settlementRecovery = settlementRecoveries.get(i);
            if (settlementRecovery == null) {
                continue;
            }

            String salesID = settlementRecovery.getSalesID();
            long pending = (salesID == null) ? 0L : pendingRecovery.getOrDefault(salesID, 0L);

            // 검사: 통과면 null, 반려면 {row, reason}
            Map<String, String> rejected = csvValidationService.checkRecovery(i + 2, settlementRecovery, shopList, salesList, settledList, pending,
                    existingRecoveryKeys, seenRecoveryKeys);
            if (rejected != null) {
                nonUploadableSettlementRecovery.add(rejected);
                continue; // 이 행 전체를 제외하고 다음 행 처리
            }
            uploadableSettlementRecovery.add(settlementRecovery);
            pendingRecovery.merge(salesID, Long.parseLong(settlementRecovery.getAdjAmount().replace(",", "").trim()), Long::sum);
        }

        result.put("accepted", uploadableSettlementRecovery);
        result.put("accepted-rows", uploadableSettlementRecovery.size());
        result.put("rejected", nonUploadableSettlementRecovery);
        result.put("rejected-rows", nonUploadableSettlementRecovery.size());

        csvUploadService.settlementRecoveryupload(uploadableSettlementRecovery);

        return result;
    }
}