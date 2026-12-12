package com.example.privateclub.service;

import com.example.privateclub.dto.qr.AccessDto;
import com.example.privateclub.dto.qr.QrCodeDto;
import com.example.privateclub.entity.Guest;
import com.example.privateclub.entity.QrCode;
import com.example.privateclub.exception.GuestNotFoundException;
import com.example.privateclub.exception.QrCodeNotFoundException;
import com.example.privateclub.exception.QrInactiveException;
import com.example.privateclub.mapper.QrCodeMapper;
import com.example.privateclub.repository.GuestRepository;
import com.example.privateclub.repository.QrCodeRepository;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class QrCodeService {

    private final QrCodeRepository qrCodeRepository;
    private final GuestRepository guestRepository;
    private final QrCodeMapper qrCodeMapper;


    @Transactional
    public QrCodeDto createQR(Long guestId) {
        Guest guest = lockGuest(guestId);
        qrCodeRepository.deactivateAllByGuestId(guestId);
        return qrCodeMapper.toDto(issueCode(guest));
    }

    private Guest lockGuest(Long guestId) {
        return guestRepository.findByIdForUpdate(guestId)
                .orElseThrow(() -> new GuestNotFoundException("Guest not found"));
    }

    private QrCode issueCode(Guest guest) {
        QrCode code = new QrCode();
        code.setActive(true);
        code.setCreated_At(LocalDateTime.now());
        code.setGuest(guest);
        code.setToken(UUID.randomUUID());
        return qrCodeRepository.save(code);
    }

    @Transactional
    public List<QrCodeDto> findAllByGuestId(Long guestId) {
        List<QrCode> qrCodes = qrCodeRepository.findAllByGuestId(guestId);

        return qrCodes.stream()
                .map(qrCodeMapper::toDto)
                .toList();
    }

    @Transactional
    public QrCodeDto getQrCodeById(UUID id) {
        QrCode qrCode = qrCodeRepository.findById(id)
                .orElseThrow(() -> new QrCodeNotFoundException("QR code not found"));

        return qrCodeMapper.toDto(qrCode);
    }

    @Transactional
    public AccessDto enterWithQrCode(UUID token) {
        QrCode qrCode = qrCodeRepository.findByToken(token)
                .orElseThrow(() -> new QrCodeNotFoundException("QR not found"));

        Guest guest = lockGuest(qrCode.getGuest().getId());
        int updatedRows = qrCodeRepository.deactivateIfActive(token);

        if (updatedRows == 0) {
            throw new QrInactiveException("QR is inactive");
        }

        QrCode savedQrCode = issueCode(guest);
        return new AccessDto(
                savedQrCode.getToken(),
                guest.getName(),
                guest.getId()
        );
    }

    @Transactional
    public QrCodeDto updateQrCode(UUID id, boolean active) {
        Long guestId = qrCodeRepository.findGuestIdByCodeId(id)
                .orElseThrow(() -> new QrCodeNotFoundException("QR not found"));
        lockGuest(guestId);
        QrCode code = findQrCode(id);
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

    private QrCode findQrCode(UUID id) {
        return qrCodeRepository.findById(id)
                .orElseThrow(() -> new QrCodeNotFoundException("QR not found"));
    }
}
