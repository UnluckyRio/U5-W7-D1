package com.example.U5_W7_D1.controller;

import com.example.U5_W7_D1.dto.LoginRequestDTO;
import com.example.U5_W7_D1.dto.LoginResponseDTO;
import com.example.U5_W7_D1.entity.Dipendente;
import com.example.U5_W7_D1.exception.BadRequestException;
import com.example.U5_W7_D1.repository.DipendenteRepository;
import com.example.U5_W7_D1.security.JwtUtil;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private DipendenteRepository dipendenteRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    /**
     * LOGIN - Autenticazione dipendente
     * POST /api/auth/login
     */
    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> login(@Valid @RequestBody LoginRequestDTO loginRequest) {
        Dipendente dipendente = dipendenteRepository.findByEmail(loginRequest.getEmail())
                .orElseThrow(() -> new BadRequestException("Credenziali non valide"));

        if (!passwordEncoder.matches(loginRequest.getPassword(), dipendente.getPassword())) {
            throw new BadRequestException("Credenziali non valide");
        }

        String token = jwtUtil.generateToken(dipendente.getEmail());

        LoginResponseDTO response = new LoginResponseDTO(
                token,
                dipendente.getUsername(),
                dipendente.getEmail(),
                dipendente.getRuolo()
        );

        return ResponseEntity.ok(response);
    }
}

