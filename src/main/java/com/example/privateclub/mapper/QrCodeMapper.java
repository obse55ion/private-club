package com.example.privateclub.mapper;

import com.example.privateclub.dto.guest.GuestDto;
import com.example.privateclub.dto.qr.QrCodeDto;
import com.example.privateclub.entity.QrCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@RequiredArgsConstructor
@Component
public class QrCodeMapper {


    private final GuestMapper guestMapper;

    public QrCodeDto toDto(QrCode qrCode) {
        if (qrCode == null) {
            return null;
        }

        GuestDto guestDto = guestMapper.toDto(qrCode.getGuest());

        return new QrCodeDto(
                qrCode.getId(),
                qrCode.isActive(),
                qrCode.getCreated_At(),
                qrCode.getGuest().getId()

        );
    }
}
