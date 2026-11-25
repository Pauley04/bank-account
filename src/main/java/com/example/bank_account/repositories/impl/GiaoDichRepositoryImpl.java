package com.example.bank_account.repositories.impl;

import com.example.bank_account.entity.GiaoDichEntity;
import com.example.bank_account.entity.LoaiGiaoDich;
import com.example.bank_account.entity.TaiKhoanEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

import com.example.bank_account.repositories.GiaoDichRepository;
import com.example.bank_account.repositories.tables.GiaoDichRepositoryJPA;
import org.springframework.stereotype.Repository;

@Repository
public class GiaoDichRepositoryImpl implements GiaoDichRepository {
    private final GiaoDichRepositoryJPA jpa;

    public GiaoDichRepositoryImpl(GiaoDichRepositoryJPA jpa) {
        this.jpa = jpa;
    }

    public List<GiaoDichEntity> findByTaiKhoanNguon_MaTkOrderByTimeDesc(Long maTk) {
        return jpa.findByTaiKhoanNguon_MaTkOrderByTimeDesc(maTk);
    }

    public List<GiaoDichEntity> findByTaiKhoanDich_MaTkOrderByTimeDesc(Long maTk) {
        return jpa.findByTaiKhoanDich_MaTkOrderByTimeDesc(maTk);
    }

    public List<GiaoDichEntity> timLichSuTaiKhoan(TaiKhoanEntity taiKhoan) {
        return jpa.timLichSuCuaTaiKhoan(taiKhoan);
    }

    public GiaoDichEntity save(GiaoDichEntity entity) {
        return jpa.save(entity);
    }

    public GiaoDichEntity saveAndFlush(GiaoDichEntity entity) {
        return jpa.saveAndFlush(entity);
    }

    public java.util.Optional<GiaoDichEntity> findById(Long id) {
        return jpa.findById(id);
    }

    public void deleteById(Long id) {
        jpa.deleteById(id);
    }

    public void flush() {
        jpa.flush();
    }
}