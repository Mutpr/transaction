package com.transaction.boot.controller;

import com.transaction.boot.DTO.adjustmentDTO;
import com.transaction.boot.DTO.salesDTO;
import com.transaction.boot.DTO.settlementDTO;
import com.transaction.boot.DTO.shopDTO;
import com.transaction.boot.service.CSVReadService;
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

    public CSVReadController(CSVReadService csvReadService) {
        this.csvReadService = csvReadService;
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
    public void uploadShopFile(@RequestParam("sales") MultipartFile shopsFile) throws Exception {
        List<shopDTO> shops = csvReadService.readCSVByHeader(shopsFile, shopDTO.class);
        Set<String> ids = new HashSet<>();
        List<shopDTO> uploadableShops = new ArrayList<>();

        for (shopDTO shop : shops) {
            if (shop == null) {
                continue;
            }

            String shopId = shop.getShopID();
            String shopName = shop.getShopName();
            String shopRegDate = shop.getRegDate();

            if (shopId == null || shopId.isBlank()
                    || shopName == null || shopName.isBlank()
                    || shopRegDate == null || shopRegDate.isBlank()) {
                continue; // 이 행 전체를 제외하고 다음 행 처리
            }

            uploadableShops.add(shop);
        }

        System.out.println(uploadableShops);
    }
}
//        List<String> ids = shops.stream()
//                .map(shopDTO::getShopID)
//                .distinct()
//                .toList();
//        for(String id: ids){
//            System.out.println(id);
//        }
//    }
//}
//
//    @PostMapping("/upload/sales")
//    //거래파일 업로드
//    public ResponseEntity<Map<String, Object>> uploadSalesFile(@RequestParam("sales") MultipartFile salesFile){
//
//    }
//
//    @PostMapping("/upload/settlements")
//    //정산 파일 업로드
//    public ResponseEntity<Map<String, Object>> uploadSettlementFile(@RequestParam("sales") MultipartFile salesFile){
//
//    }
//
//    @PostMapping("/upload/settlements/recovery")
//    //추가 정산 파일 업로드
//    public ResponseEntity<Map<String, Object>> uploadRecoveryFile(@RequestParam("sales") MultipartFile salesFile){
//
//    }
//}
