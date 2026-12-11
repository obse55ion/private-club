package com.example.private_club.service;


import com.example.private_club.dto.guest.CreateGuestRequest;
import com.example.private_club.dto.guest.GuestDto;
import com.example.private_club.dto.guest.UpdateGuestRequest;
import com.example.private_club.entity.Guest;
import com.example.private_club.mapper.GuestMapper;
import com.example.private_club.repository.GuestRepository;
import com.example.private_club.repository.QRcodeRepository;
import lombok.RequiredArgsConstructor;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class GuestService {

    private final GuestRepository guestRepository;
    private final GuestMapper guestMapper;


    public List<GuestDto> findAll() {
        return guestRepository.findAll().stream()
                .map(guestMapper::toDto)
                .toList();
    }

    public GuestDto findById(Long id) {
        Guest guest = guestRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Guest not found"));

        return guestMapper.toDto(guest);
    }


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
        if (!guestRepository.existsById(id)) {
            throw new RuntimeException("Guest not found");
        }

        guestRepository.deleteById(id);
    }


}
