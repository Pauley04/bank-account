package com.example.bank_account.dto.response;

import lombok.*;

@Data
@AllArgsConstructor
public class KhachHangResponse {
    private Long maKh;
    private String hoTen;
    private String email;
}
