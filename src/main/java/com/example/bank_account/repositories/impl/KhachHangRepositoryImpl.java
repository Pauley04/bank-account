package com.example.bank_account.repositories.impl;

import com.example.bank_account.entity.KhachHangEntity;

import java.util.List;
import java.util.Optional;

import com.example.bank_account.repositories.KhachHangRepository;
import com.example.bank_account.repositories.tables.KhachHangRepositoryJPA;
import org.springframework.stereotype.Repository;

@Repository
public class KhachHangRepositoryImpl implements KhachHangRepository {
    private final KhachHangRepositoryJPA jpa;

    public KhachHangRepositoryImpl(KhachHangRepositoryJPA jpa) {
        this.jpa = jpa;
    }

    public Optional<KhachHangEntity> findByEmail(String email) {
        return jpa.findByEmail(email);
    }

    public boolean existsByEmail(String email) {
        return jpa.existsByEmail(email);
    }

    public List<KhachHangEntity> findByHoTenContainingIgnoreCase(String keyword) {
        return jpa.findByHoTenContainingIgnoreCase(keyword);
    }

    public List<KhachHangEntity> findByHoTenStartingWith(String prefix) {
        return jpa.findByHoTenStartingWith(prefix);
    }

    public long countByHoTenContaining(String keyword) {
        return jpa.countByHoTenContaining(keyword);
    }

    public List<KhachHangEntity> findByEmailEndingWith(String suffix) {
        return jpa.findByEmailEndingWith(suffix);
    }

    public KhachHangEntity save(KhachHangEntity entity) {
        return jpa.save(entity);
    }

    public KhachHangEntity saveAndFlush(KhachHangEntity entity) {
        return jpa.saveAndFlush(entity);
    }

    public java.util.Optional<KhachHangEntity> findById(Long id) {
        return jpa.findById(id);
    }

    public boolean existsById(Long id) {
        return jpa.existsById(id);
    }

    public void deleteById(Long id) {
        jpa.deleteById(id);
    }

    public void flush() {
        jpa.flush();
    }
}
