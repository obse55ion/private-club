package com.example.private_club.repository;

import com.example.private_club.entity.Guest;
import com.example.private_club.entity.QRcode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface QRcodeRepository extends JpaRepository<QRcode, UUID> {

    Optional<QRcode> findByIdAndActive(UUID id, boolean active);

    List<QRcode> findAllByGuestId(Long guestId);

    Optional<QRcode> findByGuestIdAndActive(Long guestId, boolean active);

    @Modifying
    @Query("""
            UPDATE QRcode q
            SET q.active = false
            WHERE q.id = :uuid AND q.active = true
            """)
    int deactivateIfActive(@Param("uuid") UUID uuid);

    @Modifying(clearAutomatically = true)
    @Query("""
        UPDATE QRcode q
        SET q.guest = :guest
        WHERE q.id = :id
        """)
    int updateGuest(@Param("id") UUID id, @Param("guest") Guest guest);

}
