package com.example.bank_account.repositories.tables;

import com.example.bank_account.entity.TaiKhoanEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface TaiKhoanRepositoryJPA extends JpaRepository<TaiKhoanEntity, Long> {

    List<TaiKhoanEntity> findByKhachHangEntity_MaKh(Long maKh);

    boolean existsBySoTk(String soTk);

    Page<TaiKhoanEntity> findByKhachHangEntity_MaKh(Long maKh, Pageable pageable);

    @Query("""
            SELECT tk
            FROM TaiKhoanEntity tk
            JOIN FETCH tk.khachHangEntity
            WHERE tk.maTk = :maTk
            """)
    Optional<TaiKhoanEntity> timTaiKhoanKemKhachHang(@Param("maTk") Long maTk);

    @Query("""
            SELECT tk
            FROM TaiKhoanEntity tk
            WHERE tk.khachHangEntity.maKh = :maKh
              AND tk.soDu >= :soDu
            """)
    List<TaiKhoanEntity> timTaiKhoanSoDuTu(@Param("maKh") Long maKh, @Param("soDu") BigDecimal soDu);
}
