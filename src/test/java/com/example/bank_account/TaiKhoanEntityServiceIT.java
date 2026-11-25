package com.example.bank_account;

import com.example.bank_account.entity.*;
import com.example.bank_account.dto.response.TaiKhoanResponse;
import com.example.bank_account.dto.response.ChuyenTienResponse;
import com.example.bank_account.repositories.*;
import com.example.bank_account.services.TaiKhoanService;

import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import jakarta.persistence.EntityManager;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class TaiKhoanEntityServiceIT {
    @PersistenceContext
    private EntityManager entityManager;

    @Autowired
    private TaiKhoanService taiKhoanService;

    @Autowired
    private KhachHangRepository khachHangRepo;

    @Autowired
    private TaiKhoanRepository taiKhoanRepo;

    @Autowired
    private GiaoDichRepository giaoDichRepo;

    @Test
    void testMoTaiKhoanThanhCong() {

        // 1. Tạo khách hàng test
        String email = "service-" + UUID.randomUUID() + "@example.com";

        KhachHangEntity kh = new KhachHangEntity("Nguyen Van Service", email);

        kh = khachHangRepo.save(kh);

        // 2. Gọi Service mở tk
        TaiKhoanResponse tk = taiKhoanService.moTaiKhoan(kh.getMaKh(), new BigDecimal("500000.00"));

        // 3. Check tk
        assertNotNull(tk.getMaTk());

        assertEquals(0, new BigDecimal("500000.00").compareTo(tk.getSoDu()));

        assertTrue(taiKhoanRepo.findById(tk.getMaTk()).isPresent());

        // 4. Check lịch sử MO_TK
        List<GiaoDichEntity> lichSu = giaoDichRepo.findByTaiKhoanDich_MaTkOrderByTimeDesc(tk.getMaTk());

        assertEquals(1, lichSu.size());

        assertEquals(LoaiGiaoDich.MO_TK, lichSu.get(0).getLoaiGd());

        assertNull(lichSu.get(0).getTaiKhoanNguon());
    }

    @Test
    void testMoTaiKhoanSoTienAm() {

        assertThrows(jakarta.validation.ConstraintViolationException.class, () -> taiKhoanService.moTaiKhoan(1L, new BigDecimal("-100000.00")));
    }


    @Test
    void testChuyenTienThanhCong() {

        // 1. Tạo khách hàng test
        String email = "transfer-" + UUID.randomUUID() + "@example.com";

        KhachHangEntity kh = new KhachHangEntity("Nguyen Van Transfer", email);

        kh = khachHangRepo.save(kh);

        // 2. Mở hai tk
        TaiKhoanResponse tkA = taiKhoanService.moTaiKhoan(kh.getMaKh(), new BigDecimal("1000000.00"));

        TaiKhoanResponse tkB = taiKhoanService.moTaiKhoan(kh.getMaKh(), new BigDecimal("500000.00"));

        // 3. Chuyen 200000 từ tk A sang B
        ChuyenTienResponse gd = taiKhoanService.chuyenTien(tkA.getMaTk(), tkB.getMaTk(), new BigDecimal("200000.00"));

        // 4. Check gd
        assertNotNull(gd.getMaGd());

        assertEquals(LoaiGiaoDich.CHUYEN_TIEN.name(), gd.getLoaiGd());

        // 5. Đồng bộ va bỏ Entity cũ khỏi bộ nhớ
        entityManager.flush();
        entityManager.clear();

        // 6. Đọc lại số dư từ Oracle
        TaiKhoanEntity sauChuyenA = taiKhoanRepo.findById(tkA.getMaTk()).orElseThrow();

        TaiKhoanEntity sauChuyenB = taiKhoanRepo.findById(tkB.getMaTk()).orElseThrow();

        assertEquals(0, new BigDecimal("800000.00").compareTo(sauChuyenA.getSoDu()));

        assertEquals(0, new BigDecimal("700000.00").compareTo(sauChuyenB.getSoDu()));

        // 7. Check lịch sử chuyển tiền đi
        List<GiaoDichEntity> lichSu = giaoDichRepo.findByTaiKhoanNguon_MaTkOrderByTimeDesc(tkA.getMaTk());

        assertEquals(1, lichSu.size());

        assertEquals(tkB.getMaTk(), lichSu.getFirst().getTaiKhoanDich().getMaTk());
    }

}
