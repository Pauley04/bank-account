package com.example.bank_account.entity;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "KHACH_HANG")
public class KhachHangEntity {
    @Setter
    @Getter
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "khach_hang_gen")

    @SequenceGenerator(name = "khach_hang_gen", sequenceName = "KHACH_HANG_SEQ", allocationSize = 1)

    @Column(name = "MA_KH")
    private Long maKh;

    @Setter
    @Getter
    @Column(name = "HO_TEN", length = 100, nullable = false)
    private String hoTen;

    @Setter
    @Getter
    @Column(name = "EMAIL", length = 150, nullable = false)
    private String email;

    protected KhachHangEntity() {
    }

    public KhachHangEntity(String hoTen, String email) {
        this.hoTen = hoTen;
        this.email = email;
    }

    @OneToMany(mappedBy = "khachHangEntity")
    private List<TaiKhoanEntity> taiKhoanEntities = new ArrayList<>();

    public List<TaiKhoanEntity> getTaiKhoans() {
        return taiKhoanEntities;
    }

}
