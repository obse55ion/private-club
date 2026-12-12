package com.example.privateclub.repository;

import com.example.privateclub.entity.QrCode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface QrCodeRepository extends JpaRepository<QrCode, UUID> {

    List<QrCode> findAllByGuestId(Long guestId);

    @Query("select q.guest.id from QrCode q where q.id = :id")
    Optional<Long> findGuestIdByCodeId(@Param("id") UUID id);

    Optional<QrCode> findByToken(UUID token);

    @Modifying
    @Query("update QrCode q set q.active = false where q.guest.id = :guestId and q.active = true")
    int deactivateAllByGuestId(@Param("guestId") Long guestId);

    @Modifying
    @Query("""
            UPDATE QrCode q
            SET q.active = false
            WHERE q.token = :token AND q.active = true
            """)
    int deactivateIfActive(@Param("token") UUID token);


}
