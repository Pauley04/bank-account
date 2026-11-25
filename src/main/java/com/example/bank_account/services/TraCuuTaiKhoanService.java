package com.example.bank_account.services;

import com.example.bank_account.dto.response.TaiKhoanResponse;
import com.example.bank_account.dto.response.GiaoDichResponse;

import java.util.List;

public interface TraCuuTaiKhoanService {
    TaiKhoanResponse xemTaiKhoan(Long maTk);

    List<GiaoDichResponse> xemLichSu(Long maTk);
}