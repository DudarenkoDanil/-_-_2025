package ru.bsuedu.cad.sem2.lab5.server;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface GuestRepository extends JpaRepository<Guest, Long> {
    Optional<Guest> findByName(String name); // Поиск по имени гостя
}
