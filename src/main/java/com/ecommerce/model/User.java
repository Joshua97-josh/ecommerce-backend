package com.ecommerce.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * User — JPA entity mapped to the `users` table.
 *
 * Lombok annotations:
 *   @Data           → generates getters, setters, toString, equals, hashCode
 *   @NoArgsConstructor → default constructor (required by JPA)
 *   @AllArgsConstructor → constructor with all fields
 */
@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Full display name */
    @Column(nullable = false, length = 100)
    private String name;

    /** Unique email address used for login */
    @Column(nullable = false, unique = true, length = 100)
    private String email;

    /** BCrypt-hashed password — NEVER store plain text */
    @Column(nullable = false, length = 255)
    private String password;

    /**
     * Role determines access:
     *   USER  → regular customer
     *   ADMIN → can manage products and orders
     */
    @Column(nullable = false, length = 20)
    private String role = "USER";
}
