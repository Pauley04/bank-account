package com.example.bank_account;

import com.example.bank_account.entity.*;
import com.example.bank_account.repositories.GiaoDichRepository;
import com.example.bank_account.repositories.KhachHangRepository;
import com.example.bank_account.repositories.TaiKhoanRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Persistence;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class TaiKhoanEntityGiaoDichRepositoryIT {

    @PersistenceContext
    private EntityManager entityManager;

    @Autowired
    private KhachHangRepository khachHangRepo;

    @Autowired
    private TaiKhoanRepository taiKhoanRepo;

    @Autowired
    private GiaoDichRepository giaoDichRepo;

    @Test
    void testTruyVanQuanHe() {

        // 1. Tạo khách hàng test
        String token = UUID.randomUUID().toString().replace("-", "").substring(0, 20);

        KhachHangEntity kh = new KhachHangEntity("Nguyen Van Test", "test-" + token + "@example.com");

        kh = khachHangRepo.save(kh);

        // 2. Tạo tk thuộc khách hàng
        TaiKhoanEntity tk = new TaiKhoanEntity("TK" + token, new BigDecimal("1000000.00"), kh);

        tk = taiKhoanRepo.save(tk);

        // 3. Tìm tk theo mã khách hàng
        List<TaiKhoanEntity> ds = taiKhoanRepo.findByKhachHangEntity_MaKh(kh.getMaKh());

        assertEquals(1, ds.size());

        // 4. Check stk tồn tại
        assertTrue(taiKhoanRepo.existsBySoTk(tk.getSoTk()));

        // 5. Tạo bản ghi lịch sử mở tk
        GiaoDichEntity gd = new GiaoDichEntity(LoaiGiaoDich.MO_TK, new BigDecimal("1000000.00"), null, tk);

        giaoDichRepo.save(gd);

        // 6. Tìm gd theo tk đích
        List<GiaoDichEntity> lichSu = giaoDichRepo.findByTaiKhoanDich_MaTkOrderByTimeDesc(tk.getMaTk());

        assertEquals(1, lichSu.size());
        assertEquals(LoaiGiaoDich.MO_TK, lichSu.getFirst().getLoaiGd());
    }


    @Test
    void testJoinFetch() {

        // 1. Tạo data test
        String token = UUID.randomUUID().toString().substring(0, 8);

        KhachHangEntity kh = new KhachHangEntity("Nguyen Van JPQL", "jpql-" + token + "@example.com");

        kh = khachHangRepo.save(kh);

        // 2. Tạo tk khách hàng
        TaiKhoanEntity tk = new TaiKhoanEntity("TK" + token, new BigDecimal("500000.00"), kh);

        tk = taiKhoanRepo.save(tk);

        Long maTk = tk.getMaTk();
        Long maKh = kh.getMaKh();

        // 3. Xóa các Entity đang đc quản lý khỏi Persistence Context
        entityManager.flush();
        entityManager.clear();

        // 4. Gọi JPQL JOIN FETCH
        TaiKhoanEntity ketQua = taiKhoanRepo.timTaiKhoanKemKhachHang(maTk).orElseThrow();

        // 5. Check khách hàng đã đc load
        assertTrue(Persistence.getPersistenceUtil().isLoaded(ketQua, "khachHang"));

        // 6. Check quan hệ
        assertEquals(maKh, ketQua.getKhachHang().getMaKh());

        assertEquals("Nguyen Van JPQL", ketQua.getKhachHang().getHoTen());
    }

    @Test
    void testNativeQueryVaPageable() {

        // 1. Tạo khách hàng test
        String token = UUID.randomUUID().toString().substring(0, 8);

        KhachHangEntity kh = new KhachHangEntity("Nguyen Van Phan Trang", "page-" + token + "@example.com");

        kh = khachHangRepo.save(kh);

        // 2. Tạo 5 tk
        for (int i = 1; i <= 5; i++) {

            TaiKhoanEntity tk = new TaiKhoanEntity("TK" + token + i, BigDecimal.valueOf(i * 100000L), kh);

            taiKhoanRepo.save(tk);
        }

        // 3. Check Native Query
        List<TaiKhoanEntity> ketQua = taiKhoanRepo.timTaiKhoanSoDuTu(kh.getMaKh(), new BigDecimal("300000.00"));

        assertEquals(3, ketQua.size());

        // 4. Tạo yêu cầu phân trang
        Pageable pageable = PageRequest.of(0, 2, Sort.by(Sort.Direction.DESC, "soDu"));

        // 5. Gọi Repository
        Page<TaiKhoanEntity> trangDau = taiKhoanRepo.findByKhachHangEntity_MaKh(kh.getMaKh(), pageable);

        // 6. Check result
        assertEquals(2, trangDau.getContent().size());
        assertEquals(5L, trangDau.getTotalElements());
        assertEquals(3, trangDau.getTotalPages());
        assertTrue(trangDau.hasNext());

        // 7. Check số dư lớn nhất đứng đầu
        assertEquals(0, new BigDecimal("500000.00").compareTo(trangDau.getContent().getFirst().getSoDu()));
    }

}
