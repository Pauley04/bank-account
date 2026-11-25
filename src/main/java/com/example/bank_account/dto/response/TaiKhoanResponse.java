package com.example.bank_account.dto.response;

import lombok.*;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TaiKhoanResponse {
    private Long maTk;
    private String soTk;
    private BigDecimal soDu;
    private Long maKh;
}
