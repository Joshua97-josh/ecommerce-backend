// ============================================================
//  AuthResponse.java  |  dto/AuthResponse.java
//  Sent back to the client after successful login / register
// ============================================================
package com.ecommerce.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * AuthResponse — returned to the frontend after login or register.
 *
 * The frontend stores the token in localStorage and attaches it
 * to every subsequent request as: Authorization: Bearer <token>
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class AuthResponse {

    /** JWT Bearer token */
    private String token;

    /** User's display name */
    private String name;

    /** User's email (also the JWT subject) */
    private String email;

    /** USER or ADMIN — used to show/hide admin menu on frontend */
    private String role;

    /** Database ID — used when calling cart/order endpoints */
    private Long userId;
}
