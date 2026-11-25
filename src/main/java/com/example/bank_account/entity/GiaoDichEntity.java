package com.example.bank_account.entity;

import jakarta.persistence.*;
import lombok.Getter;
import org.springframework.web.bind.annotation.GetMapping;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "GIAO_DICH")
public class GiaoDichEntity {
    @Getter
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "giao_dich_gen")
    @SequenceGenerator(name = "giao_dich_gen", sequenceName = "GIAO_DICH_SEQ", allocationSize = 1)
    @Column
    private Long maGd;

    @Getter
    @Enumerated(EnumType.STRING)
    @Column(name = "LOAI_GD", length = 20, nullable = false)
    private LoaiGiaoDich loaiGd;

    @Getter
    @Column(name = "SO_TIEN", precision = 18, scale = 2, nullable = false)
    private BigDecimal soTien;

    @Getter
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MA_TK_NGUON", referencedColumnName = "MA_TK")
    private TaiKhoanEntity taiKhoanNguon;

    @Getter
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "MA_TK_DICH", referencedColumnName = "MA_TK", nullable = false)
    private TaiKhoanEntity taiKhoanDich;

    @Getter
    @Column(name = "THOI_GIAN", nullable = false)
    private LocalDateTime time;

    @Getter
    @Enumerated(EnumType.STRING)
    @Column(name = "TRANG_THAI", length = 20, nullable = false)
    private TrangThaiGiaoDich status;


    protected GiaoDichEntity() {
    }

    public GiaoDichEntity(LoaiGiaoDich loaiGd, BigDecimal soTien, TaiKhoanEntity taiKhoanNguon, TaiKhoanEntity taiKhoanDich) {
        this.loaiGd = loaiGd;
        this.soTien = soTien;
        this.taiKhoanNguon = taiKhoanNguon;
        this.taiKhoanDich = taiKhoanDich;
        this.status = TrangThaiGiaoDich.SUCCESS;
    }

    @PrePersist
    private void presetTime() {
        if (time == null) {
            time = LocalDateTime.now();
        }
    }

}
