package com.example.bank_account.services.impl;

import com.example.bank_account.services.KhachHangService;
import com.example.bank_account.services.tables.KhachHangServiceJPA;
import com.example.bank_account.repositories.KhachHangRepository;
import com.example.bank_account.entity.KhachHangEntity;
import com.example.bank_account.dto.response.KhachHangResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

@Service
@Validated
public class KhachHangServiceImpl extends KhachHangServiceJPA implements KhachHangService {

    public KhachHangServiceImpl(KhachHangRepository repo) {
        super(repo);
    }

    @Transactional
    public KhachHangResponse taoKhachHang(String hoTen, String email) {
        KhachHangEntity kh = repo.saveAndFlush(new KhachHangEntity(hoTen, email));
        return response(kh);
    }

    private KhachHangResponse response(KhachHangEntity kh) {
        return new KhachHangResponse(kh.getMaKh(), kh.getHoTen(), kh.getEmail());
    }
}
