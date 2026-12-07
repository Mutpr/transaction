package com.transaction.boot.service;

import org.springframework.stereotype.Service;

import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;

@Service
public class SalesValidationService {
    private static final DateTimeFormatter REG_DATE_FORMATTER =
            DateTimeFormatter.ofPattern("uuuu-MM-dd")
                    .withResolverStyle(ResolverStyle.STRICT);
    private static final String AMOUNT_REGEX = "\\d{1,3}(,\\d{3})*";
    private static final String INT_REGEX = "^[0-9]+$";
    private static final String TRANS_ID_REGEX = "^TX-\\d{4}$";

    //날짜 데이터 옳은지 확인
    public boolean isValidRegDateFormat(String regDate){
        try{
            LocalDate parsedDate = LocalDate.parse(regDate.trim(), REG_DATE_FORMATTER);
            return true;
        }catch (DateTimeException e){
            return false;
        }
    }

    //String으로 받은 숫자가 정수타입으로 변환가능한지 확인
    public boolean isValidIntFormat(String amount){
        boolean result = false;
        //1. 단순히 1,000 이런식으로 , 만 있는 경우(실제로는 정수임)
        if(amount != null && !amount.isBlank() && (amount.matches(AMOUNT_REGEX) || amount.matches(INT_REGEX))){
            result = true;
        }
        //2. 진짜 잘못된 금액표기 1,2,3 이런 숫자
        return result;
    }

    public boolean isValidID(String transID){
        return transID.matches(TRANS_ID_REGEX);
    }
}
