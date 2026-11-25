package com.example.bank_account.services.impl;

import com.example.bank_account.services.TraCuuTaiKhoanService;
import com.example.bank_account.services.tables.TraCuuTaiKhoanServiceJPA;

import com.example.bank_account.dto.response.TaiKhoanResponse;
import com.example.bank_account.dto.response.GiaoDichResponse;

import com.example.bank_account.entity.TaiKhoanEntity;
import com.example.bank_account.entity.GiaoDichEntity;

import com.example.bank_account.repositories.TaiKhoanRepository;
import com.example.bank_account.repositories.GiaoDichRepository;

import com.example.bank_account.exception.ResourceNotFoundException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.List;

@Service
@Validated
public class TraCuuTaiKhoanServiceImpl extends TraCuuTaiKhoanServiceJPA implements TraCuuTaiKhoanService {


    public TraCuuTaiKhoanServiceImpl(TaiKhoanRepository taiKhoanRepo, GiaoDichRepository giaoDichRepo) {
        super(taiKhoanRepo, giaoDichRepo);
    }

    // 1. Tìm tk & trả DTO
    @Transactional(readOnly = true)
    public TaiKhoanResponse xemTaiKhoan(Long maTk) {

        TaiKhoanEntity tk = timTaiKhoan(maTk);

        return response(tk);
    }

    // 2. Lấy lịch sử gd tk
    @Transactional(readOnly = true)
    public List<GiaoDichResponse> xemLichSu(Long maTk) {

        TaiKhoanEntity tk = timTaiKhoan(maTk);

        List<GiaoDichEntity> danhSach = giaoDichRepo.timLichSuTaiKhoan(tk);

        return danhSach.stream().map(this::response).toList();
    }

    private TaiKhoanResponse response(TaiKhoanEntity tk) {
        return new TaiKhoanResponse(tk.getMaTk(), tk.getSoTk(), tk.getSoDu(), tk.getKhachHang().getMaKh());
    }

    private GiaoDichResponse response(GiaoDichEntity gd) {
        return new GiaoDichResponse(gd.getMaGd(), gd.getLoaiGd().name(), gd.getTaiKhoanNguon() == null ? null : gd.getTaiKhoanNguon().getMaTk(), gd.getTaiKhoanDich() == null ? null : gd.getTaiKhoanDich().getMaTk(), gd.getSoTien(), gd.getTime());
    }

    // 3. Phương thức dùng chung bên trong Service
    private TaiKhoanEntity timTaiKhoan(Long maTk) {

        if (maTk == null || maTk <= 0) {
            throw new IllegalArgumentException("Mã tk không hợp lệ");
        }

        return taiKhoanRepo.findById(maTk).orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tk " + maTk));
    }
}
