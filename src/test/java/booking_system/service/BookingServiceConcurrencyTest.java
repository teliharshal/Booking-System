package booking_system.service;

import booking_system.entity.*;
import booking_system.exception.BookingConflictException;
import booking_system.repository.BookingRepository;
import booking_system.repository.SlotRepository;
import booking_system.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
class BookingServiceConcurrencyTest {

    @Autowired
    private BookingService bookingService;

    @Autowired
    private SlotRepository slotRepository;

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private UserRepository userRepository;

    private Slot slot;
    private User user;

    @BeforeEach
    void setUp() {
        bookingRepository.deleteAll();
        slotRepository.deleteAll();
        userRepository.deleteAll();

        user = userRepository.save(
                User.builder()
                        .username("user1")
                        .password("password")
                        .role(Role.ROLE_USER)
                        .build()
        );

        slot = slotRepository.save(
                Slot.builder()
                        .startTime(LocalDateTime.now().plusHours(1))
                        .endTime(LocalDateTime.now().plusHours(2))
                        .status(SlotStatus.AVAILABLE)
                        .build()
        );
    }

    @Test
    void shouldAllowOnlyOneBookingWhenMultipleUsersTryToBookSameSlotConcurrently() throws InterruptedException {
        int numberOfThreads = 10;

        ExecutorService executorService = Executors.newFixedThreadPool(numberOfThreads);

        CountDownLatch readyLatch = new CountDownLatch(numberOfThreads);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(numberOfThreads);

        List<String> results = new CopyOnWriteArrayList<>();

        for (int i = 0; i < numberOfThreads; i++) {
            executorService.submit(() -> {
                try {
                    readyLatch.countDown();
                    startLatch.await();

                    bookingService.bookSlot(slot.getId(), "user1");
                    results.add("SUCCESS");

                } catch (BookingConflictException e) {
                    results.add("FAILED");
                } catch (Exception e) {
                    results.add("FAILED");
                } finally {
                    doneLatch.countDown();
                }
            });
        }

        // wait until all threads are ready
        readyLatch.await();

        // start all threads at same time
        startLatch.countDown();

        // wait until all threads complete
        doneLatch.await();

        executorService.shutdown();

        long successCount = results.stream().filter(r -> r.equals("SUCCESS")).count();
        long failedCount = results.stream().filter(r -> r.equals("FAILED")).count();

        long activeBookings = bookingRepository.countBySlotIdAndStatus(slot.getId(), BookingStatus.ACTIVE);
        Slot updatedSlot = slotRepository.findById(slot.getId()).orElseThrow();

        // PRINT OUTPUT FOR VIDEO / DEMO
        System.out.println("========================================");
        System.out.println("SUCCESS COUNT  = " + successCount);
        System.out.println("FAILED COUNT   = " + failedCount);
        System.out.println("ACTIVE BOOKINGS = " + activeBookings);
        System.out.println("SLOT STATUS    = " + updatedSlot.getStatus());
        System.out.println("========================================");

        // Assertions
        assertEquals(1, successCount);
        assertEquals(numberOfThreads - 1, failedCount);
        assertEquals(1, activeBookings);
        assertEquals(SlotStatus.BOOKED, updatedSlot.getStatus());
    }
}