package com.example.private_club.mapper;

import com.example.private_club.dto.guest.GuestDto;
import com.example.private_club.dto.qr.QRcodeDto;
import com.example.private_club.entity.QRcode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@RequiredArgsConstructor
@Component
public class QRcodeMapper {


    private final GuestMapper guestMapper;

    public QRcodeDto toDto(QRcode qrCode) {
        if (qrCode == null) {
            return null;
        }

        GuestDto guestDto = guestMapper.toDto(qrCode.getGuest());

        return new QRcodeDto(
                qrCode.getId(),
                qrCode.isActive(),
                qrCode.getCreated_At(),
                qrCode.getGuest().getId()

        );
    }
}
