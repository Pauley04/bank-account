package com.example.bank_account.repositories;

import com.example.bank_account.entity.GiaoDichEntity;
import com.example.bank_account.entity.LoaiGiaoDich;
import com.example.bank_account.entity.TaiKhoanEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface GiaoDichRepository {

    List<GiaoDichEntity> findByTaiKhoanNguon_MaTkOrderByTimeDesc(Long maTk);

    List<GiaoDichEntity> findByTaiKhoanDich_MaTkOrderByTimeDesc(Long maTk);

    List<GiaoDichEntity> timLichSuTaiKhoan(TaiKhoanEntity taiKhoan);

    GiaoDichEntity save(GiaoDichEntity entity);

    GiaoDichEntity saveAndFlush(GiaoDichEntity entity);

    java.util.Optional<GiaoDichEntity> findById(Long id);

    void deleteById(Long id);

    void flush();
}
