package ru.bsuedu.cad.sem2.lab5.server;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // Отключаем CSRF для API
            .csrf(csrf -> csrf.disable())
            
            // Настраиваем Basic Auth для API
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/test").permitAll()  // для проверки доступности
                .requestMatchers("/api/bookings/**").hasAnyRole("GUEST", "RECEPTIONIST", "MANAGER")
                .requestMatchers("/bookings/delete/**").hasAnyRole("RECEPTIONIST", "MANAGER")
                .anyRequest().authenticated()
            )
            // Включаем HTTP Basic Authentication
            .httpBasic(Customizer.withDefaults())
            // Отключаем форму логина для API
            .formLogin(form -> form.disable());
        
        return http.build();
    }
}