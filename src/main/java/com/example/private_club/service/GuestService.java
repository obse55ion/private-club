package com.example.private_club.service;


import com.example.private_club.dto.CreateGuestRequest;
import com.example.private_club.dto.GuestDto;
import com.example.private_club.entity.Guest;
import com.example.private_club.mapper.GuestMapper;
import com.example.private_club.repository.GuestRepository;
import com.example.private_club.repository.QRcodeRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.crossstore.ChangeSetPersister;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class GuestService {

    private final GuestRepository guestRepository;
    private final QRcodeRepository qRcodeRepository;
    private final GuestMapper guestMapper;


    public Guest findById(Long id){
        return guestRepository.findById(id)
                .orElseThrow(RuntimeException::new);
    }


    @Transactional
    public GuestDto create(CreateGuestRequest request){
        Guest guest = new Guest();
        guest.setName(request.name());

        Guest newGuest = guestRepository.save(guest);
        return guestMapper.toDto(newGuest);
    }


}
