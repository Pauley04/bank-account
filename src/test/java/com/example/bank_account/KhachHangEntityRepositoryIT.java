package com.example.bank_account;

import com.example.bank_account.entity.KhachHangEntity;
import com.example.bank_account.repositories.KhachHangRepository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class KhachHangEntityRepositoryIT {

    @Autowired
    private KhachHangRepository repo;

    @Test
    void testCrudKhachHang() {

        // 1. CREATE
        String email = "test-" + UUID.randomUUID() + "@example.com";

        KhachHangEntity kh = new KhachHangEntity("Nguyen Van Test", email);

        KhachHangEntity daLuu = repo.save(kh);

        Long id = daLuu.getMaKh();
        assertNotNull(id);

        // 2. READ
        KhachHangEntity timThay = repo.findById(id).orElseThrow();

        assertEquals("Nguyen Van Test", timThay.getHoTen());

        // 3. UPDATE
        timThay.setHoTen("Nguyen Van An");

        repo.save(timThay);

        KhachHangEntity daSua = repo.findById(id).orElseThrow();

        assertEquals("Nguyen Van An", daSua.getHoTen());

        // 4. DELETE
        repo.deleteById(id);
        repo.flush();

        assertFalse(repo.existsById(id));
    }


    @Test
    void testDerivedQueries() {

        // Tạo data test
        String token = UUID.randomUUID().toString().replace("-", "");

        String hoTen = "Nam" + token;
        String email = "test-" + token + "@example.com";

        KhachHangEntity kh = new KhachHangEntity(hoTen, email);

        repo.save(kh);

        // 1. Tìm theo email
        assertTrue(repo.findByEmail(email).isPresent());

        // 2. Check email tồn tại
        assertTrue(repo.existsByEmail(email));

        // 3. Tìm k phân biệt chữ hoa, chữ thường
        List<KhachHangEntity> ketQua = repo.findByHoTenContainingIgnoreCase("nam" + token);

        assertEquals(1, ketQua.size());

        // 4. Tìm tên bắt đầu bằng chuỗi
        List<KhachHangEntity> batDau = repo.findByHoTenStartingWith(hoTen);

        assertEquals(1, batDau.size());

        // 5. Đếm khách hàng
        long soLuong = repo.countByHoTenContaining(token);

        assertEquals(1L, soLuong);

        // 6. Tìm tên kết thúc bằng chuỗi
        List<KhachHangEntity> ketThuc = repo.findByEmailEndingWith("@gmail.com");
    }

}
