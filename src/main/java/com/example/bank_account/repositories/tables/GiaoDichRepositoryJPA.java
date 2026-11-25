package com.example.bank_account.repositories.tables;

import com.example.bank_account.entity.GiaoDichEntity;
import com.example.bank_account.entity.LoaiGiaoDich;
import com.example.bank_account.entity.TaiKhoanEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface GiaoDichRepositoryJPA extends JpaRepository<GiaoDichEntity, Long> {

    List<GiaoDichEntity> findByTaiKhoanNguon_MaTkOrderByTimeDesc(Long maTk);

    List<GiaoDichEntity> findByTaiKhoanDich_MaTkOrderByTimeDesc(Long maTk);

    List<GiaoDichEntity> findByLoaiGd(LoaiGiaoDich loaiGd);


    @Query("""
    SELECT gd
    FROM GiaoDichEntity gd
    LEFT JOIN FETCH gd.taiKhoanNguon
    LEFT JOIN FETCH gd.taiKhoanDich
    WHERE gd.taiKhoanNguon = :taiKhoan
       OR gd.taiKhoanDich = :taiKhoan
    ORDER BY gd.time DESC, gd.maGd DESC
    """)
    List<GiaoDichEntity> timLichSuCuaTaiKhoan(
            @Param("taiKhoan") TaiKhoanEntity taiKhoan
    );


}
