package com.example.bank_account;

import com.example.bank_account.dto.response.ChuyenTienResponse;

import com.example.bank_account.entity.GiaoDichEntity;
import com.example.bank_account.entity.KhachHangEntity;
import com.example.bank_account.entity.TaiKhoanEntity;
import com.example.bank_account.repositories.GiaoDichRepository;
import com.example.bank_account.repositories.KhachHangRepository;
import com.example.bank_account.repositories.TaiKhoanRepository;
import com.example.bank_account.services.TaiKhoanService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class TransactionOracleIT {
    @Autowired
    private TransactionTemplate transactionTemplate;

    @Autowired
    private TaiKhoanService taiKhoanService;

    @Autowired
    private KhachHangRepository khachHangRepo;

    @Autowired
    private TaiKhoanRepository taiKhoanRepo;

    @Autowired
    private GiaoDichRepository giaoDichRepo;


    @Test
    void testCommitVaRollbackOracle() {

        String token = UUID.randomUUID().toString().replace("-", "").substring(0, 12);

        // Tạo data ban đầu & COMMIT
        Long[] ids = transactionTemplate.execute(status -> {

            KhachHangEntity kh = khachHangRepo.save(new KhachHangEntity("pau", "tx-" + token + "@epass.com"));

            TaiKhoanEntity a = taiKhoanRepo.save(new TaiKhoanEntity("TK" + token + "A", new BigDecimal("1000000.00"), kh));

            TaiKhoanEntity b = taiKhoanRepo.save(new TaiKhoanEntity("TK" + token + "B", new BigDecimal("500000.00"), kh));

            return new Long[]{kh.getMaKh(), a.getMaTk(), b.getMaTk()};
        });

        assertNotNull(ids);

        Long maGd = null;

        try {
            // Gọi service chuyển xiền & COMMIT
            ChuyenTienResponse gd = taiKhoanService.chuyenTien(ids[1], ids[2], new BigDecimal("200000.00"));

            maGd = gd.getMaGd();

            assertTrue(giaoDichRepo.findById(maGd).isPresent());

            assertEquals(0, new BigDecimal("800000.00").compareTo(taiKhoanRepo.findById(ids[1]).orElseThrow().getSoDu()));

            assertEquals(0, new BigDecimal("700000.00").compareTo(taiKhoanRepo.findById(ids[2]).orElseThrow().getSoDu()));

            // Cố tình tạo bug sau khi UPDATE
            assertThrows(IllegalStateException.class, () -> transactionTemplate.executeWithoutResult(status -> {

                TaiKhoanEntity a = taiKhoanRepo.findById(ids[1]).orElseThrow();

                a.setSoDu(a.getSoDu().subtract(new BigDecimal("100000.00")));

                taiKhoanRepo.save(a);

                TaiKhoanEntity b = taiKhoanRepo.findById(ids[2]).orElseThrow();

                b.setSoDu(b.getSoDu().add(new BigDecimal("100000.00")));

                taiKhoanRepo.save(b);

                throw new IllegalStateException("Giả lập lỗi trc khi ghi lịch sử");
            }));

            // Đọc lại Oracle sau ROLLBACK
            TaiKhoanEntity aSauLoi = taiKhoanRepo.findById(ids[1]).orElseThrow();

            TaiKhoanEntity bSauLoi = taiKhoanRepo.findById(ids[2]).orElseThrow();

            assertEquals(0, new BigDecimal("800000.00").compareTo(aSauLoi.getSoDu()));

            assertEquals(0, new BigDecimal("700000.00").compareTo(bSauLoi.getSoDu()));

        } finally {

            // Dọn data test sau khi check
            transactionTemplate.executeWithoutResult(status -> {

                for (GiaoDichEntity giaoDich : giaoDichRepo.findByTaiKhoanNguon_MaTkOrderByTimeDesc(ids[1])) {
                    giaoDichRepo.deleteById(giaoDich.getMaGd());
                }

                giaoDichRepo.flush();

                taiKhoanRepo.deleteById(ids[1]);
                taiKhoanRepo.deleteById(ids[2]);
                taiKhoanRepo.flush();

                khachHangRepo.deleteById(ids[0]);
                khachHangRepo.flush();
            });
        }
    }

}
