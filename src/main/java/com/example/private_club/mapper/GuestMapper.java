package com.example.private_club.mapper;

import com.example.private_club.dto.GuestDto;
import com.example.private_club.dto.UpdateGuestRequest;
import com.example.private_club.entity.Guest;
import org.springframework.stereotype.Component;


@Component
public class GuestMapper {

    public GuestDto toDto(Guest guest) {
        return new GuestDto(
                guest.getId(),
                guest.getName()
        );
    }

    public Guest toEntity(GuestDto dto) {
        Guest guest = new Guest();

        guest.setId(dto.id());
        guest.setName(dto.name());

        return guest;
    }
}