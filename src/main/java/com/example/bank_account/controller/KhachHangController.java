package com.example.bank_account.controller;

import com.example.bank_account.dto.response.KhachHangResponse;
import com.example.bank_account.dto.request.TaoKhachHangRequest;
import com.example.bank_account.services.KhachHangService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/khach-hang")
public class KhachHangController {
    private final KhachHangService khachHangService;

    public KhachHangController(KhachHangService khachHangService) {
        this.khachHangService = khachHangService;
    }

    @PostMapping
    public KhachHangResponse taoKhachHang(@Valid @RequestBody TaoKhachHangRequest request) {
        KhachHangResponse response = khachHangService.taoKhachHang(request.getHoTen(), request.getEmail());

        return ResponseEntity.status(HttpStatus.CREATED).body(response).getBody();
    }
}
