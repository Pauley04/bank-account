package com.example.bank_account.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TaoKhachHangRequest {
        @NotBlank(message = "Họ tên không để trống")
        @Size(max = 100)
        private String hoTen;

        @NotBlank(message = "Email không để trống")
        @Email(message = "Email phải đúng định dạng")
        @Size(max = 150)
        private String email;
}
