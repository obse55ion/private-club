package com.example.privateclub.controller;

import com.example.privateclub.dto.guest.CreateGuestRequest;
import com.example.privateclub.dto.guest.GuestDto;
import com.example.privateclub.dto.guest.UpdateGuestRequest;
import com.example.privateclub.service.GuestService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/guests")
public class GuestController {

    private final GuestService guestService;


    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteGuest(@PathVariable Long id) {
        guestService.deleteGuest(id);
    }

    @PostMapping("/create")
    @ResponseStatus(HttpStatus.CREATED)
    public GuestDto createGuest(@RequestBody @Valid CreateGuestRequest createGuestRequest) {
        return guestService.create(createGuestRequest);

    }

    @PutMapping("/{id}")
    public GuestDto updateGuest(@PathVariable Long id, @RequestBody @Valid UpdateGuestRequest updateGuestRequest) {
        return guestService.updateGuest(id, updateGuestRequest);
    }

    @GetMapping("/all")
    public List<GuestDto> getAllGuests() {
        return guestService.findAll();
    }

    @GetMapping("/{id}")
    public GuestDto getGuest(@PathVariable Long id) {
        return guestService.findById(id);
    }

}
