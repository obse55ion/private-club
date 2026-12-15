package com.example.privateclub.controller;

import com.example.privateclub.dto.guest.CreateGuestRequest;
import com.example.privateclub.dto.guest.GuestDto;
import com.example.privateclub.dto.guest.UpdateGuestRequest;
import com.example.privateclub.service.GuestService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class GuestControllerTest {

    private static final String GUESTS_PATH = "/api/guests";
    private static final String GUEST_PATH = GUESTS_PATH + "/{id}";
    private static final long GUEST_ID = 42L;

    private final GuestService guestService = mock(GuestService.class);
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.standaloneSetup(new GuestController(guestService)).build();
    }

    @Test
    void listsGuests() throws Exception {
        when(guestService.findAll()).thenReturn(List.of(
                new GuestDto(GUEST_ID, "Анна"),
                new GuestDto(43L, "Борис")));

        mvc.perform(get(GUESTS_PATH))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(GUEST_ID))
                .andExpect(jsonPath("$[0].name").value("Анна"))
                .andExpect(jsonPath("$[1].id").value(43))
                .andExpect(jsonPath("$[1].name").value("Борис"));

        verify(guestService).findAll();
    }

    @ParameterizedTest
    @ValueSource(strings = {GUESTS_PATH + "/42", GUESTS_PATH + "?id=42"})
    void readsGuestById(String path) throws Exception {
        when(guestService.findById(GUEST_ID)).thenReturn(new GuestDto(GUEST_ID, "Анна"));

        mvc.perform(get(path))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(GUEST_ID))
                .andExpect(jsonPath("$.name").value("Анна"));

        verify(guestService).findById(GUEST_ID);
    }

    @Test
    void createsGuestAndReturnsCreated() throws Exception {
        var request = new CreateGuestRequest("Анна");
        when(guestService.create(request)).thenReturn(new GuestDto(GUEST_ID, "Анна"));

        mvc.perform(post(GUESTS_PATH)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Анна"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(GUEST_ID))
                .andExpect(jsonPath("$.name").value("Анна"));

        verify(guestService).create(request);
    }

    @Test
    void updatesGuest() throws Exception {
        var request = new UpdateGuestRequest("Мария");
        when(guestService.updateGuest(GUEST_ID, request)).thenReturn(new GuestDto(GUEST_ID, "Мария"));

        mvc.perform(put(GUEST_PATH, GUEST_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Мария"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(GUEST_ID))
                .andExpect(jsonPath("$.name").value("Мария"));

        verify(guestService).updateGuest(GUEST_ID, request);
    }

    @Test
    void deletesGuestAndReturnsNoContent() throws Exception {
        mvc.perform(delete(GUEST_PATH, GUEST_ID))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        verify(guestService).deleteGuest(GUEST_ID);
    }

    @ParameterizedTest
    @ValueSource(strings = {"{}", "{\"name\":\" \"}"})
    void rejectsMissingOrBlankNameOnCreate(String body) throws Exception {
        mvc.perform(post(GUESTS_PATH)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(guestService);
    }

    @Test
    void rejectsNameLongerThan255CharactersOnUpdate() throws Exception {
        mvc.perform(put(GUEST_PATH, GUEST_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"%s"}
                                """.formatted("а".repeat(256))))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(guestService);
    }

    @Test
    void rejectsNonPositiveIdOnUpdate() throws Exception {
        mvc.perform(put(GUEST_PATH, 0)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Мария"}
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(guestService);
    }

    @ParameterizedTest
    @ValueSource(strings = {GUESTS_PATH + "/abc", GUESTS_PATH + "?id=abc"})
    void rejectsNonNumericId(String path) throws Exception {
        mvc.perform(get(path))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(guestService);
    }
}
