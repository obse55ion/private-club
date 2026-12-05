package com.example.private_club.controller;

import com.example.private_club.dto.AccessDto;
import com.example.private_club.dto.QRcodeDto;
import com.example.private_club.service.QRcodeService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class QRcodeController {

    private final QRcodeService qrCodeService;

    @PostMapping
    public QRcodeDto createQR(@RequestBody Long guestId) {
        return qrCodeService.createQR(guestId);
    }

    @PostMapping("/enter")
    public AccessDto enterWithQRcode(@RequestBody UUID uuid) {
        return qrCodeService.enterWithQRcode(uuid);
    }


    @GetMapping("/guest/{guestId}")
    public List<QRcodeDto> getAllByGuestId(@PathVariable Long guestId) {
        return qrCodeService.findAllByGuestId(guestId);
    }

    @DeleteMapping
    public void deleteQR(@PathVariable UUID uuid) {
        qrCodeService.deleteQR(uuid);
    }

}
