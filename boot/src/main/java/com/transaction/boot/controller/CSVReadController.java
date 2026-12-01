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

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class CSVReadController {
    private final CSVReadService csvReadService;

    public CSVReadController(CSVReadService csvReadService) {
        this.csvReadService = csvReadService;
    }

    @PostMapping("/upload")
    public ResponseEntity<Map<String, Object>> upload(@RequestParam("sales")MultipartFile salesFile
                                                , @RequestParam("settlements") MultipartFile settlementFile
                                               , @RequestParam("shops")MultipartFile shopFile
                                                , @RequestParam("settlement-recovery") MultipartFile adjFile)throws Exception{
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("sales", csvReadService.readCSVByHeader(salesFile, salesDTO.class));
        result.put("settlement", csvReadService.readCSVByHeader(settlementFile, settlementDTO.class));
        result.put("shop", csvReadService.readCSVByHeader(shopFile, shopDTO.class));
        result.put("adjustment", csvReadService.readCSVByHeader(adjFile, adjustmentDTO.class));
        return ResponseEntity.ok(result);
    }
}
