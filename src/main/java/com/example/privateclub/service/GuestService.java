package com.example.privateclub.service;


import com.example.privateclub.dto.guest.CreateGuestRequest;
import com.example.privateclub.dto.guest.GuestDto;
import com.example.privateclub.dto.guest.UpdateGuestRequest;
import com.example.privateclub.entity.Guest;
import com.example.privateclub.exception.GuestNotFoundException;
import com.example.privateclub.mapper.GuestMapper;
import com.example.privateclub.repository.GuestRepository;
import lombok.RequiredArgsConstructor;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class GuestService {

    private final GuestRepository guestRepository;
    private final GuestMapper guestMapper;

    @Transactional(readOnly = true)
    public List<GuestDto> findAll() {
        return guestRepository.findAll().stream()
                .map(guestMapper::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public GuestDto findById(Long id) {
        Guest guest = guestRepository.findById(id)
                .orElseThrow(() -> new GuestNotFoundException("Guest not found"));

        return guestMapper.toDto(guest);
    }

    @Transactional
    public GuestDto create(CreateGuestRequest request) {
        Guest guest = new Guest();
        guest.setName(request.name());

        Guest newGuest = guestRepository.save(guest);
        return guestMapper.toDto(newGuest);
    }

    @Transactional
    public GuestDto updateGuest(Long id, UpdateGuestRequest request) {

        Guest guest = guestRepository.findById(id)
                .orElseThrow(() -> new GuestNotFoundException("Guest not found"));
        guest.setName(request.name());

        Guest updatedGuest = guestRepository.save(guest);
        return guestMapper.toDto(updatedGuest);
    }

    @Transactional
    public void deleteGuest(Long id) {
        if (!guestRepository.existsById(id)) {
            throw new GuestNotFoundException("Guest not found");
        }
        guestRepository.deleteById(id);
    }


}
