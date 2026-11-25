package com.example.bank_account.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "TAI_KHOAN")
public class TaiKhoanEntity {
    @Getter
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "tai_khoan_gen")
    @SequenceGenerator(name = "tai_khoan_gen", sequenceName = "TAI_KHOAN_SEQ", allocationSize = 1)

    @Column(name = "MA_TK")
    private Long maTk;

    @Getter
    @Column(name = "SO_TK", length = 30, nullable = false, unique = true)
    private String soTk;

    @Setter
    @Getter
    @Column(name = "SO_DU", precision = 18, scale = 2, nullable = false)
    private BigDecimal soDu;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "MA_KH", referencedColumnName = "MA_KH", nullable = false)
    private KhachHangEntity khachHangEntity;

    protected TaiKhoanEntity() {
    }

    public TaiKhoanEntity(String soTk, BigDecimal soDu, KhachHangEntity khachHangEntity) {
        this.soTk = soTk;
        this.soDu = soDu;
        this.khachHangEntity = khachHangEntity;
    }

    public KhachHangEntity getKhachHang() {
        return khachHangEntity;
    }

}
