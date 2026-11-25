package com.example.bank_account.controller;

import com.example.bank_account.dto.request.ChuyenTienRequest;
import com.example.bank_account.dto.response.ChuyenTienResponse;
import com.example.bank_account.dto.response.GiaoDichResponse;
import com.example.bank_account.dto.response.TaiKhoanResponse;
import com.example.bank_account.services.TaiKhoanService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/giao-dich")
public class GiaoDichController {

    private final TaiKhoanService taiKhoanService;

    public GiaoDichController(TaiKhoanService taiKhoanService) {
        this.taiKhoanService = taiKhoanService;
    }

    @PostMapping("/chuyen-tien")
    public ResponseEntity<ChuyenTienResponse> chuyenTien(@Valid @RequestBody ChuyenTienRequest request) {

        ChuyenTienResponse response = taiKhoanService.chuyenTien(
                request.getMaTkNguon(), request.getMaTkDich(), request.getSoTien());

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
