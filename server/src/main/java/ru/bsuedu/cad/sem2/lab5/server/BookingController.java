package ru.bsuedu.cad.sem2.lab5.server;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    @Autowired
    private BookingRepository bookingRepository;

    // Получить все бронирования
    @GetMapping
    @PreAuthorize("hasAnyRole('GUEST', 'RECEPTIONIST', 'MANAGER')")
    public List<Booking> getAllBookings() {
        return bookingRepository.findAll();
    }

    // Получить бронирование по ID
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('GUEST', 'RECEPTIONIST', 'MANAGER')")
    public ResponseEntity<Booking> getBookingById(@PathVariable Long id) {
        return bookingRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Добавить бронирование (старый эндпоинт оставляем для совместимости)
    @PostMapping("/add")
    @PreAuthorize("hasAnyRole('RECEPTIONIST', 'MANAGER')")
    public ResponseEntity<Booking> addBooking(@RequestBody Booking booking) {
        if (booking.getGuestName() == null || booking.getRoomType() == null || 
            booking.getCheckInDate() == null || booking.getCheckOutDate() == null) {
            return ResponseEntity.badRequest().build();
        }

        if (booking.getBookingStatus() == null || booking.getBookingStatus().isBlank()) {
            booking.setBookingStatus("ACTIVE");
        }

        Booking savedBooking = bookingRepository.save(booking);
        return ResponseEntity.ok(savedBooking);
    }

    // Новый эндпоинт для добавления
    @PostMapping
    @PreAuthorize("hasAnyRole('RECEPTIONIST', 'MANAGER')")
    public ResponseEntity<Booking> createBooking(@RequestBody Booking booking) {
        return addBooking(booking);
    }

    // Удалить бронирование
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('RECEPTIONIST', 'MANAGER')")
    public ResponseEntity<Void> deleteBooking(@PathVariable Long id) {
        if (!bookingRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        bookingRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    // Обновить бронирование
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('RECEPTIONIST', 'MANAGER')")
    public ResponseEntity<Booking> updateBooking(@PathVariable Long id, @RequestBody Booking booking) {
        return bookingRepository.findById(id)
                .map(existingBooking -> {
                    if (booking.getGuestName() != null) {
                        existingBooking.setGuestName(booking.getGuestName());
                    }
                    if (booking.getRoomType() != null) {
                        existingBooking.setRoomType(booking.getRoomType());
                    }
                    if (booking.getCheckInDate() != null) {
                        existingBooking.setCheckInDate(booking.getCheckInDate());
                    }
                    if (booking.getCheckOutDate() != null) {
                        existingBooking.setCheckOutDate(booking.getCheckOutDate());
                    }
                    if (booking.getBookingStatus() != null) {
                        existingBooking.setBookingStatus(booking.getBookingStatus());
                    }
                    Booking updated = bookingRepository.save(existingBooking);
                    return ResponseEntity.ok(updated);
                })
                .orElse(ResponseEntity.notFound().build());
    }
}

// Дополнительный контроллер для тестирования
@RestController
@RequestMapping("/api")
class TestController {
    
    @GetMapping("/test")
    public ResponseEntity<String> test() {
        return ResponseEntity.ok("Сервер работает!");
    }
    
    @GetMapping("/auth-test")
    public ResponseEntity<String> authTest() {
        return ResponseEntity.ok("Аутентификация успешна!");
    }
}