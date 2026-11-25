package com.example.bank_account.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MoTaiKhoanRequest {
        @NotNull(message = "Mã khách hàng không được null")
        @Positive(message = "Mã khách hàng phải lớn hơn 0")
        Long maKh;

        @NotNull(message = "Tiền không được null")
        @DecimalMin(value = "0.00", message = "Tiền không được âm")
        @Digits(integer = 16, fraction = 2)
        BigDecimal soTienBanDau;
}
