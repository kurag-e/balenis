package com.balenis.backend.user;

import java.util.List;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/users")
@CrossOrigin
public class AdminUserController {

    private final UserRepository userRepository;

    public AdminUserController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping
    public List<User> list(@RequestParam(required = false) String q) {
        if (q == null || q.isBlank()) {
            return userRepository.findAll();
        }
        return userRepository.findByNombreContainingIgnoreCaseOrEmailContainingIgnoreCase(q, q);
    }

    @PatchMapping("/{id}/block")
    public User block(@PathVariable Long id) {
        User u = userRepository.findById(id).orElseThrow();
        u.setBloqueado(true);
        return userRepository.save(u);
    }

    @PatchMapping("/{id}/unblock")
    public User unblock(@PathVariable Long id) {
        User u = userRepository.findById(id).orElseThrow();
        u.setBloqueado(false);
        return userRepository.save(u);
    }

    @PutMapping("/{id}")
    public User update(@PathVariable Long id, @RequestBody User updated) {
        User u = userRepository.findById(id).orElseThrow();
        u.setNombre(updated.getNombre());
        u.setTelefono(updated.getTelefono());
        u.setDireccion(updated.getDireccion());
        return userRepository.save(u);
    }
}
