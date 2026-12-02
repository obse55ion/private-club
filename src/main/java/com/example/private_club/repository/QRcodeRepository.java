package com.example.private_club.repository;

import com.example.private_club.entity.QRcode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface QRcodeRepository extends JpaRepository<QRcode, UUID> {

    Optional<QRcode> findByIdAndActive(UUID id, boolean isActive);

    List<QRcode> findAllByGuestId(Long id);



}
