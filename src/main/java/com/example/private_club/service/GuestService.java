package com.example.private_club.service;


import com.example.private_club.dto.CreateGuestRequest;
import com.example.private_club.dto.GuestDto;
import com.example.private_club.dto.UpdateGuestRequest;
import com.example.private_club.entity.Guest;
import com.example.private_club.mapper.GuestMapper;
import com.example.private_club.repository.GuestRepository;
import com.example.private_club.repository.QRcodeRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class GuestService {

    private final GuestRepository guestRepository;
    private final QRcodeRepository qRcodeRepository;
    private final GuestMapper guestMapper;


    @Transactional
    public GuestDto findById(Long id) {
        Guest guest = new Guest();
        return guestMapper.toDto(guest);
    }


    @Transactional
    public GuestDto create(CreateGuestRequest request) {
        Guest guest = new Guest();
        guest.setName(request.name());

        Guest newGuest = guestRepository.save(guest);
        return guestMapper.toDto(newGuest);
    }

    public GuestDto updateGuest(Long id, UpdateGuestRequest request) {

        Guest guest = guestRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Guest not found"));
        guest.setName(request.name());

        Guest updatedGuest = guestRepository.save(guest);
        return guestMapper.toDto(updatedGuest);
    }

    public void deleteGuest(Long id) {
        guestRepository.deleteById(id);
    }


}
