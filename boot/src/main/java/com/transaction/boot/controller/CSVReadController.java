package com.transaction.boot.controller;

import com.transaction.boot.DTO.salesDTO;
import com.transaction.boot.service.CSVReadService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/sales")
public class CSVReadController {
    private final CSVReadService csvReadService;

    public CSVReadController(CSVReadService csvReadService) {
        this.csvReadService = csvReadService;
    }

    @PostMapping("/upload")
    public ResponseEntity<List<salesDTO>> upload(@RequestParam("file")MultipartFile file)throws Exception{
        List<salesDTO> rows = csvReadService.readCSVByHeader(file);
        return ResponseEntity.ok(rows);
    }
}
