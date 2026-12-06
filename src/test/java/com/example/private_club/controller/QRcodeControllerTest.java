
package com.example.private_club.service;

import com.example.private_club.dto.qr.AccessDto;
import com.example.private_club.entity.Guest;
import com.example.private_club.entity.QRcode;
import com.example.private_club.mapper.QRcodeMapper;
import com.example.private_club.repository.GuestRepository;
import com.example.private_club.repository.QRcodeRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class QRcodeServiceTest {

    @Mock
    private QRcodeRepository qrCodeRepository;

    @Mock
    private GuestRepository guestRepository;

    @Mock
    private QRcodeMapper qrCodeMapper;

    @InjectMocks
    private QRcodeService qrCodeService;

    private Guest guest;
    private QRcode oldQRcode;
    private UUID oldUUID;

    @BeforeEach
    void setUp() {
        guest = new Guest();
        guest.setId(1L);
        guest.setName("Иван Иванов");

        oldUUID = UUID.randomUUID();

        oldQRcode = new QRcode();
        oldQRcode.setActive(true);
        oldQRcode.setGuest(guest);
    }

    @Test
    void enterWithQRcode_shouldCreateNewQRcode() {
        UUID newUUID = UUID.randomUUID();

        when(qrCodeRepository.findById(oldUUID))
                .thenReturn(Optional.of(oldQRcode));

        when(qrCodeRepository.deactivateIfActive(oldUUID))
                .thenReturn(1);

        when(qrCodeRepository.save(any(QRcode.class)))
                .thenAnswer(invocation -> {
                    QRcode qrCode = invocation.getArgument(0);

                    qrCode.setId(newUUID);

                    return qrCode;
                });

        AccessDto result = qrCodeService.enterWithQRcode(oldUUID);

        assertNotNull(result);
        assertEquals(guest.getId(), result.guestId());
        assertEquals(guest.getName(), result.guestName());
        assertEquals(newUUID, result.newQRcode());

        verify(qrCodeRepository).deactivateIfActive(oldUUID);

        verify(qrCodeRepository).save(any(QRcode.class));

        verify(qrCodeRepository).save(argThat(qrCode ->
                qrCode.isActive()
                        && qrCode.getGuest().equals(guest)
        ));
    }

    @Test
    void enterWithQRcode_shouldThrowExceptionWhenQRNotFound() {
        when(qrCodeRepository.findById(oldUUID))
                .thenReturn(Optional.empty());

        assertThrows(
                RuntimeException.class,
                () -> qrCodeService.enterWithQRcode(oldUUID)
        );

        verify(qrCodeRepository, never())
                .deactivateIfActive(any());

        verify(qrCodeRepository, never())
                .save(any(QRcode.class));
    }

    @Test
    void enterWithQRcode_shouldThrowExceptionWhenQRInactive() {
        when(qrCodeRepository.findById(oldUUID))
                .thenReturn(Optional.of(oldQRcode));

        when(qrCodeRepository.deactivateIfActive(oldUUID))
                .thenReturn(0);

        assertThrows(
                RuntimeException.class,
                () -> qrCodeService.enterWithQRcode(oldUUID)
        );

        verify(qrCodeRepository, never())
                .save(any(QRcode.class));
    }

    @Test
    void enterWithQRcode_shouldRejectSecondRequest() {
        when(qrCodeRepository.findById(oldUUID))
                .thenReturn(Optional.of(oldQRcode));

        when(qrCodeRepository.deactivateIfActive(oldUUID))
                .thenReturn(1, 0);

        when(qrCodeRepository.save(any(QRcode.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        assertDoesNotThrow(
                () -> qrCodeService.enterWithQRcode(oldUUID)
        );

        assertThrows(
                RuntimeException.class,
                () -> qrCodeService.enterWithQRcode(oldUUID)
        );

        verify(qrCodeRepository, times(1))
                .save(any(QRcode.class));

        verify(qrCodeRepository, times(2))
                .deactivateIfActive(oldUUID);
    }
}