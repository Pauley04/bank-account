package com.example.bank_account.repositories;

import com.example.bank_account.entity.KhachHangEntity;

import java.util.List;
import java.util.Optional;

public interface KhachHangRepository {

    Optional<KhachHangEntity> findByEmail(String email);

    boolean existsByEmail(String email);

    List<KhachHangEntity> findByHoTenContainingIgnoreCase(String keyword);

    List<KhachHangEntity> findByHoTenStartingWith(String prefix);

    long countByHoTenContaining(String keyword);

    List<KhachHangEntity> findByEmailEndingWith(String suffix);

    KhachHangEntity save(KhachHangEntity entity);

    KhachHangEntity saveAndFlush(KhachHangEntity entity);

    java.util.Optional<KhachHangEntity> findById(Long id);

    boolean existsById(Long id);

    void deleteById(Long id);

    void flush();
}
