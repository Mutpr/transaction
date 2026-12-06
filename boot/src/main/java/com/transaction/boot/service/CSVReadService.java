package com.transaction.boot.service;

import com.opencsv.bean.CsvToBeanBuilder;
import org.apache.commons.io.input.BOMInputStream;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Service
public class CSVReadService {

    public <T> List<T> readCSVByHeader(
            MultipartFile file,
            Class<T> dtoType
    ) throws Exception {
        BufferedReader br = null;
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(
                        BOMInputStream.builder() //CSV BOM 때문에 shopID 못 받아오는 오류 해결을 위한 코드
                                        .setInputStream(file.getInputStream())
                                                .get(),StandardCharsets.UTF_8))) {
            List<T> rows = new CsvToBeanBuilder<T>(reader)
                    .withType(dtoType)
                    .withIgnoreLeadingWhiteSpace(true)
                    .build()
                    .parse();

            return rows;
        }
    }
    }
