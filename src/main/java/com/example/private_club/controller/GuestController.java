package com.example.private_club.controller;

import com.example.private_club.dto.guest.CreateGuestRequest;
import com.example.private_club.dto.guest.GuestDto;
import com.example.private_club.dto.guest.UpdateGuestRequest;
import com.example.private_club.service.GuestService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/guest")
public class GuestController {

    private final GuestService guestService;


    @DeleteMapping("/{id}")
    public void deleteGuest(@PathVariable Long id){
        guestService.deleteGuest(id);
    }

    @PostMapping
    public GuestDto createGuest(@RequestBody CreateGuestRequest createGuestRequest){
        return guestService.create(createGuestRequest);

    }

    @PutMapping("/{id}")
    public GuestDto updateGuest(@PathVariable Long id, @RequestBody UpdateGuestRequest updateGuestRequest){
        return guestService.updateGuest(id, updateGuestRequest);
    }

    @GetMapping("/{id}")
    public GuestDto getGuest(@PathVariable Long id){
        return guestService.findById(id);
    }

}
