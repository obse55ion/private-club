package com.example.private_club.controller;

import com.example.private_club.entity.Guest;
import com.example.private_club.entity.QRcode;
import com.example.private_club.exception.QrCodeNotFoundException;
import com.example.private_club.exception.QrInactiveException;
import com.example.private_club.mapper.GuestMapper;
import com.example.private_club.mapper.QRcodeMapper;
import com.example.private_club.repository.GuestRepository;
import com.example.private_club.repository.QRcodeRepository;
import com.example.private_club.service.QRcodeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class QRcodeCrudTest {

    private static final UUID QR_ID =
            UUID.fromString("11111111-1111-4111-8111-111111111111");
    private static final long GUEST_ID = 1L;
    private static final String QR_PATH = "/api/qr/{id}";
    private QRcodeService qRcodeService;
    private final GuestRepository guests = mock(GuestRepository.class);
    private final QRcodeRepository codes = mock(QRcodeRepository.class);
    private final Guest guest = new Guest();
    private final QRcode code = new QRcode();
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        guest.setId(GUEST_ID);
        guest.setName("Иванов Иван Иванович");

        code.setId(QR_ID);
        code.setGuest(guest);
        code.setActive(true);
        code.setCreated_At(LocalDateTime.of(2026, 1, 1, 12, 0));

        QRcodeMapper mapper = new QRcodeMapper(new GuestMapper());
        this.qRcodeService = new QRcodeService(codes, guests, mapper);
        mvc = MockMvcBuilders.standaloneSetup(new QRcodeController(qRcodeService)).build();
    }

    @Test
    void createsActiveCodeForGuest() throws Exception {
        when(guests.findByIdForUpdate(GUEST_ID)).thenReturn(Optional.of(guest));
        when(codes.save(any(QRcode.class))).thenAnswer(call -> {
            QRcode created = call.getArgument(0);
            assertSame(guest, created.getGuest());
            assertTrue(created.isActive());
            assertNotNull(created.getCreated_At());
            created.setId(QR_ID);
            return created;
        });

        mvc.perform(post("/api/qr")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("1"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(QR_ID.toString()))
                .andExpect(jsonPath("$.guestId").value(1))
                .andExpect(jsonPath("$.active").value(true));

        var order = inOrder(codes);
        order.verify(codes).deactivateAllByGuestId(GUEST_ID);
        order.verify(codes).save(any(QRcode.class));
    }

    @Test
    void listsCodesForGuest() throws Exception {
        when(codes.findAllByGuestId(GUEST_ID)).thenReturn(List.of(code));

        mvc.perform(get("/api/qr/guest/{guestId}", GUEST_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(QR_ID.toString()));
    }

    @Test
    void readsCodeByUuid() throws Exception {
        when(codes.findById(QR_ID)).thenReturn(Optional.of(code));

        mvc.perform(get(QR_PATH, QR_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(QR_ID.toString()))
                .andExpect(jsonPath("$.guestId").value(1))
                .andExpect(jsonPath("$.active").value(true));
    }

    @Test
    void deletesCodeAndReturnsNoContent() throws Exception {
        when(codes.findById(QR_ID)).thenReturn(Optional.of(code));

        mvc.perform(delete(QR_PATH, QR_ID))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        verify(codes).delete(code);
    }

    @Test
    void rejectsUnknownTokenWithoutIssuingNewCode() {
        UUID unknownToken = QR_ID;
        when(codes.findByToken(unknownToken)).thenReturn(Optional.empty());

        assertThrows(
                QrCodeNotFoundException.class,
                () -> qRcodeService.enterWithQRcode(unknownToken)
        );

        verifyNoInteractions(guests);
        verify(codes, never()).deactivateIfActive(unknownToken);
        verify(codes, never()).save(any(QRcode.class));
    }

    @Test
    void rejectsAlreadyUsedTokenWithoutIssuingNewCode() {
        UUID oldToken = QR_ID;
        code.setToken(oldToken);

        when(codes.findByToken(oldToken)).thenReturn(Optional.of(code));
        when(guests.findByIdForUpdate(GUEST_ID)).thenReturn(Optional.of(guest));
        when(codes.deactivateIfActive(oldToken)).thenReturn(0);

        assertThrows(
                QrInactiveException.class,
                () -> qRcodeService.enterWithQRcode(oldToken)
        );

        verify(codes, never()).save(any(QRcode.class));
    }

}