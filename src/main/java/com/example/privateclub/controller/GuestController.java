package com.example.privateclub.controller;

import com.example.privateclub.dto.guest.CreateGuestRequest;
import com.example.privateclub.dto.guest.GuestDto;
import com.example.privateclub.dto.guest.UpdateGuestRequest;
import com.example.privateclub.service.GuestService;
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
    public void deleteGuest(@PathVariable @Valid Long id) {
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
    public List<GuestDto> getAllGuests() {
        return guestService.findAll();
    }

    @GetMapping(params = "id")
    public GuestDto getGuestById(@RequestParam @Valid Long id) {
        return guestService.findById(id);
    }

    @GetMapping("/{id}")
    public GuestDto getGuest(@PathVariable @Valid Long id) {
        return guestService.findById(id);
    }

}
