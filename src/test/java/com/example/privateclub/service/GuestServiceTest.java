package com.example.privateclub.service;

import com.example.privateclub.dto.guest.CreateGuestRequest;
import com.example.privateclub.dto.guest.GuestDto;
import com.example.privateclub.dto.guest.UpdateGuestRequest;
import com.example.privateclub.entity.Guest;
import com.example.privateclub.mapper.GuestMapper;
import com.example.privateclub.repository.GuestRepository;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class GuestServiceTest {

    private static final long GUEST_ID = 42L;

    private final GuestRepository repository = mock(GuestRepository.class);
    private final GuestService service = new GuestService(repository, new GuestMapper());

    @Test
    void createsGuestAndReturnsAssignedId() {
        when(repository.save(any(Guest.class))).thenAnswer(invocation -> {
            Guest guest = invocation.getArgument(0);
            guest.setId(GUEST_ID);
            return guest;
        });

        assertThat(service.create(new CreateGuestRequest("Анна")))
                .isEqualTo(new GuestDto(GUEST_ID, "Анна"));
    }

    @Test
    void readsAndListsGuests() {
        Guest guest = new Guest();
        guest.setId(GUEST_ID);
        guest.setName("Анна");
        when(repository.findById(GUEST_ID)).thenReturn(Optional.of(guest));
        when(repository.findAll()).thenReturn(List.of(guest));

        GuestDto expected = new GuestDto(GUEST_ID, "Анна");
        assertThat(service.findById(GUEST_ID)).isEqualTo(expected);
        assertThat(service.findAll()).containsExactly(expected);
    }

    @Test
    void updatesExistingGuest() {
        Guest guest = new Guest();
        guest.setId(GUEST_ID);
        guest.setName("Анна");
        when(repository.findById(GUEST_ID)).thenReturn(Optional.of(guest));
        when(repository.save(guest)).thenReturn(guest);

        assertThat(service.updateGuest(GUEST_ID, new UpdateGuestRequest("Мария")))
                .isEqualTo(new GuestDto(GUEST_ID, "Мария"));
        verify(repository).save(guest);
    }

    @Test
    void deletesExistingGuest() {
        when(repository.existsById(GUEST_ID)).thenReturn(true);

        service.deleteGuest(GUEST_ID);

        verify(repository).deleteById(GUEST_ID);
    }

    @Test
    void rejectsUpdatesAndDeletesForMissingGuest() {
        when(repository.findById(GUEST_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.updateGuest(GUEST_ID, new UpdateGuestRequest("Мария")))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Guest not found");
        assertThatThrownBy(() -> service.deleteGuest(GUEST_ID))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Guest not found");
        verify(repository, never()).save(any(Guest.class));
        verify(repository, never()).deleteById(GUEST_ID);
    }
}
