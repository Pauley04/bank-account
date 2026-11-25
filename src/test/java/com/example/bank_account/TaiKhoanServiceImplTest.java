package com.example.bank_account;

import com.example.bank_account.entity.GiaoDichEntity;
import com.example.bank_account.entity.KhachHangEntity;
import com.example.bank_account.entity.LoaiGiaoDich;
import com.example.bank_account.entity.TaiKhoanEntity;
import com.example.bank_account.entity.TrangThaiGiaoDich;
import com.example.bank_account.exception.BusinessException;
import com.example.bank_account.exception.ResourceNotFoundException;
import com.example.bank_account.repositories.GiaoDichRepository;
import com.example.bank_account.repositories.KhachHangRepository;
import com.example.bank_account.repositories.TaiKhoanRepository;
import com.example.bank_account.services.impl.TaiKhoanServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaiKhoanServiceImplTest {
    @Mock
    private KhachHangRepository khachHangRepo;

    @Mock
    private TaiKhoanRepository taiKhoanRepo;

    @Mock
    private GiaoDichRepository giaoDichRepo;

    @InjectMocks
    private TaiKhoanServiceImpl service;

    private KhachHangEntity taoKhachHang() {
        KhachHangEntity kh = new KhachHangEntity("Nguyen Van An", "an@example.com");
        kh.setMaKh(1L);
        return kh;
    }

    private TaiKhoanEntity taoTaiKhoan(Long id, String soDu) {
        TaiKhoanEntity tk = new TaiKhoanEntity("TK" + id, new BigDecimal(soDu), taoKhachHang());
        ReflectionTestUtils.setField(tk, "maTk", id);
        return tk;
    }

    // Mock không chạy JPA: giả lập ID được DB cấp khi lưu tài khoản.
    private void giaLapLuuTaiKhoan() {
        when(taiKhoanRepo.saveAndFlush(any(TaiKhoanEntity.class))).thenAnswer(invocation -> {
            TaiKhoanEntity tk = invocation.getArgument(0);
            ReflectionTestUtils.setField(tk, "maTk", 10L);
            return tk;
        });
    }

    // Mock không gọi @PrePersist nên thời gian được gán cố định trong test.
    private void giaLapLuuGiaoDich() {
        when(giaoDichRepo.saveAndFlush(any(GiaoDichEntity.class))).thenAnswer(invocation -> {
            GiaoDichEntity gd = invocation.getArgument(0);
            ReflectionTestUtils.setField(gd, "maGd", 100L);
            ReflectionTestUtils.setField(gd, "time", LocalDateTime.of(2026, 11, 20, 10, 0));
            return gd;
        });
    }

    private void assertSoTien(String expected, BigDecimal actual) {
        assertNotNull(actual);
        assertEquals(0, new BigDecimal(expected).compareTo(actual));
    }

    @Test
    void moTaiKhoanKhachHangKhongTonTai() {
        when(khachHangRepo.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.moTaiKhoan(99L, new BigDecimal("500000")));

        verify(khachHangRepo, times(1)).findById(99L);

        verifyNoInteractions(taiKhoanRepo, giaoDichRepo);
    }

    @Test
    void moTaiKhoanThanhCong() {
        // Arrange
        KhachHangEntity kh = taoKhachHang();

        when(khachHangRepo.findById(1L)).thenReturn(Optional.of(kh));

        giaLapLuuTaiKhoan();

        // Act
        var result = service.moTaiKhoan(1L, new BigDecimal("500000"));

        // Assert: response
        assertAll(() -> assertEquals(10L, result.getMaTk()), () -> assertEquals(1L, result.getMaKh()), () -> assertSoTien("500000", result.getSoDu()), () -> assertNotNull(result.getSoTk()));

        // Kiểm tra entity tài khoản được gửi đi lưu
        ArgumentCaptor<TaiKhoanEntity> tkCaptor = ArgumentCaptor.forClass(TaiKhoanEntity.class);

        verify(taiKhoanRepo, times(1)).saveAndFlush(tkCaptor.capture());

        TaiKhoanEntity savedTk = tkCaptor.getValue();

        assertSame(kh, savedTk.getKhachHang());
        assertSoTien("500000", savedTk.getSoDu());
        assertEquals(savedTk.getSoTk(), result.getSoTk());

        // Kiểm tra nội dung lịch sử mở tài khoản
        ArgumentCaptor<GiaoDichEntity> gdCaptor = ArgumentCaptor.forClass(GiaoDichEntity.class);

        verify(giaoDichRepo, times(1)).save(gdCaptor.capture());

        GiaoDichEntity gd = gdCaptor.getValue();

        assertAll(() -> assertEquals(LoaiGiaoDich.MO_TK, gd.getLoaiGd()), () -> assertSoTien("500000", gd.getSoTien()), () -> assertNull(gd.getTaiKhoanNguon()), () -> assertSame(savedTk, gd.getTaiKhoanDich()));

        verify(khachHangRepo, times(1)).findById(1L);
    }

    @Test
    void moTaiKhoanVoiSoDuBangKhong() {
        when(khachHangRepo.findById(1L)).thenReturn(Optional.of(taoKhachHang()));
        giaLapLuuTaiKhoan();

        var result = service.moTaiKhoan(1L, BigDecimal.ZERO);

        assertSoTien("0", result.getSoDu());
        verify(khachHangRepo).findById(1L);
        verify(taiKhoanRepo).saveAndFlush(any(TaiKhoanEntity.class));
        verify(giaoDichRepo).save(argThat(gd -> gd.getLoaiGd() == LoaiGiaoDich.MO_TK && gd.getSoTien().compareTo(BigDecimal.ZERO) == 0));
    }

    @Test
    void moTaiKhoanLuuBiLoiRangBuoc() {
        when(khachHangRepo.findById(1L)).thenReturn(Optional.of(taoKhachHang()));
        when(taiKhoanRepo.saveAndFlush(any(TaiKhoanEntity.class))).thenThrow(new DataIntegrityViolationException("Trùng số tài khoản"));

        assertThrows(DataIntegrityViolationException.class, () -> service.moTaiKhoan(1L, new BigDecimal("500000")));

        verify(khachHangRepo).findById(1L);
        verify(taiKhoanRepo).saveAndFlush(any(TaiKhoanEntity.class));
        verifyNoInteractions(giaoDichRepo);
    }

    @Test
    void chuyenTienThanhCong() {
        TaiKhoanEntity nguon = taoTaiKhoan(10L, "1000000");
        TaiKhoanEntity dich = taoTaiKhoan(20L, "500000");
        when(taiKhoanRepo.findById(10L)).thenReturn(Optional.of(nguon));
        when(taiKhoanRepo.findById(20L)).thenReturn(Optional.of(dich));
        giaLapLuuGiaoDich();

        var result = service.chuyenTien(10L, 20L, new BigDecimal("200000"));

        assertAll(() -> assertSoTien("800000", nguon.getSoDu()), () -> assertSoTien("700000", dich.getSoDu()), () -> assertEquals(100L, result.getMaGd()), () -> assertEquals(10L, result.getMaTkNguon()), () -> assertEquals(20L, result.getMaTkDich()), () -> assertEquals("CHUYEN_TIEN", result.getLoaiGd()), () -> assertEquals(TrangThaiGiaoDich.SUCCESS, result.getStatus()), () -> assertEquals("Thành công", result.getMessage()), () -> assertSoTien("200000", result.getSoTien()), () -> assertEquals(LocalDateTime.of(2026, 11, 20, 10, 0), result.getTime()));

        verify(taiKhoanRepo).findById(10L);
        verify(taiKhoanRepo).findById(20L);
        verify(taiKhoanRepo).save(same(nguon));
        verify(taiKhoanRepo).save(same(dich));

        ArgumentCaptor<GiaoDichEntity> captor = ArgumentCaptor.forClass(GiaoDichEntity.class);
        verify(giaoDichRepo).saveAndFlush(captor.capture());
        GiaoDichEntity gd = captor.getValue();
        assertAll(() -> assertSame(nguon, gd.getTaiKhoanNguon()), () -> assertSame(dich, gd.getTaiKhoanDich()), () -> assertEquals(LoaiGiaoDich.CHUYEN_TIEN, gd.getLoaiGd()), () -> assertSoTien("200000", gd.getSoTien()));
        verifyNoInteractions(khachHangRepo);
    }

    @Test
    void chuyenTienBangToanBoSoDu() {
        TaiKhoanEntity nguon = taoTaiKhoan(10L, "200000");
        TaiKhoanEntity dich = taoTaiKhoan(20L, "500000");
        when(taiKhoanRepo.findById(10L)).thenReturn(Optional.of(nguon));
        when(taiKhoanRepo.findById(20L)).thenReturn(Optional.of(dich));
        giaLapLuuGiaoDich();

        var result = service.chuyenTien(10L, 20L, new BigDecimal("200000"));

        assertSoTien("0", nguon.getSoDu());
        assertSoTien("700000", dich.getSoDu());
        assertSoTien("200000", result.getSoTien());
        verify(taiKhoanRepo).findById(10L);
        verify(taiKhoanRepo).findById(20L);
        verify(taiKhoanRepo).save(same(nguon));
        verify(taiKhoanRepo).save(same(dich));
        verify(giaoDichRepo).saveAndFlush(any(GiaoDichEntity.class));
    }

    @Test
    void chuyenTienCungTaiKhoan() {
        var ex = assertThrows(BusinessException.class, () -> service.chuyenTien(10L, 10L, new BigDecimal("100000")));

        assertEquals("Không được chuyển cho chính mình", ex.getMessage());
        verifyNoInteractions(khachHangRepo, taiKhoanRepo, giaoDichRepo);
    }

    @Test
    void chuyenTienNguonKhongTonTai() {
        when(taiKhoanRepo.findById(10L)).thenReturn(Optional.empty());

        var ex = assertThrows(ResourceNotFoundException.class, () -> service.chuyenTien(10L, 20L, new BigDecimal("100000")));

        assertEquals("Không tìm thấy tài khoản nguồn", ex.getMessage());
        verify(taiKhoanRepo).findById(10L);
        verify(taiKhoanRepo, never()).findById(20L);
        verify(taiKhoanRepo, never()).save(any());
        verifyNoInteractions(giaoDichRepo);
    }

    @Test
    void chuyenTienDichKhongTonTai() {
        TaiKhoanEntity nguon = taoTaiKhoan(10L, "1000000");
        when(taiKhoanRepo.findById(10L)).thenReturn(Optional.of(nguon));
        when(taiKhoanRepo.findById(20L)).thenReturn(Optional.empty());

        var ex = assertThrows(ResourceNotFoundException.class, () -> service.chuyenTien(10L, 20L, new BigDecimal("100000")));

        assertEquals("Không tìm thấy tài khoản đích", ex.getMessage());
        assertSoTien("1000000", nguon.getSoDu());
        verify(taiKhoanRepo).findById(10L);
        verify(taiKhoanRepo).findById(20L);
        verify(taiKhoanRepo, never()).save(any());
        verifyNoInteractions(giaoDichRepo);
    }

    @Test
    void chuyenTienKhongDuSoDu() {
        TaiKhoanEntity nguon = taoTaiKhoan(10L, "100000");
        TaiKhoanEntity dich = taoTaiKhoan(20L, "500000");
        when(taiKhoanRepo.findById(10L)).thenReturn(Optional.of(nguon));
        when(taiKhoanRepo.findById(20L)).thenReturn(Optional.of(dich));

        var ex = assertThrows(BusinessException.class, () -> service.chuyenTien(10L, 20L, new BigDecimal("200000")));

        assertEquals("Tài khoản không đủ số dư để chuyển", ex.getMessage());
        assertSoTien("100000", nguon.getSoDu());
        assertSoTien("500000", dich.getSoDu());
        verify(taiKhoanRepo).findById(10L);
        verify(taiKhoanRepo).findById(20L);
        verify(taiKhoanRepo, never()).save(any());
        verifyNoInteractions(giaoDichRepo);
    }
}
