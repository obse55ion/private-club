package com.example.private_club.service;

import com.example.private_club.dto.qr.AccessDto;
import com.example.private_club.dto.qr.QRcodeDto;
import com.example.private_club.entity.Guest;
import com.example.private_club.entity.QRcode;
import com.example.private_club.mapper.QRcodeMapper;
import com.example.private_club.repository.GuestRepository;
import com.example.private_club.repository.QRcodeRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class QRcodeService {

    private final QRcodeRepository qrCodeRepository;
    private final GuestRepository guestRepository;
    private final QRcodeMapper qrCodeMapper;


    @Transactional
    public QRcodeDto createQR(Long guestId) {
        Guest guest = guestRepository.findById(guestId)
                .orElseThrow(() -> new RuntimeException("Guest not found"));

        QRcode qRcode = new QRcode();
        qRcode.setActive(true);
        qRcode.setCreated_at(LocalDateTime.now());
        qRcode.setGuest(guest);

        return qrCodeMapper.toDto(qrCodeRepository.save(qRcode));
    }

    public List<QRcodeDto> findAllByGuestId(Long guestId){
        List<QRcode> qrCodes = qrCodeRepository.findAllByGuestId(guestId);

        return qrCodes.stream()
                .map(qrCodeMapper::toDto)
                .toList();
    }

    public QRcodeDto getQrCodeById(UUID id){
        QRcode qrCode = qrCodeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("QR code not found"));

        return qrCodeMapper.toDto(qrCode);
    }

    @Transactional
    public AccessDto enterWithQRcode(UUID uuid) {
        QRcode qrCode = qrCodeRepository.findById(uuid)
                .orElseThrow(() -> new RuntimeException("QR not found"));

        int updatedRows = qrCodeRepository.deactivateIfActive(uuid);

        if (updatedRows == 0) {
            throw new RuntimeException("QR is inactive");
        }

        Guest guest = qrCode.getGuest();

        QRcode newQRcode = new QRcode();
        newQRcode.setActive(true);
        newQRcode.setCreated_at(LocalDateTime.now());
        newQRcode.setGuest(guest);

        QRcode savedQRcode = qrCodeRepository.save(newQRcode);

        return new AccessDto(
                guest.getId(),
                guest.getName(),
                savedQRcode.getId()
        );
    }

    @Transactional
    public void deleteQrCode(UUID id) {
        qrCodeRepository.delete(findQrCode(id));
    }

    private QRcode findQrCode(UUID id) {
        return qrCodeRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "QR code not found"));
    }
}
