package com.transaction.boot.service;

import com.opencsv.bean.CsvToBeanBuilder;
import com.transaction.boot.DTO.salesDTO;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Service
public class CSVReadService {
    public List<salesDTO> readCSVByHeader(MultipartFile file) throws Exception{
        try(Reader reader = new BufferedReader(
                new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))){
            return new CsvToBeanBuilder<salesDTO>(reader)
                    .withType(salesDTO.class)
                    .withIgnoreLeadingWhiteSpace(true)
                    .build()
                    .parse();
        }
    }
}
