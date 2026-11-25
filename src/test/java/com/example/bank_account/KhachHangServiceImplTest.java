package com.example.bank_account;

import com.example.bank_account.entity.KhachHangEntity;
import com.example.bank_account.repositories.KhachHangRepository;
import com.example.bank_account.services.impl.KhachHangServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class KhachHangServiceImplTest {

    @Mock
    private KhachHangRepository repo;

    @InjectMocks
    private KhachHangServiceImpl service;

    @Test
    void taoKhachHangThanhCong() {
        // Arrange: giả lập kết quả repository trả về
        KhachHangEntity saved =
                new KhachHangEntity("Nguyen Van An", "an@example.com");
        saved.setMaKh(1L);

        when(repo.saveAndFlush(any(KhachHangEntity.class)))
                .thenReturn(saved);

        // Act
        var result = service.taoKhachHang(
                "Nguyen Van An",
                "an@example.com"
        );

        // Assert: kiểm tra dữ liệu trả về
        assertAll(
                () -> assertEquals(1L, result.getMaKh()),
                () -> assertEquals("Nguyen Van An", result.getHoTen()),
                () -> assertEquals("an@example.com", result.getEmail())
        );

        // Kiểm tra dữ liệu service thực sự đưa xuống repository
        ArgumentCaptor<KhachHangEntity> captor =
                ArgumentCaptor.forClass(KhachHangEntity.class);

        verify(repo, times(1)).saveAndFlush(captor.capture());

        assertAll(
                () -> assertEquals(
                        "Nguyen Van An",
                        captor.getValue().getHoTen()
                ),
                () -> assertEquals(
                        "an@example.com",
                        captor.getValue().getEmail()
                )
        );
    }

    @Test
    void taoKhachHangKhiRepositoryBaoLoiRangBuoc() {
        when(repo.saveAndFlush(any(KhachHangEntity.class)))
                .thenThrow(
                        new DataIntegrityViolationException("Constraint violation")
                );

        assertThrows(
                DataIntegrityViolationException.class,
                () -> service.taoKhachHang(
                        "Nguyen Van An",
                        "an@example.com"
                )
        );

        verify(repo, times(1))
                .saveAndFlush(any(KhachHangEntity.class));
    }
}