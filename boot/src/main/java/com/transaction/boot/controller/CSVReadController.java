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

import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.util.*;

@RestController
@RequestMapping("/api")
public class CSVReadController {
    private final CSVReadService csvReadService;
    private static final DateTimeFormatter REG_DATE_FORMATTER =
            DateTimeFormatter.ofPattern("uuuu-MM-dd")
                    .withResolverStyle(ResolverStyle.STRICT);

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
    public ResponseEntity<Map<String, Object>> uploadShopFile(@RequestParam("sales") MultipartFile shopsFile) throws Exception {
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

            boolean isValidShopID = isValidShopIdFormat(shopId); // shopID 유효한지 검사
            boolean isValidDate = isValidRegDateFormat(shopRegDate); // regDate 유효한지 검사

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

    // shop-000x 규칙인지 아닌지 확인하는 메소드
    // length 2 넘는 놈, 정규식 안 맞는놈 찾아야됨
    private boolean isValidShopIdFormat(String shopID) {
        return shopID != null
                && shopID.matches("^SHOP-[0-9]{4,15}$");
    }

    /**regDate 규칙 맞는지 아닌지 확인하는 메소드
     * 1. 날짜가 맞지 않음(ex 2026-99-99)
     * 2. 날짜가 아니고 문자열임(ex. date-no-ex)
     * 3. 날짜 형식이 2026-12-01 이 아니고 2026/12/01 이런 식임(이거는 치환해서 올려주고싶음)
     */
    private boolean isValidRegDateFormat(String regDate){
        try{
            LocalDate parsedDate = LocalDate.parse(regDate.trim(), REG_DATE_FORMATTER);
            return true;
        }catch (DateTimeException e){
            return false;
        }
    }
}