package com.example.bank_account.dto.response;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class GiaoDichResponse {
    private Long maGd;
    private String loaiGd;
    private Long maTkNguon;
    private Long maTkDich;
    private BigDecimal soTien;
    private LocalDateTime time;
}
