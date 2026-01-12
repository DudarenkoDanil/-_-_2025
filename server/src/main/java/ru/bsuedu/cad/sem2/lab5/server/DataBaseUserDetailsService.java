package ru.bsuedu.cad.sem2.lab5.server;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class DataBaseUserDetailsService implements UserDetailsService {

    private final GuestRepository guestRepository;

    public DataBaseUserDetailsService(GuestRepository guestRepository) {
        this.guestRepository = guestRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Guest guest = guestRepository.findByName(username)
                .orElseThrow(() -> new UsernameNotFoundException("Пользователь не найден: " + username));

        // Возвращаем UserDetails с зашифрованным паролем (он уже зашифрован в DataInitializer)
        return org.springframework.security.core.userdetails.User.builder()
                .username(guest.getName())
                .password(guest.getPassword()) // Пароль уже зашифрован BCrypt
                .roles(guest.getRole().name())
                .build();
    }
}