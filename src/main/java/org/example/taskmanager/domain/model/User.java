package org.example.taskmanager.domain.model;

import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Setter;
import lombok.ToString;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

/**
 * APPUSER — DOMAIN ENTITY + SPRING SECURITY USER
 * ----------------------------------------------
 * This class represents a user in your application AND acts as the
 * "official identity" used by Spring Security during authentication.
 * By implementing UserDetails, this class tells Spring Security:
 *  - how to retrieve the username
 *  - how to retrieve the password
 *  - how to retrieve the user's roles/authorities
 *  - whether the account is locked, expired, disabled, etc.
 * Spring Security does NOT work directly with your entity fields.
 * It works with the methods defined in UserDetails.
 * This is why implementing UserDetails is the cleanest and most
 * standard way to integrate your domain user with Spring Security.
 */
@Entity
@Table(name = "users")
public class User implements UserDetails {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    // Username used for authentication
    @Column(nullable = false, unique = true)
    private String username;

    // Password stored in encrypted form (BCrypt)
    @Column(nullable = false)
    private String password;

    // Simple role field (e.g., "USER", "ADMIN")
    @Setter
    @Column(nullable = false)
    private String role;

    // Default constructor required by JPA
    protected User() {
    }

    public User(String username, String password, String role) {
        this.username = username;
        this.password = password;
        this.role = role;
    }

    public UUID getId() {
        return id;
    }
    public String getRole() {
        return  role;
    }

    /**
     * USERNAME
     * --------
     * This is the unique identifier used for authentication.
     * It must match what you use in your login endpoint.
     */
    public String getUsername() {
        return username;
    }

    /**
     * PASSWORD
     * --------
     * Spring Security uses this method to retrieve the encrypted password
     * stored in the database when validating login credentials.
     */
    public String getPassword() {
        return password;
    }

    /**
     * ACCOUNT STATUS METHODS
     * ----------------------
     * These methods allow you to implement advanced account management:
     *  - account expiration
     *  - account locking
     *  - credential expiration
     *  - account disabling
     * For now, we return true everywhere, meaning:
     *  - the account is valid
     *  - the account is not locked
     *  - the password is valid
     *  - the user is enabled
     * You can later connect these to fields in your database if needed.
     */

    @Override
    public boolean isAccountNonExpired() {
        return true; // account never expires
    }

    @Override
    public boolean isAccountNonLocked() {
        return true; // account never locked
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true; // password never expires
    }

    @Override
    public boolean isEnabled() {
        return true; // user always enabled
    }

    /**
     * AUTHORITIES (ROLES)
     * -------------------
     * Spring Security does not work with Strings like "USER" or "ADMIN".
     * It works with GrantedAuthority objects.
     * Here we convert our simple "role" field into a Spring Security authority.
     * IMPORTANT:
     * Spring Security expects roles to start with "ROLE_".
     * So "USER" becomes "ROLE_USER".
     */
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role));
    }
}