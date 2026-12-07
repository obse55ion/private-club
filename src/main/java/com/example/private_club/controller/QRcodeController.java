package com.example.private_club.controller;

import com.example.private_club.dto.qr.AccessDto;
import com.example.private_club.dto.qr.QRcodeDto;
import com.example.private_club.service.QRcodeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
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

    @GetMapping("/api/qr/{id}")
    public QRcodeDto getQrCode(@PathVariable UUID id) {
        return qrCodeService.getQrCodeById(id);
    }


    @DeleteMapping("/api/qr/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteQrCode(@PathVariable UUID id) {
        qrCodeService.deleteQrCode(id);
    }


}
