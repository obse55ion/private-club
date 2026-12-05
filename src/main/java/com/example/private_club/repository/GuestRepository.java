package com.example.private_club.repository;

import com.example.private_club.entity.Guest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface GuestRepository extends JpaRepository<Guest, Long> {

    @Query("""
                SELECT g
                FROM Guest g
                LEFT JOIN FETCH g.qrCodes
                WHERE g.id = :id
            """)
    Optional<Guest> findByIdWithQrCodes(@Param("id") Long id);

}
