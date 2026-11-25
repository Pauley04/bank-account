package com.example.bank_account.services.impl;

import com.example.bank_account.services.TaiKhoanService;
import com.example.bank_account.exception.BusinessException;
import com.example.bank_account.exception.ResourceNotFoundException;
import com.example.bank_account.services.tables.TaiKhoanServiceJPA;

import com.example.bank_account.dto.response.TaiKhoanResponse;
import com.example.bank_account.dto.response.ChuyenTienResponse;
import com.example.bank_account.entity.*;
import com.example.bank_account.repositories.GiaoDichRepository;
import com.example.bank_account.repositories.KhachHangRepository;
import com.example.bank_account.repositories.TaiKhoanRepository;
import org.springframework.validation.annotation.Validated;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
@Validated
public class TaiKhoanServiceImpl extends TaiKhoanServiceJPA implements TaiKhoanService {


    public TaiKhoanServiceImpl(KhachHangRepository khachHangRepo, TaiKhoanRepository taiKhoanRepo, GiaoDichRepository giaoDichRepo) {
        super(khachHangRepo, taiKhoanRepo, giaoDichRepo);
    }

    @Transactional
    public TaiKhoanResponse moTaiKhoan(Long maKh, BigDecimal soTienBanDau) {
        // Tìm khách hàng trong oracle
        KhachHangEntity kh = khachHangRepo.findById(maKh).orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy khách hàng"));

        // Tạo stk test
        String soTk = "TK" + UUID.randomUUID().toString().replace("-", "").substring(0, 10);

        // Tạo entity tài khoản
        TaiKhoanEntity tk = new TaiKhoanEntity(soTk, soTienBanDau, kh);

        // Lưu tài khoản
        tk = taiKhoanRepo.saveAndFlush(tk);

        // Tạo lịch sử mở tk
        GiaoDichEntity gd = new GiaoDichEntity(LoaiGiaoDich.MO_TK, soTienBanDau, null, tk);

        // Lưu gd
        giaoDichRepo.save(gd);

        // Trả về tài khoản vừa tạo
        return response(tk);
    }

    @Transactional
    public ChuyenTienResponse chuyenTien(Long maTkNguon, Long maTkDich, BigDecimal soTien) {
        // Cấm chuyển = 1 acc
        if (maTkNguon.equals(maTkDich)) {
            throw new BusinessException("Không được chuyển cho chính mình");
        }

        // Tìm tài khoản nguồn
        TaiKhoanEntity tkNguon = taiKhoanRepo.findById(maTkNguon).orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tài khoản nguồn"));

        // Tìm tài khoản đích
        TaiKhoanEntity tkDich = taiKhoanRepo.findById(maTkDich).orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tài khoản đích"));

        // Check số dư
        if (tkNguon.getSoDu().compareTo(soTien) < 0) {
            throw new BusinessException("Tài khoản không đủ số dư để chuyển");
        }

        // Trừ xiền
        tkNguon.setSoDu(tkNguon.getSoDu().subtract(soTien));

        // Cộng xiền
        tkDich.setSoDu(tkDich.getSoDu().add(soTien));

        // Lưu thay đổi 2 acc
        taiKhoanRepo.save(tkNguon);
        taiKhoanRepo.save(tkDich);

        // Tạo lịch sử giao dịch
        GiaoDichEntity gd = new GiaoDichEntity(LoaiGiaoDich.CHUYEN_TIEN, soTien, tkNguon, tkDich);

        // Lưu giao dịch
        gd = giaoDichRepo.saveAndFlush(gd);

        ChuyenTienResponse res  = new ChuyenTienResponse();
        res.setStatus(gd.getStatus());
        res.setMessage("Thành công");

        // sửa cho test
        res.setMaGd(gd.getMaGd());
        res.setLoaiGd(gd.getLoaiGd().name());
        res.setMaTkNguon(tkNguon.getMaTk());
        res.setMaTkDich(tkDich.getMaTk());
        res.setSoTien(gd.getSoTien());
        res.setTime(gd.getTime());

        return res;
    }

    private TaiKhoanResponse response(TaiKhoanEntity tk) {
        return new TaiKhoanResponse(
                tk.getMaTk(),
                tk.getSoTk(),
                tk.getSoDu(),
                tk.getKhachHang().getMaKh()
        );
    }
}
