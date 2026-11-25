
package com.example.bank_account.dto.response;

import com.example.bank_account.entity.TrangThaiGiaoDich;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class ChuyenTienResponse {
    private Long maGd;
    private String loaiGd;
    private Long maTkNguon;
    private Long maTkDich;
    private BigDecimal soTien;
    private LocalDateTime time;

    // Bổ sung trạng thái và message
    private TrangThaiGiaoDich status;
    private String message;
}
