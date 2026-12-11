package com.example.private_club.controller;

import com.example.private_club.dto.qr.AccessDto;
import com.example.private_club.dto.qr.QRcodeDto;
import com.example.private_club.service.QRcodeService;
import com.example.private_club.dto.qr.UpdateQrCodeRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping({"/api/qr", "/api/qrCode"})
public class QRcodeController {

    private final QRcodeService qrCodeService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public QRcodeDto createQR(@RequestBody @Positive Long guestId) {
        return qrCodeService.createQR(guestId);
    }

    @PostMapping("/enter")
    public AccessDto enterWithQRcode(@RequestBody UUID uuid) {
        return qrCodeService.enterWithQRcode(uuid);
    }


    @GetMapping("/guest/{guestId}")
    public List<QRcodeDto> getAllByGuestId(@PathVariable @Positive Long guestId) {
        return qrCodeService.findAllByGuestId(guestId);
    }

    @GetMapping("/{id}")
    public QRcodeDto getQrCode(@PathVariable UUID id) {
        return qrCodeService.getQrCodeById(id);
    }


    @PutMapping("/{id}")
    public QRcodeDto updateQrCode(@PathVariable UUID id,
                                  @Valid @RequestBody UpdateQrCodeRequest request) {
        return qrCodeService.updateQrCode(id, request.active());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteQrCode(@PathVariable UUID id) {
        qrCodeService.deleteQrCode(id);
    }


}
