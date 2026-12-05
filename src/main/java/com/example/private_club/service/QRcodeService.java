package com.example.private_club.service;

import com.example.private_club.dto.AccessDto;
import com.example.private_club.dto.GuestDto;
import com.example.private_club.dto.QRcodeDto;
import com.example.private_club.entity.Guest;
import com.example.private_club.entity.QRcode;
import com.example.private_club.mapper.QRcodeMapper;
import com.example.private_club.repository.GuestRepository;
import com.example.private_club.repository.QRcodeRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class QRcodeService {

    private final QRcodeRepository qrCodeRepository;
    private final GuestRepository guestRepository;
    private final QRcodeMapper qrCodeMapper;


    @Transactional
    public QRcodeDto createQR(Long guestId){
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
    public AccessDto enterWithQRcode(UUID uuid){
        QRcode qRcode = qrCodeRepository.findById(uuid)
                .orElseThrow(() -> new RuntimeException("QR not found"));
        if (!qRcode.isActive()){
            throw new RuntimeException("QR is inactive");
        }
        Guest guest = qRcode.getGuest();
        qRcode.setActive(false);
        QRcodeDto newQRcode = createQR(guest.getId());
        return new AccessDto(
                guest.getId(),
                guest.getName(),
                newQRcode.id()
        );
    }

    public void deleteQR(UUID uuid){
        if (!qrCodeRepository.existsById(uuid)) {
            throw new RuntimeException("QR code not found");
        }
        qrCodeRepository.deleteById(uuid);
    }
}
