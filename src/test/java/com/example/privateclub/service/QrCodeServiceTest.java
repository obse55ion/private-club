package com.example.privateclub.service;

import com.example.privateclub.dto.qr.AccessDto;
import com.example.privateclub.entity.Guest;
import com.example.privateclub.entity.QrCode;
import com.example.privateclub.exception.GuestNotFoundException;
import com.example.privateclub.exception.QrCodeNotFoundException;
import com.example.privateclub.exception.QrInactiveException;
import com.example.privateclub.mapper.GuestMapper;
import com.example.privateclub.mapper.QrCodeMapper;
import com.example.privateclub.repository.GuestRepository;
import com.example.privateclub.repository.QrCodeRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class QrCodeServiceTest {

    private static final long GUEST_ID = 42L;
    private static final UUID TOKEN = UUID.fromString("11111111-1111-4111-8111-111111111111");

    private final GuestRepository guests = mock(GuestRepository.class);
    private final QrCodeRepository codes = mock(QrCodeRepository.class);
    private final QrCodeService service = new QrCodeService(codes, guests, new QrCodeMapper(new GuestMapper()));

    @Test
    void consumesTokenBeforeIssuingReplacement() {
        Guest guest = stubLockedGuestWithCode();
        when(codes.deactivateIfActive(TOKEN)).thenReturn(1);
        when(codes.save(any(QrCode.class))).thenAnswer(invocation -> invocation.getArgument(0));

        AccessDto access = service.enterWithQrCode(TOKEN);

        var order = inOrder(guests, codes);
        var replacement = ArgumentCaptor.forClass(QrCode.class);
        order.verify(guests).findByIdForUpdate(GUEST_ID);
        order.verify(codes).deactivateIfActive(TOKEN);
        order.verify(codes).save(replacement.capture());
        assertThat(replacement.getValue().isActive()).isTrue();
        assertThat(replacement.getValue().getGuest()).isSameAs(guest);
        assertThat(replacement.getValue().getCreated_At()).isNotNull();
        assertThat(access.token()).isNotNull().isNotEqualTo(TOKEN);
        assertThat(access).isEqualTo(new AccessDto(replacement.getValue().getToken(), "Анна", GUEST_ID));
    }

    @Test
    void rejectsInactiveCodeWithoutIssuingReplacement() {
        stubLockedGuestWithCode();
        when(codes.deactivateIfActive(TOKEN)).thenReturn(0);

        assertThatThrownBy(() -> service.enterWithQrCode(TOKEN))
                .isInstanceOf(QrInactiveException.class);

        verify(codes, never()).save(any(QrCode.class));
    }

    @Test
    void rejectsUnknownTokenBeforeLockingGuest() {
        when(codes.findByToken(TOKEN)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.enterWithQrCode(TOKEN))
                .isInstanceOf(QrCodeNotFoundException.class);

        verifyNoInteractions(guests);
        verify(codes, never()).deactivateIfActive(TOKEN);
        verify(codes, never()).save(any(QrCode.class));
    }

    @Test
    void rejectsIssuingCodeForMissingGuest() {
        when(guests.findByIdForUpdate(GUEST_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.createQR(GUEST_ID))
                .isInstanceOf(GuestNotFoundException.class);

        verifyNoInteractions(codes);
    }

    private Guest stubLockedGuestWithCode() {
        Guest guest = new Guest();
        guest.setId(GUEST_ID);
        guest.setName("Анна");

        QrCode code = new QrCode();
        code.setGuest(guest);
        code.setToken(TOKEN);

        when(codes.findByToken(TOKEN)).thenReturn(Optional.of(code));
        when(guests.findByIdForUpdate(GUEST_ID)).thenReturn(Optional.of(guest));
        return guest;
    }
}
