package com.example.bank_account;

import com.example.bank_account.entity.*;
import com.example.bank_account.exception.ResourceNotFoundException;
import com.example.bank_account.repositories.GiaoDichRepository;
import com.example.bank_account.repositories.TaiKhoanRepository;
import com.example.bank_account.services.impl.TraCuuTaiKhoanServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TraCuuTaiKhoanServiceImplTest {
    @Mock private TaiKhoanRepository taiKhoanRepo;
    @Mock private GiaoDichRepository giaoDichRepo;
    @InjectMocks private TraCuuTaiKhoanServiceImpl service;

    @Test
    void xemTaiKhoanThanhCong() {
        TaiKhoanEntity tk = taiKhoan(10L);
        when(taiKhoanRepo.findById(10L)).thenReturn(Optional.of(tk));

        var result = service.xemTaiKhoan(10L);

        assertAll(
                () -> assertEquals(10L, result.getMaTk()),
                () -> assertEquals("TK10", result.getSoTk()),
                () -> assertEquals(new BigDecimal("500000"), result.getSoDu()),
                () -> assertEquals(1L, result.getMaKh())
        );
        verify(taiKhoanRepo).findById(10L);
        verifyNoInteractions(giaoDichRepo);
    }

    @Test
    void xemTaiKhoanKhongTonTai() {
        when(taiKhoanRepo.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.xemTaiKhoan(99L));
        verify(taiKhoanRepo).findById(99L);
        verifyNoInteractions(giaoDichRepo);
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(longs = {0, -1})
    void maTaiKhoanKhongHopLe(Long id) {
        assertThrows(IllegalArgumentException.class, () -> service.xemTaiKhoan(id));
        assertThrows(IllegalArgumentException.class, () -> service.xemLichSu(id));
        verifyNoInteractions(taiKhoanRepo, giaoDichRepo);
    }

    @Test
    void xemLichSuThanhCong() {
        TaiKhoanEntity tk = taiKhoan(10L);
        TaiKhoanEntity dich = taiKhoan(20L);
        GiaoDichEntity moTk = new GiaoDichEntity(
                LoaiGiaoDich.MO_TK, new BigDecimal("500000"), null, tk);
        GiaoDichEntity chuyenTien = new GiaoDichEntity(
                LoaiGiaoDich.CHUYEN_TIEN, new BigDecimal("100000"), tk, dich);
        LocalDateTime time = LocalDateTime.of(2026, 11, 20, 10, 0);
        ReflectionTestUtils.setField(chuyenTien, "maGd", 100L);
        ReflectionTestUtils.setField(chuyenTien, "time", time);
        when(taiKhoanRepo.findById(10L)).thenReturn(Optional.of(tk));
        when(giaoDichRepo.timLichSuTaiKhoan(tk)).thenReturn(List.of(moTk, chuyenTien));

        var result = service.xemLichSu(10L);

        assertEquals(2, result.size());
        assertNull(result.getFirst().getMaTkNguon());
        assertEquals(10L, result.getFirst().getMaTkDich());
        var transfer = result.get(1);
        assertAll(
                () -> assertEquals(100L, transfer.getMaGd()),
                () -> assertEquals("CHUYEN_TIEN", transfer.getLoaiGd()),
                () -> assertEquals(10L, transfer.getMaTkNguon()),
                () -> assertEquals(20L, transfer.getMaTkDich()),
                () -> assertEquals(new BigDecimal("100000"), transfer.getSoTien()),
                () -> assertEquals(time, transfer.getTime())
        );
        verify(taiKhoanRepo).findById(10L);
        verify(giaoDichRepo).timLichSuTaiKhoan(same(tk));
    }

    @Test
    void xemLichSuRong() {
        TaiKhoanEntity tk = taiKhoan(10L);
        when(taiKhoanRepo.findById(10L)).thenReturn(Optional.of(tk));
        when(giaoDichRepo.timLichSuTaiKhoan(tk)).thenReturn(List.of());
        assertTrue(service.xemLichSu(10L).isEmpty());
        verify(taiKhoanRepo).findById(10L);
        verify(giaoDichRepo).timLichSuTaiKhoan(same(tk));
    }

    @Test
    void xemLichSuTaiKhoanKhongTonTai() {
        when(taiKhoanRepo.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.xemLichSu(99L));
        verify(taiKhoanRepo).findById(99L);
        verifyNoInteractions(giaoDichRepo);
    }

    private TaiKhoanEntity taiKhoan(Long id) {
        KhachHangEntity kh = new KhachHangEntity("An", "an@example.com");
        kh.setMaKh(1L);
        TaiKhoanEntity tk = new TaiKhoanEntity("TK" + id, new BigDecimal("500000"), kh);
        ReflectionTestUtils.setField(tk, "maTk", id);
        return tk;
    }
}
