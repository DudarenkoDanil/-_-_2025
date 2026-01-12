package ru.bsuedu.cad.sem2.lab5.server;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DataInitializer.class);

    @Autowired
    private GuestRepository guestRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        try {
            createGuestIfNotExists("guest", "guest@hotel.com", "password", Role.GUEST);
            createGuestIfNotExists("reception", "reception@hotel.com", "password", Role.RECEPTIONIST);
            createGuestIfNotExists("manager", "manager@hotel.com", "password", Role.MANAGER);
        } catch (Exception e) {
            logger.error("Ошибка при инициализации данных: ", e);
        }
    }

    private void createGuestIfNotExists(String name,
                                        String email,
                                        String password,
                                        Role role) {
        if (guestRepository.findByName(name).isEmpty()) {
            Guest guest = new Guest(name, email, passwordEncoder.encode(password), role);
            guestRepository.save(guest);
            logger.info("Создан новый пользователь: {}", name);
        } else {
            logger.info("Пользователь с именем {} уже существует в базе", name);
        }
    }
}
