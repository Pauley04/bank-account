package com.example.bank_account.services;

import com.example.bank_account.dto.response.TaiKhoanResponse;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Digits;
import java.math.BigDecimal;
import com.example.bank_account.dto.response.ChuyenTienResponse;

public interface TaiKhoanService {

    TaiKhoanResponse moTaiKhoan(@NotNull @Positive Long maKh, @NotNull @PositiveOrZero @Digits(integer = 16, fraction = 2) BigDecimal soTienBanDau);

    ChuyenTienResponse chuyenTien(@NotNull @Positive Long maTkNguon, @NotNull @Positive Long maTkDich, @NotNull @Positive @Digits(integer = 16, fraction = 2) BigDecimal soTien);
}