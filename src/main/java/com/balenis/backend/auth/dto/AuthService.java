package com.balenis.backend.auth.dto;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.balenis.backend.common.Role;
import com.balenis.backend.security.CustomUserDetails;
import com.balenis.backend.security.JwtUtil;
import com.balenis.backend.user.User;
import com.balenis.backend.user.UserRepository;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authManager;
    private final JwtUtil jwtUtil;

    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       AuthenticationManager authManager,
                       JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authManager = authManager;
        this.jwtUtil = jwtUtil;
    }

    public AuthResponse register(RegisterRequest req) {
        userRepository.findByEmail(req.getEmail()).ifPresent(u -> {
            throw new IllegalArgumentException("El email ya está registrado");
        });

        User u = new User();
        u.setNombre(req.getNombre());
        u.setEmail(req.getEmail());
        u.setPasswordHash(passwordEncoder.encode(req.getPassword()));

        // 👇 LÓGICA DE ROL: si viene "ADMIN" lo dejamos ADMIN,
        // en cualquier otro caso => CLIENTE
        Role role;
        if (req.getRol() != null && req.getRol().equalsIgnoreCase("ADMIN")) {
            role = Role.ADMIN;
        } else {
            role = Role.CLIENTE;
        }
        u.setRol(role);

        userRepository.save(u);

        CustomUserDetails cud = new CustomUserDetails(u);
        String token = jwtUtil.generateToken(cud);

        return new AuthResponse(
                token,
                u.getId(),
                u.getNombre(),
                u.getEmail(),
                u.getRol().name()
        );
    }

    public AuthResponse login(LoginRequest req) {
        try {
            UsernamePasswordAuthenticationToken authToken =
                    new UsernamePasswordAuthenticationToken(req.getEmail(), req.getPassword());
            authManager.authenticate(authToken);
        } catch (BadCredentialsException e) {
            throw new BadCredentialsException("Credenciales inválidas");
        }

        User u = userRepository.findByEmail(req.getEmail())
                .orElseThrow(() -> new BadCredentialsException("Usuario no encontrado"));

        if (u.isBloqueado()) {
            throw new BadCredentialsException("Usuario bloqueado");
        }

        CustomUserDetails cud = new CustomUserDetails(u);
        String token = jwtUtil.generateToken(cud);

        return new AuthResponse(token, u.getId(), u.getNombre(), u.getEmail(), u.getRol().name());
    }
}
