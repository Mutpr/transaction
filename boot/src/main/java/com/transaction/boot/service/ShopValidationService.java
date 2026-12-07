package com.transaction.boot.service;

import org.springframework.stereotype.Service;

import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;

@Service
public class ShopValidationService {

    private static final DateTimeFormatter REG_DATE_FORMATTER =
            DateTimeFormatter.ofPattern("uuuu-MM-dd")
                    .withResolverStyle(ResolverStyle.STRICT);

    // shop-000x 규칙인지 아닌지 확인하는 메소드
    // length 2 넘는 놈, 정규식 안 맞는놈 찾아야됨
    public boolean isValidShopIdFormat(String shopID) {
        return shopID != null
                && shopID.matches("^SHOP-[0-9]{4,15}$");
    }

    /**regDate 규칙 맞는지 아닌지 확인하는 메소드
     * 1. 날짜가 맞지 않음(ex 2026-99-99)
     * 2. 날짜가 아니고 문자열임(ex. date-no-ex)
     * 3. 날짜 형식이 2026-12-01 이 아니고 2026/12/01 이런 식임(이거는 치환해서 올려주고싶음)
     */
    public boolean isValidRegDateFormat(String regDate){
        try{
            LocalDate parsedDate = LocalDate.parse(regDate.trim(), REG_DATE_FORMATTER);
            return true;
        }catch (DateTimeException e){
            return false;
        }
    }
}
