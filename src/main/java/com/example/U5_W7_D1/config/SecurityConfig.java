package com.example.U5_W7_D1.config;

import com.example.U5_W7_D1.security.JwtAuthenticationFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/auth/**").permitAll()
                        // Dipendenti - Solo ADMIN può creare, modificare ed eliminare
                        .requestMatchers("/api/dipendenti").hasRole("ADMIN") // GET all / POST
                        .requestMatchers("/api/dipendenti/{id}").hasAnyRole("USER", "ADMIN") // GET by id
                        .requestMatchers("/api/dipendenti/username/**").hasAnyRole("USER", "ADMIN")
                        // Viaggi - Solo ADMIN può creare, modificare ed eliminare; USER può solo leggere
                        .requestMatchers("/api/viaggi").permitAll() // GET all
                        .requestMatchers("/api/viaggi/{id}").permitAll() // GET by id
                        .requestMatchers("/api/viaggi/**").hasRole("ADMIN") // Altri metodi solo ADMIN
                        // Prenotazioni - USER può creare e vedere le proprie, ADMIN può tutto
                        .requestMatchers("/api/prenotazioni/**").authenticated()
                        .anyRequest().authenticated()
                )
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}

