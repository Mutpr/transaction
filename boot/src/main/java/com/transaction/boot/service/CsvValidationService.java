package com.transaction.boot.service;

import com.transaction.boot.DTO.salesDTO;
import com.transaction.boot.DTO.settlementDTO;
import com.transaction.boot.DTO.settlementRecoveryDTO;
import com.transaction.boot.DTO.shopDTO;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

//공통 이용 메소드 추가
@Service
public class CSVValidationService {
    public final SettlementService settlementService;
    public final SettlementRecoveryService settlementRecoveryService;
    public CSVValidationService(SettlementService settlementService, SettlementRecoveryService settlementRecoveryService){
        this.settlementService = settlementService;
        this.settlementRecoveryService = settlementRecoveryService;
    }

    // 공통 인자 확인
    public static String checkCommon(String shopID, String date){
        boolean isValidDate = FormatValidator.isValidRegDateFormat(date);
        boolean isValidShopID = FormatValidator.isValidShopIdFormat(shopID);
        //사업장 아이디 필수
        if(shopID == null || shopID.isBlank()){
            return "shopID 누락";
        }
        if(!isValidShopID){
            return "shopID 형식 오류";
        }
        //날짜 필수 + 형식검사
        if(!isValidDate){
            return "날짜 형식 오류";
        }
        return null;
    }

    //판매, 정산, 추가정산 공통
    public static String checkSalesAndSettlements(String amount){
        boolean isValidAmount = FormatValidator.isValidAmountFormat(amount);
        if(!isValidAmount){
            return "금액 데이터 오류";
        }
        return null;
    }
    //정산, 추가 정산 공통
    public static String checkSettlements(String salesID){
        boolean isValidSalesID = FormatValidator.isValidSalesID(salesID);
        if(!isValidSalesID){
            return "거래 ID 형식 오류";
        }
        return null;
    }

    public static String checkNameisBlank(String shopName){
        if(shopName == null || shopName.isBlank()){
            return "이름 공란";
        }
        return null;
    }

    // 반려 Map 생성 (row, reason 키는 여기서만 사용)
    public static Map<String, String> reject(int row, String reason) {
        Map<String, String> map = new HashMap<>();
        map.put("row", String.valueOf(row));
        map.put("reason", reason);
        return map;
    }

    /**
     * 사업장 한 행 검사. 통과하면 null, 반려면 {row, shopId, reason}
     * 순서: 사업장명 공란 → shopID 누락 → shopID 형식 → 날짜 → DB 중복 → 파일 내 중복
     * @param existingIds DB에 이미 있는 사업장 ID (업로드 시작 때 한 번 조회)
     * @param seenIds     이 파일에서 앞서 통과한 사업장 ID (검사를 모두 통과한 ID만 추가됨)
     */
    public static Map<String, String> checkShop(int row, shopDTO shop, Set<String> existingIds, Set<String> seenIds) {
        String shopId = shop.getShopID();
        String shopName = shop.getShopName();
        String regDate = shop.getRegDate();

        // 누락: 사업장명
        String reason = checkNameisBlank(shopName);
        // 누락 + 형식 (shopID 누락 → shopID 형식 → 날짜)
        if (reason == null) {
            reason = checkCommon(shopId, regDate);
        }
        // 존재: DB 중복
        if (reason == null && existingIds.contains(shopId.trim())) {
            reason = "DB에 이미 존재하는 아이디";
        }
        // 존재: 파일 내 중복 (모든 검사 통과한 ID만 Set에 들어감)
        if (reason == null && !seenIds.add(shopId.trim())) {
            reason = "중복된 아이디";
        }

        if (reason == null) {
            return null;
        }
        Map<String, String> rejected = reject(row, reason);
        rejected.put("shopId", shopId == null ? "" : shopId);
        return rejected;
    }

    /**
     * 판매 한 행 검사. 통과하면 null, 반려면 {row, reason}
     * 순서: shopID 누락 → shopID 형식 → 날짜 → 거래 ID 누락 → 거래 ID 형식 → 금액 → 없는 shop → DB 중복 거래 ID → 파일 내 중복 거래 ID
     * @param shopIds      DB에 등록된 사업장 ID (업로드 시작 때 한 번 조회)
     * @param existingTxIds DB에 이미 저장된 원본 거래 ID
     * @param seenTxIds     이 파일에서 앞서 통과한 원본 거래 ID (모든 검사 통과한 ID만 추가됨)
     */
    public static Map<String, String> checkSales(int row, salesDTO sale, Set<String> shopIds,
                                                 Set<String> existingTxIds, Set<String> seenTxIds) {
        String shopID = sale.getShopID();
        String txID = sale.getTransactionID();

        // 누락 + 형식
        String reason = checkCommon(shopID, sale.getSoldDate());
        if (reason == null && (txID == null || txID.isBlank())) {
            reason = "거래 ID 누락";
        }
        if (reason == null && !FormatValidator.isValidTransID(txID)) {   // 원본 거래 ID 형식 (TX-0000)
            reason = "거래 ID 형식 오류";
        }
        if (reason == null) {
            reason = checkSalesAndSettlements(sale.getAmount());
        }
        // 존재
        if (reason == null && !shopIds.contains(shopID.trim())) {
            reason = "없는 shop";
        }
        if (reason == null && existingTxIds.contains(txID.trim())) {
            reason = "DB에 이미 존재하는 거래 ID";
        }
        if (reason == null && !seenTxIds.add(txID.trim())) {
            reason = "중복된 거래 ID";
        }
        return reason == null ? null : reject(row, reason);
    }

