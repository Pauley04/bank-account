package com.example.bank_account.repositories.tables;

import com.example.bank_account.entity.KhachHangEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface KhachHangRepositoryJPA extends JpaRepository<KhachHangEntity, Long> {

    Optional<KhachHangEntity> findByEmail(String email);

    boolean existsByEmail(String email);

    List<KhachHangEntity> findByHoTenContainingIgnoreCase(String tuKhoa);

    List<KhachHangEntity> findByHoTenStartingWith(String tienTo);

    long countByHoTenContaining(String tuKhoa);

    List<KhachHangEntity> findByEmailEndingWith(String hauTo);
}
