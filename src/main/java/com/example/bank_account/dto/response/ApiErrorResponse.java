package com.example.bank_account.dto.response;

import lombok.*;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class ApiErrorResponse {
    private int status;
    private String message;
    private LocalDateTime time;
}
