package com.transaction.boot.service;

import com.opencsv.bean.CsvToBeanBuilder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.*;

@Service
public class CSVReadService {

    public <T> List<T> readCSVByHeader(
            MultipartFile file,
            Class<T> dtoType
    ) throws Exception {
        BufferedReader br = null;
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(file.getInputStream(), "MS949"))) {
            List<T> rows = new CsvToBeanBuilder<T>(reader)
                    .withType(dtoType)
                    .withIgnoreLeadingWhiteSpace(true)
                    .build()
                    .parse();

            return rows;
        }
    }
}
