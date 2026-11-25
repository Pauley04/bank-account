package com.example.bank_account.services;

import com.example.bank_account.dto.response.KhachHangResponse;

public interface KhachHangService {
    KhachHangResponse taoKhachHang(String hoTen, String email);
}
