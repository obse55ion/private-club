package com.example.private_club.service;

import com.example.private_club.dto.qr.AccessDto;
import com.example.private_club.dto.qr.QRcodeDto;
import com.example.private_club.entity.Guest;
import com.example.private_club.entity.QRcode;
import com.example.private_club.exception.GuestNotFoundException;
import com.example.private_club.exception.QrCodeNotFoundException;
import com.example.private_club.exception.QrInactiveException;
import com.example.private_club.mapper.QRcodeMapper;
import com.example.private_club.repository.GuestRepository;
import com.example.private_club.repository.QRcodeRepository;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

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
        Guest guest = lockGuest(guestId);
        qrCodeRepository.deactivateAllByGuestId(guestId);
        return qrCodeMapper.toDto(issueCode(guest));
    }

    private Guest lockGuest(Long guestId) {
        return guestRepository.findByIdForUpdate(guestId)
                .orElseThrow(() -> new GuestNotFoundException("Guest not found"));
    }

    private QRcode issueCode(Guest guest) {
        QRcode code = new QRcode();
        code.setActive(true);
        code.setCreated_At(LocalDateTime.now());
        code.setGuest(guest);
        code.setToken(UUID.randomUUID());
        return qrCodeRepository.save(code);
    }

    public List<QRcodeDto> findAllByGuestId(Long guestId) {
        List<QRcode> qrCodes = qrCodeRepository.findAllByGuestId(guestId);

        return qrCodes.stream()
                .map(qrCodeMapper::toDto)
                .toList();
    }

    public QRcodeDto getQrCodeById(UUID id) {
        QRcode qrCode = qrCodeRepository.findById(id)
                .orElseThrow(() -> new QrCodeNotFoundException("QR code not found"));

        return qrCodeMapper.toDto(qrCode);
    }

    @Transactional
    public AccessDto enterWithQRcode(UUID token) {
        QRcode qrCode = qrCodeRepository.findByToken(token)
                .orElseThrow(() -> new QrCodeNotFoundException("QR not found"));

        Guest guest = lockGuest(qrCode.getGuest().getId());
        int updatedRows = qrCodeRepository.deactivateIfActive(token);

        if (updatedRows == 0) {
            throw new QrInactiveException("QR is inactive");
        }

        QRcode savedQRcode = issueCode(guest);
        return new AccessDto(
                savedQRcode.getToken(),
                guest.getName(),
                guest.getId()
        );
    }

    @Transactional
    public QRcodeDto updateQrCode(UUID id, boolean active) {
        Long guestId = qrCodeRepository.findGuestIdByCodeId(id)
                .orElseThrow(() -> new QrCodeNotFoundException("QR not found"));
        lockGuest(guestId);
        QRcode code = findQrCode(id);
        if (active && !code.isActive()) {
            qrCodeRepository.deactivateAllByGuestId(guestId);
            code.setToken(UUID.randomUUID());
        }
        code.setActive(active);
        return qrCodeMapper.toDto(code);
    }

    @Transactional
    public void deleteQrCode(UUID id) {
        qrCodeRepository.delete(findQrCode(id));
    }

    @Transactional(readOnly = true)
    private QRcode findQrCode(UUID id) {
        return qrCodeRepository.findById(id)
                .orElseThrow(() -> new QrCodeNotFoundException("QR not found"));
    }
}
