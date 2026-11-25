package com.example.bank_account.services.tables;

import com.example.bank_account.services.KhachHangService;
import com.example.bank_account.repositories.KhachHangRepository;
import com.example.bank_account.entity.KhachHangEntity;
import com.example.bank_account.dto.response.KhachHangResponse;

public abstract class KhachHangServiceJPA {
    protected final KhachHangRepository repo;

    protected KhachHangServiceJPA(KhachHangRepository repo) {
        this.repo = repo;
    }
}