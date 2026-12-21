package com.transaction.boot.service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.regex.Pattern;

public final class FormatValidator {
    private FormatValidator() {}  // static 메소드만 사용 (객체 생성 X)

    private static final DateTimeFormatter DATE_FMT =
            DateTimeFormatter.ofPattern("uuuu-MM-dd").withResolverStyle(ResolverStyle.STRICT);
    private static final Pattern SHOP_ID = Pattern.compile("^SHOP-\\d{4}$");
    private static final Pattern SALES_ID = Pattern.compile("^SALE-[0-9]{4,}$");   // 트리거가 SALE-10000(5자리)부터 자릿수를 늘림
    private static final Pattern TRANS_ID = Pattern.compile("^TX-\\d{4}$");   // 판매 CSV 원본 거래 ID
    private static final Pattern AMOUNT = Pattern.compile("^(?:[1-9][0-9]*|[1-9][0-9]{0,2}(?:,[0-9]{3})+)$");

    /**regDate 규칙 맞는지 아닌지 확인하는 메소드
     * 1. 날짜가 맞지 않음(ex 2026-99-99)
     * 2. 날짜가 아니고 문자열임(ex. date-no-ex)
     * 3. 날짜 형식이 2026-12-01 이 아니고 2026/12/01 이런 식임(이거는 치환해서 올려주고싶음(나중에 추가 )
     */
    //날짜 데이터 옳은지 확인
    public static boolean isValidRegDateFormat(String date) {
        if (date == null || date.length() != 10) return false;
        try {
            LocalDate.parse(date, DATE_FMT);
            return true;
        } catch (DateTimeParseException e) {
            return false;
        }
    }

    public static boolean isValidSalesID(String salesID) {
        return salesID != null
                && SALES_ID.matcher(salesID).matches();
    }

    // 판매 CSV의 원본 거래 ID(transaction_id) 형식: TX-0000
    public static boolean isValidTransID(String transID) {
        return transID != null
                && TRANS_ID.matcher(transID.trim()).matches();
    }

    // shop-000x 규칙인지 아닌지 확인하는 메소드
    // length 2 넘는 놈, 정규식 안 맞는놈 찾아야됨
    public static boolean isValidShopIdFormat(String shopID) {
        return shopID != null && SHOP_ID.matcher(shopID.trim()).matches();
    }

    //amount가 정수이거나, 회계식인지 확인하는 메소드
    public static boolean isValidAmountFormat(String amount) {
        return amount != null
                && AMOUNT.matcher(amount).matches();
    }
}
