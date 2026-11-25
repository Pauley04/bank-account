package com.example.bank_account;

import com.example.bank_account.dto.response.GiaoDichResponse;
import com.example.bank_account.dto.response.TaiKhoanResponse;
import com.example.bank_account.entity.KhachHangEntity;
import com.example.bank_account.exception.ResourceNotFoundException;
import com.example.bank_account.repositories.KhachHangRepository;
import com.example.bank_account.services.TaiKhoanService;
import com.example.bank_account.services.TraCuuTaiKhoanService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
public class TraCuuTaiKhoanServiceIT {

    @Autowired
    private KhachHangRepository khachHangRepo;

    @Autowired
    private TaiKhoanService taiKhoanService;

    @Autowired
    private TraCuuTaiKhoanService traCuuService;

    @Test
    void testXemTaikhoanVaLichSu() {
        // Tạo khách hàng
        KhachHangEntity kh = khachHangRepo.save(
                new KhachHangEntity(
                        "test name",
                        "test" + UUID.randomUUID() + "@gmail.com"
                )
        );

        // Mở 2 tk
        TaiKhoanResponse a = taiKhoanService.moTaiKhoan(
                kh.getMaKh(),
                new BigDecimal("500000")

        );

        TaiKhoanResponse b = taiKhoanService.moTaiKhoan(
                kh.getMaKh(),
                new BigDecimal("200000")
        );

        // Test chuyển tiền
        taiKhoanService.chuyenTien(
                a.getMaTk(),
                b.getMaTk(),
                new BigDecimal("100000")
        );

        // Check số dư tk A
        TaiKhoanResponse thongTin = traCuuService.xemTaiKhoan(a.getMaTk());

        assertEquals(a.getMaTk(), thongTin.getMaTk());

        assertEquals(0, new BigDecimal("400000").compareTo(thongTin.getSoDu()));

        // Check lịch sử gd
        List<GiaoDichResponse> lichSu = traCuuService.xemLichSu(a.getMaTk());

        assertEquals(2, lichSu.size());

        assertTrue(lichSu.stream().anyMatch(gd -> gd.getLoaiGd().equals("MO_TK")));

        assertTrue(lichSu.stream().anyMatch(gd -> gd.getLoaiGd().equals("CHUYEN_TIEN")));
    }

    @Test
    void testTaiKhoanKhongTonTai() {
        assertThrows(ResourceNotFoundException.class, () -> traCuuService.xemTaiKhoan(Long.MAX_VALUE));
    }
}
