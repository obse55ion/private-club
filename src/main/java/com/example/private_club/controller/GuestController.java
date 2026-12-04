package com.example.private_club.controller;

import com.example.private_club.dto.CreateGuestRequest;
import com.example.private_club.dto.GuestDto;
import com.example.private_club.dto.UpdateGuestRequest;
import com.example.private_club.entity.Guest;
import com.example.private_club.service.GuestService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/guest")
public class GuestController {

    private final GuestService guestService;


    @DeleteMapping
    public void deleteGuest(@PathVariable Long id){
        guestService.deleteGuest(id);
    }

    @PostMapping
    public GuestDto createGuest(@RequestBody CreateGuestRequest createGuestRequest){
        return guestService.create(createGuestRequest);

    }

    @PutMapping
    public GuestDto updateGuest(@PathVariable Long id, @RequestBody UpdateGuestRequest updateGuestRequest){
        return guestService.updateGuest(id, updateGuestRequest);
    }

    @GetMapping
    public GuestDto getGuest(@PathVariable Long id){
        return guestService.findById(id);
    }


}
