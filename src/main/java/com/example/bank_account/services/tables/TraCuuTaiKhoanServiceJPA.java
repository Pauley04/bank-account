package com.example.bank_account.services.tables;

import com.example.bank_account.repositories.TaiKhoanRepository;
import com.example.bank_account.repositories.GiaoDichRepository;

public abstract class TraCuuTaiKhoanServiceJPA {
    protected final TaiKhoanRepository taiKhoanRepo;
    protected final GiaoDichRepository giaoDichRepo;

    protected TraCuuTaiKhoanServiceJPA(TaiKhoanRepository taiKhoanRepo, GiaoDichRepository giaoDichRepo) {
        this.taiKhoanRepo = taiKhoanRepo;
        this.giaoDichRepo = giaoDichRepo;
    }
}