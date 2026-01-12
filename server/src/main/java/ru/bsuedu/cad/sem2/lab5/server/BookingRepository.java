package ru.bsuedu.cad.sem2.lab5.server;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findByGuestName(String guestName); // Поиск по имени гостя
}
