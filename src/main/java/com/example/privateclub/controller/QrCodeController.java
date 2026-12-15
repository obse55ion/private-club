package com.example.privateclub.controller;

import com.example.privateclub.dto.qr.AccessDto;
import com.example.privateclub.dto.qr.CreateQrCodeRequest;
import com.example.privateclub.dto.qr.QrCodeDto;
import com.example.privateclub.dto.qr.UpdateQrCodeRequest;
import com.example.privateclub.service.QrCodeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/qr")
public class QrCodeController {

    private final QrCodeService qrCodeService;

    @PostMapping("/create")
    @ResponseStatus(HttpStatus.CREATED)
    public QrCodeDto createQR(@RequestBody @Valid CreateQrCodeRequest createQrCodeRequest) {
        return qrCodeService.createQR(createQrCodeRequest.guestId());
    }

    @PostMapping("/enter")
    public AccessDto enterWithQrCode(@RequestBody UUID uuid) {
        return qrCodeService.enterWithQrCode(uuid);
    }

    @GetMapping("/all")
    public List<QrCodeDto> getAllQrCode() {
        return qrCodeService.getAllQrCode();
    }

    @GetMapping("/{id}")
    public QrCodeDto getQrCode(@PathVariable UUID id) {
        return qrCodeService.getQrCodeById(id);
    }

    @PutMapping("/{id}")
    public QrCodeDto updateQrCode(@PathVariable UUID id,
                                  @RequestBody @Valid UpdateQrCodeRequest request) {
        return qrCodeService.updateQrCode(id, request.active());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteQrCode(@PathVariable UUID id) {
        qrCodeService.deleteQrCode(id);
    }


}
