package com.balenis.backend.user;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.balenis.backend.security.CustomUserDetails;

@RestController
@RequestMapping("/api/users")
@CrossOrigin
public class UserController {

    private final UserRepository userRepository;

    public UserController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping("/me")
    public User getMe(@AuthenticationPrincipal CustomUserDetails currentUser) {
        return currentUser.getUser();
    }

    @PutMapping("/me")
    public User updateMe(@AuthenticationPrincipal CustomUserDetails currentUser,
                         @RequestBody User updated) {
        User u = currentUser.getUser();
        u.setNombre(updated.getNombre());
        u.setTelefono(updated.getTelefono());
        u.setDireccion(updated.getDireccion());
        return userRepository.save(u);
    }
}
