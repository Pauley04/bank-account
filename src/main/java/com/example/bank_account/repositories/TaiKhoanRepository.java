package com.example.bank_account.repositories;

import com.example.bank_account.entity.TaiKhoanEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface TaiKhoanRepository {

    List<TaiKhoanEntity> findByKhachHangEntity_MaKh(Long maKh);

    boolean existsBySoTk(String soTk);

    Page<TaiKhoanEntity> findByKhachHangEntity_MaKh(Long maKh, Pageable pageable);


    Optional<TaiKhoanEntity> timTaiKhoanKemKhachHang(Long maTk);


    List<TaiKhoanEntity> timTaiKhoanSoDuTu(Long maKh, BigDecimal soDu);

    TaiKhoanEntity save(TaiKhoanEntity entity);

    TaiKhoanEntity saveAndFlush(TaiKhoanEntity entity);

    java.util.Optional<TaiKhoanEntity> findById(Long id);

    boolean existsById(Long id);

    void deleteById(Long id);

    void flush();
}
