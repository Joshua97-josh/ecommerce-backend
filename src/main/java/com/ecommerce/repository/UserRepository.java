// ============================================================
//  UserRepository.java
//  Location: repository/UserRepository.java
// ============================================================
package com.ecommerce.repository;

import com.ecommerce.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * UserRepository — Data access layer for the users table.
 *
 * Spring Data JPA auto-generates:
 *   save(), findById(), findAll(), delete(), count(), etc.
 *
 * Custom query methods use method-name convention.
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Finds a user by email address.
     * Used during login and JWT filter to load UserDetails.
     *
     * @param email the user's email
     * @return Optional<User> — empty if not found
     */
    Optional<User> findByEmail(String email);

    /**
     * Checks if an email is already registered.
     * Used during signup to prevent duplicates.
     */
    boolean existsByEmail(String email);
}
