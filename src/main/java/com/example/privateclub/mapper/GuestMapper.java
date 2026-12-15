package com.example.privateclub.mapper;

import com.example.privateclub.dto.guest.GuestDto;
import com.example.privateclub.entity.Guest;
import org.springframework.stereotype.Component;


@Component
public class GuestMapper {

    public GuestDto toDto(Guest guest) {
        return new GuestDto(
                guest.getId(),
                guest.getName()
        );
    }

}