    /**
     * 정산 한 행 검사. 통과하면 null, 반려면 {row, reason}
     * 순서: shopID 누락 → shopID 형식 → 날짜 → 거래 ID 형식 → 금액 → 없는 사업장 → 없는 거래 → 정산 금액 한도
     * @param shopIds  DB에 등록된 사업장 ID
     * @param salesIds DB에 등록된 판매 ID
     * @param pending  이 파일에서 앞서 통과한 같은 판매 ID의 정산 합계
     */
    public Map<String, String> checkSettlement(int row, settlementDTO s, Set<String> shopIds, Set<String> salesIds, long pending,
                                               Set<String> existingKeys, Set<String> seenKeys) {
        String shopID = s.getShopID();
        String salesID = s.getSalesID();
        String amount = s.getAmount();

        // 누락 + 형식
        String reason = checkSettlementFormat(shopID, s.getSettledDate(), salesID, amount);
        // 존재
        if (reason == null && !shopIds.contains(shopID.trim())) {
            reason = "없는 사업장 데이터";
        }
        if (reason == null && !salesIds.contains(salesID)) {
            reason = "없는 거래 데이터";
        }
        // 존재: 재업로드 중복 (판매ID|정산일|금액)
        String key = (reason == null) ? settleKey(salesID, s.getSettledDate(), amount) : null;
        if (reason == null && existingKeys.contains(key)) {
            reason = "DB에 이미 존재하는 정산";
        }
        if (reason == null && seenKeys.contains(key)) {
            reason = "중복된 정산";
        }
        // 규칙
        if (reason == null && !settlementService.isValidAmount(salesID, amount, pending)) {
            reason = "옳지 않은 정산 금액";
        }
        if (reason == null) {
            seenKeys.add(key);   // 모든 검사를 통과한 행만 기록
            return null;
        }
        return reject(row, reason);
    }

    /**
     * 추가 정산 한 행 검사. 통과하면 null, 반려면 {row, reason}
     * 순서: shopID 누락 → shopID 형식 → 날짜 → 거래 ID 형식 → 금액 → 없는 사업장 → 없는 거래 → 정산 내역 없는 거래 → 추가 정산 금액 한도
     * @param settledIds 최초 정산이 있는 판매 ID
     * @param pending    이 파일에서 앞서 통과한 같은 판매 ID의 추가 정산 합계
     */
    public Map<String, String> checkRecovery(int row, settlementRecoveryDTO r, Set<String> shopIds, Set<String> salesIds,
                                             Set<String> settledIds, long pending,
                                             Set<String> existingKeys, Set<String> seenKeys) {
        String shopID = r.getShopID();
        String salesID = r.getSalesID();
        String amount = r.getAdjAmount();

        // 누락 + 형식
        String reason = checkSettlementFormat(shopID, r.getSettledDate(), salesID, amount);
        // 존재
        if (reason == null && !shopIds.contains(shopID.trim())) {
            reason = "없는 사업장 데이터";
        }
        if (reason == null && !salesIds.contains(salesID)) {
            reason = "없는 거래 데이터";
        }
        if (reason == null && !settledIds.contains(salesID)) {
            reason = "정산 내역 없는 거래";
        }
        // 존재: 재업로드 중복 (판매ID|정산일|금액)
        String key = (reason == null) ? settleKey(salesID, r.getSettledDate(), amount) : null;
        if (reason == null && existingKeys.contains(key)) {
            reason = "DB에 이미 존재하는 추가 정산";
        }
        if (reason == null && seenKeys.contains(key)) {
            reason = "중복된 추가 정산";
        }
        // 규칙
        if (reason == null && !settlementRecoveryService.isValidRecoveryAmount(salesID, amount, pending)) {
            reason = "추가 정산 금액 초과";
        }
        if (reason == null) {
            seenKeys.add(key);   // 모든 검사를 통과한 행만 기록
            return null;
        }
        return reject(row, reason);
    }

    // 재업로드 중복 키: 판매ID|정산일|금액(콤마 제거한 숫자). DB 키와 같은 모양
    private static String settleKey(String salesID, String date, String amount) {
        return salesID.trim() + "|" + date.trim() + "|" + Long.parseLong(amount.replace(",", "").trim());
    }

    // 정산·추가 정산 공통: 누락 + 형식 (shopID → 날짜 → 거래 ID → 금액)
    private static String checkSettlementFormat(String shopID, String date, String salesID, String amount) {
        String reason = checkCommon(shopID, date);
        if (reason == null) {
            reason = checkSettlements(salesID);
        }
        if (reason == null) {
            reason = checkSalesAndSettlements(amount);
        }
        return reason;
    }
}
