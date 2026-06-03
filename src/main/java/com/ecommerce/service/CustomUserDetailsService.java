package com.ecommerce.service;

import com.ecommerce.model.User;
import com.ecommerce.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.context.annotation.Primary;

import java.util.List;

/**
 * CustomUserDetailsService — Tells Spring Security HOW to load a user.
 *
 * Spring Security calls loadUserByUsername() automatically when:
 *   1. The JwtFilter needs to verify a token's subject
 *   2. The AuthenticationManager checks login credentials
 *
 * We use email as the "username" throughout this application.
 */
@Service
@Primary
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    /**
     * Loads a user from the database by email.
     *
     * @param email the email from the JWT token or login form
     * @return Spring Security UserDetails object
     * @throws UsernameNotFoundException if no user has this email
     */
    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {

        // Fetch user from DB — throw if not found
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "No user found with email: " + email));

        // Wrap our User entity in Spring Security's User object
        // GrantedAuthority controls what endpoints the user can access
        return new org.springframework.security.core.userdetails.User(
                user.getEmail(),
                user.getPassword(),
                List.of(new SimpleGrantedAuthority(user.getRole()))  // e.g. "ADMIN" or "USER"
        );
    }
}
