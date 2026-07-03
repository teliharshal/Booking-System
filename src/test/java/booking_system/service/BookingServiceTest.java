package booking_system.service;

import booking_system.dto.BookingResponse;
import booking_system.entity.*;
import booking_system.exception.BookingConflictException;
import booking_system.exception.ResourceNotFoundException;
import booking_system.exception.UnAuthorizedException;
import booking_system.repository.BookingRepository;
import booking_system.repository.SlotRepository;
import booking_system.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookingServiceTest {

    @Mock
    private SlotRepository slotRepository;

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private BookingService bookingService;

    private Slot slot;
    private User user;
    private Booking booking;

    @BeforeEach
    void setUp() {
        slot = Slot.builder()
                .id(1L)
                .startTime(LocalDateTime.now().plusHours(1))
                .endTime(LocalDateTime.now().plusHours(2))
                .status(SlotStatus.AVAILABLE)
                .build();

        user = User.builder()
                .id(1L)
                .username("user1")
                .password("password")
                .role(Role.ROLE_USER)   // if your enum is USER instead of ROLE_USER, change here
                .build();

        booking = Booking.builder()
                .id(1L)
                .slot(slot)
                .user(user)
                .status(BookingStatus.ACTIVE)
                .createdAt(LocalDateTime.now())
                .build();
    }

    @Test
    void bookSlot_shouldBookSuccessfully_whenSlotIsAvailable() {
        when(slotRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(slot));
        when(userRepository.findByUsername("user1")).thenReturn(Optional.of(user));
        when(bookingRepository.save(any(Booking.class))).thenReturn(booking);
        when(slotRepository.save(any(Slot.class))).thenReturn(slot);

        BookingResponse response = bookingService.bookSlot(1L, "user1");

        assertNotNull(response);
        assertEquals(1L, response.getBookingId());
        assertEquals(1L, response.getSlotId());
        assertEquals("user1", response.getUsername());
        assertEquals(BookingStatus.ACTIVE, response.getStatus());

        verify(slotRepository).findByIdForUpdate(1L);
        verify(userRepository).findByUsername("user1");
        verify(bookingRepository).save(any(Booking.class));
        verify(slotRepository).save(any(Slot.class));
    }

    @Test
    void bookSlot_shouldThrowException_whenSlotNotFound() {
        when(slotRepository.findByIdForUpdate(1L)).thenReturn(Optional.empty());

        ResourceNotFoundException ex = assertThrows(
                ResourceNotFoundException.class,
                () -> bookingService.bookSlot(1L, "user1")
        );

        assertEquals("Slot not found with id: 1", ex.getMessage());
        verify(slotRepository).findByIdForUpdate(1L);
        verifyNoInteractions(userRepository, bookingRepository);
    }

    @Test
    void bookSlot_shouldThrowException_whenSlotAlreadyBooked() {
        slot.setStatus(SlotStatus.BOOKED);
        when(slotRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(slot));

        BookingConflictException ex = assertThrows(
                BookingConflictException.class,
                () -> bookingService.bookSlot(1L, "user1")
        );

        assertEquals("Slot is already booked", ex.getMessage());
        verify(slotRepository).findByIdForUpdate(1L);
        verifyNoInteractions(userRepository, bookingRepository);
    }

    @Test
    void bookSlot_shouldThrowException_whenUserNotFound() {
        when(slotRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(slot));
        when(userRepository.findByUsername("user1")).thenReturn(Optional.empty());

        ResourceNotFoundException ex = assertThrows(
                ResourceNotFoundException.class,
                () -> bookingService.bookSlot(1L, "user1")
        );

        assertEquals("User not found with username: user1", ex.getMessage());
        verify(slotRepository).findByIdForUpdate(1L);
        verify(userRepository).findByUsername("user1");
        verifyNoInteractions(bookingRepository);
    }

    @Test
    void cancelOwnBooking_shouldCancelSuccessfully_whenBookingBelongsToUser() {
        when(bookingRepository.findByIdAndStatus(1L, BookingStatus.ACTIVE)).thenReturn(Optional.of(booking));
        when(bookingRepository.save(any(Booking.class))).thenReturn(booking);
        when(slotRepository.save(any(Slot.class))).thenReturn(slot);

        String response = bookingService.cancelOwnBooking(1L, "user1");

        assertEquals("Booking cancelled successfully", response);
        assertEquals(BookingStatus.CANCELLED, booking.getStatus());
        assertEquals(SlotStatus.AVAILABLE, slot.getStatus());

        verify(bookingRepository).findByIdAndStatus(1L, BookingStatus.ACTIVE);
        verify(bookingRepository).save(booking);
        verify(slotRepository).save(slot);
    }

    @Test
    void cancelOwnBooking_shouldThrowException_whenBookingNotFound() {
        when(bookingRepository.findByIdAndStatus(1L, BookingStatus.ACTIVE)).thenReturn(Optional.empty());

        ResourceNotFoundException ex = assertThrows(
                ResourceNotFoundException.class,
                () -> bookingService.cancelOwnBooking(1L, "user1")
        );

        assertEquals("Active booking not found with id: 1", ex.getMessage());
        verify(bookingRepository).findByIdAndStatus(1L, BookingStatus.ACTIVE);
        verifyNoMoreInteractions(bookingRepository);
        verifyNoInteractions(slotRepository);
    }

    @Test
    void cancelOwnBooking_shouldThrowException_whenBookingBelongsToAnotherUser() {
        User anotherUser = User.builder()
                .id(2L)
                .username("anotherUser")
                .password("password")
                .role(Role.ROLE_USER)   // if your enum is USER instead of ROLE_USER, change here
                .build();

        booking.setUser(anotherUser);

        when(bookingRepository.findByIdAndStatus(1L, BookingStatus.ACTIVE)).thenReturn(Optional.of(booking));

        UnAuthorizedException ex = assertThrows(
                UnAuthorizedException.class,
                () -> bookingService.cancelOwnBooking(1L, "user1")
        );

        assertEquals("You can cancel only your own booking", ex.getMessage());
        verify(bookingRepository).findByIdAndStatus(1L, BookingStatus.ACTIVE);
        verifyNoMoreInteractions(bookingRepository);
        verifyNoInteractions(slotRepository);
    }

    @Test
    void cancelBookingByAdmin_shouldCancelSuccessfully() {
        when(bookingRepository.findByIdAndStatus(1L, BookingStatus.ACTIVE)).thenReturn(Optional.of(booking));
        when(bookingRepository.save(any(Booking.class))).thenReturn(booking);
        when(slotRepository.save(any(Slot.class))).thenReturn(slot);

        String response = bookingService.cancelBookingByAdmin(1L);

        assertEquals("Booking cancelled by admin successfully", response);
        assertEquals(BookingStatus.CANCELLED, booking.getStatus());
        assertEquals(SlotStatus.AVAILABLE, slot.getStatus());

        verify(bookingRepository).findByIdAndStatus(1L, BookingStatus.ACTIVE);
        verify(bookingRepository).save(booking);
        verify(slotRepository).save(slot);
    }

    @Test
    void cancelBookingByAdmin_shouldThrowException_whenBookingNotFound() {
        when(bookingRepository.findByIdAndStatus(1L, BookingStatus.ACTIVE)).thenReturn(Optional.empty());

        ResourceNotFoundException ex = assertThrows(
                ResourceNotFoundException.class,
                () -> bookingService.cancelBookingByAdmin(1L)
        );

        assertEquals("Active booking not found with id: 1", ex.getMessage());
        verify(bookingRepository).findByIdAndStatus(1L, BookingStatus.ACTIVE);
        verifyNoMoreInteractions(bookingRepository);
        verifyNoInteractions(slotRepository);
    }
}