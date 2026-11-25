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
public class ChuyenTienRequest {
    @NotNull(message = "Mã nguồn không được null")
    @Positive(message = "Mã nguồn không được âm")
    private Long maTkNguon;

    @NotNull(message = "Mã đích không được null")
    @Positive(message = "Mã đích không được âm")
    private Long maTkDich;

    @NotNull(message = "Số tiền không được null")
    @DecimalMin(value = "0.00", message = "Tiền không được âm")
    @Digits(integer = 16, fraction = 2)
    private BigDecimal soTien;
}
