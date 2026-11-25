package com.example.bank_account.controller;

import com.example.bank_account.dto.request.MoTaiKhoanRequest;
import com.example.bank_account.dto.response.GiaoDichResponse;
import com.example.bank_account.dto.response.TaiKhoanResponse;
import com.example.bank_account.services.TaiKhoanService;
import com.example.bank_account.services.TraCuuTaiKhoanService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tai-khoan")
public class TaiKhoanController {
    private final TaiKhoanService taiKhoanService;
    private final TraCuuTaiKhoanService traCuuService;

    public TaiKhoanController(TaiKhoanService taiKhoanService, TraCuuTaiKhoanService traCuuService) {
        this.taiKhoanService = taiKhoanService;
        this.traCuuService = traCuuService;
    }

    @PostMapping
    public ResponseEntity<TaiKhoanResponse> moTaiKhoan(@Valid @RequestBody MoTaiKhoanRequest request) {
        TaiKhoanResponse response = taiKhoanService.moTaiKhoan(request.getMaKh(), request.getSoTienBanDau());

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // GET /api/tai-khoan/101
    @GetMapping("/{maTk}")
    public ResponseEntity<TaiKhoanResponse> xemTaiKhoan(
            @PathVariable("maTk") Long maTk
    ) {

        TaiKhoanResponse response =
                traCuuService.xemTaiKhoan(maTk);

        return ResponseEntity.ok(response);
    }

    // GET /api/tai-khoan/101/giao-dich
    @GetMapping("/{maTk}/giao-dich")
    public ResponseEntity<List<GiaoDichResponse>> xemLichSu(
            @PathVariable("maTk") Long maTk
    ) {

        List<GiaoDichResponse> response =
                traCuuService.xemLichSu(maTk);

        return ResponseEntity.ok(response);
    }

}
