package com.example.bank_account.repositories.impl;

import com.example.bank_account.entity.TaiKhoanEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import com.example.bank_account.repositories.TaiKhoanRepository;
import com.example.bank_account.repositories.tables.TaiKhoanRepositoryJPA;
import org.springframework.stereotype.Repository;

@Repository
public class TaiKhoanRepositoryImpl implements TaiKhoanRepository {
    private final TaiKhoanRepositoryJPA jpa;

    public TaiKhoanRepositoryImpl(TaiKhoanRepositoryJPA jpa) {
        this.jpa = jpa;
    }

    public List<TaiKhoanEntity> findByKhachHangEntity_MaKh(Long maKh) {
        return jpa.findByKhachHangEntity_MaKh(maKh);
    }

    public boolean existsBySoTk(String soTk) {
        return jpa.existsBySoTk(soTk);
    }

    public Page<TaiKhoanEntity> findByKhachHangEntity_MaKh(Long maKh, Pageable pageable) {
        return jpa.findByKhachHangEntity_MaKh(maKh, pageable);
    }

    public Optional<TaiKhoanEntity> timTaiKhoanKemKhachHang(Long maTk) {
        return jpa.timTaiKhoanKemKhachHang(maTk);
    }

    public List<TaiKhoanEntity> timTaiKhoanSoDuTu(Long maKh, BigDecimal soDu) {
        return jpa.timTaiKhoanSoDuTu(maKh, soDu);
    }

    public TaiKhoanEntity save(TaiKhoanEntity entity) {
        return jpa.save(entity);
    }

    public TaiKhoanEntity saveAndFlush(TaiKhoanEntity entity) {
        return jpa.saveAndFlush(entity);
    }

    public java.util.Optional<TaiKhoanEntity> findById(Long id) {
        return jpa.findById(id);
    }

    public boolean existsById(Long id) {
        return jpa.existsById(id);
    }

    public void deleteById(Long id) {
        jpa.deleteById(id);
    }

    public void flush() {
        jpa.flush();
    }
}