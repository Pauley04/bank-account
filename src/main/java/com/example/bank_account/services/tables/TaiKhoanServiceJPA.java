package com.example.bank_account.services.tables;

import com.example.bank_account.services.TaiKhoanService;
import com.example.bank_account.dto.response.TaiKhoanResponse;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import com.example.bank_account.entity.*;
import com.example.bank_account.repositories.GiaoDichRepository;
import com.example.bank_account.repositories.KhachHangRepository;
import com.example.bank_account.repositories.TaiKhoanRepository;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Digits;
import org.springframework.validation.annotation.Validated;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

public abstract class TaiKhoanServiceJPA {
    protected final KhachHangRepository khachHangRepo;
    protected final TaiKhoanRepository taiKhoanRepo;
    protected final GiaoDichRepository giaoDichRepo;

    protected TaiKhoanServiceJPA(KhachHangRepository khachHangRepo, TaiKhoanRepository taiKhoanRepo, GiaoDichRepository giaoDichRepo) {
        this.khachHangRepo = khachHangRepo;
        this.taiKhoanRepo = taiKhoanRepo;
        this.giaoDichRepo = giaoDichRepo;
    }
}