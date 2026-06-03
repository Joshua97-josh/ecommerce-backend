// ============================================================
//  UserDetailsServiceImpl.java
//  Location: service/UserDetailsServiceImpl.java
// ============================================================
package com.ecommerce.service;

import com.ecommerce.model.User;
import com.ecommerce.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * UserDetailsServiceImpl — Bridge between our User model and
 * Spring Security's UserDetails interface.
 *
 * Spring Security calls loadUserByUsername() during:
 *   1. Login (to verify credentials)
 *   2. JWT filter (to reload user on each protected request)
 *
 * "Username" here is the email address.
 */
@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UserRepository userRepository;

    /**
     * Loads a user by email and wraps it in Spring Security's
     * UserDetails object with granted authorities.
     *
     * @param email the user's email (used as username)
     * @return UserDetails with email, hashed password, and roles
     * @throws UsernameNotFoundException if no user found with that email
     */
    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {

        // Find the user in DB — throw exception if not found
        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                    new UsernameNotFoundException("User not found with email: " + email)
                );

        // Convert our role string (e.g. "ADMIN") into a GrantedAuthority
        // Spring Security uses these authorities for @PreAuthorize checks
        SimpleGrantedAuthority authority = new SimpleGrantedAuthority(user.getRole());

        // Return a Spring Security UserDetails wrapping our User data
        return new org.springframework.security.core.userdetails.User(
                user.getEmail(),
                user.getPassword(),
                List.of(authority)
        );
    }
}
