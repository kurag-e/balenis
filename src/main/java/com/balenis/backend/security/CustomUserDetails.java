package com.balenis.backend.security;

import java.util.Collection;
import java.util.List;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.balenis.backend.user.User;


public class CustomUserDetails implements UserDetails {

    private final User user;

    public CustomUserDetails(User user) {
        this.user = user;
    }

    public Long getId() {
        return user.getId();
    }

    public String getRol() {
        return user.getRol().name();  // 👈 ADMIN / CLIENTE
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        // Spring espera "ROLE_ADMIN" / "ROLE_CLIENTE" para hasRole("ADMIN")
        String roleName = "ROLE_" + user.getRol().name();
        return List.of(new SimpleGrantedAuthority(roleName));
    }

    @Override
    public String getPassword() {
        return user.getPasswordHash();
    }

    @Override
    public String getUsername() {
        return user.getEmail();
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return !user.isBloqueado();
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return !user.isBloqueado();
    }

    public User getUser() {
        return user;
    }
}

