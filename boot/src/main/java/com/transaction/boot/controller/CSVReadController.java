package com.transaction.boot.controller;

import com.transaction.boot.DTO.adjustmentDTO;
import com.transaction.boot.DTO.salesDTO;
import com.transaction.boot.DTO.settlementDTO;
import com.transaction.boot.DTO.shopDTO;
import com.transaction.boot.service.CSVReadService;
import com.transaction.boot.service.ShopValidationService;
import org.springframework.http.ResponseEntity;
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
    private final ShopValidationService shopService;
    public CSVReadController(CSVReadService csvReadService, ShopValidationService shopService) {
        this.csvReadService = csvReadService;
        this.shopService = shopService;
    }

    @PostMapping("/upload")
    public ResponseEntity<Map<String, Object>> upload(@RequestParam("sales") MultipartFile salesFile
            , @RequestParam("settlements") MultipartFile settlementFile
            , @RequestParam("shops") MultipartFile shopFile
            , @RequestParam("settlement-recovery") MultipartFile adjFile) throws Exception {
        Map<String, Object> result = new LinkedHashMap<>();

        result.put("sales", csvReadService.readCSVByHeader(salesFile, salesDTO.class));
        result.put("settlement", csvReadService.readCSVByHeader(settlementFile, settlementDTO.class));
        result.put("shop", csvReadService.readCSVByHeader(shopFile, shopDTO.class));
        result.put("adjustment", csvReadService.readCSVByHeader(adjFile, adjustmentDTO.class));
        return ResponseEntity.ok(result);
    }

    @PostMapping("/upload/shops")
    //사업장 파일 업로드
    public ResponseEntity<Map<String, Object>> uploadShopFile(@RequestParam("shop") MultipartFile shopsFile) throws Exception {
        List<shopDTO> shops = csvReadService.readCSVByHeader(shopsFile, shopDTO.class);
        Set<String> ids = new HashSet<>();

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

            boolean isValidShopID = shopService.isValidShopIdFormat(shopId); // shopID 유효한지 검사
            boolean isValidDate = shopService.isValidRegDateFormat(shopRegDate); // regDate 유효한지 검사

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
                    || !isValidDate) {
                Map<String, String> shopList = new HashMap<>();
                shopList.put("row", String.valueOf(i+1));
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

        return ResponseEntity.ok(result);
    }

    @PostMapping("/upload/sales")
    //사업장 파일 업로드
    public ResponseEntity<Map<String, Object>> uploadSaleFile(@RequestParam("sales") MultipartFile salesFile) throws Exception {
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

            String transId = sale.getTransID();
            String soldDate = sale.getSoldDate();
            String shopID = sale.getShopID();
            int amount = sale.getAmount();

            Map<String, String> rejectedRow = new HashMap<>();
            rejectedRow.put("row", String.valueOf(i + 2)); // 첫 줄이 헤더인 경우

            /**
             shopID, name, regDate 없는것부터 먼저 처리 후
             shopID 예외값 처리 1. shop-000x 형태 아닌 경우(정규식) 2. shopID 중복(set 이용)
             **/
            if (transId.isBlank() || soldDate.isBlank() || shopID.isBlank() || amount == 0) {
                Map<String, String> salesList = new HashMap<>();
                salesList.put("row", String.valueOf(i+1));
                nonUploadableSales.add(salesList);
                continue; // 이 행 전체를 제외하고 다음 행 처리
            }
            uploadableSales.add(sale);

            result.put("accepted", uploadableSales);
            result.put("rejected", nonUploadableSales);
        }

        return ResponseEntity.ok(result);
    }
}