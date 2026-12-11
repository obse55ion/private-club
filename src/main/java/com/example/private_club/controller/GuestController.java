package com.example.private_club.controller;

import com.example.private_club.dto.guest.CreateGuestRequest;
import com.example.private_club.dto.guest.GuestDto;
import com.example.private_club.dto.guest.UpdateGuestRequest;
import com.example.private_club.service.GuestService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/guest")
public class GuestController {

    private final GuestService guestService;


    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteGuest(@PathVariable @Positive Long id) {
        guestService.deleteGuest(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public GuestDto createGuest(@Valid @RequestBody CreateGuestRequest createGuestRequest) {
        return guestService.create(createGuestRequest);

    }

    @PutMapping("/{id}")
    public GuestDto updateGuest(@PathVariable @Positive Long id, @Valid @RequestBody UpdateGuestRequest updateGuestRequest) {
        return guestService.updateGuest(id, updateGuestRequest);
    }

    @GetMapping
    public List<GuestDto> getGuests() {
        return guestService.findAll();
    }

    @GetMapping("/{id}")
    public GuestDto getGuest(@PathVariable @Positive Long id) {
        return guestService.findById(id);
    }

}
