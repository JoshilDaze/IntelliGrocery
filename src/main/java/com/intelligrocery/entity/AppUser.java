package com.intelligrocery.entity;

import com.intelligrocery.enums.Role;
import jakarta.persistence.*;
import lombok.*;

/**
 * Application user entity for authentication and RBAC.
 * Decoupled from the Customer entity so internal staff can also be users.
 */
@Entity
@Table(name = "app_users", indexes = {
        @Index(name = "idx_user_username", columnList = "username", unique = true)
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AppUser extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "username", nullable = false, unique = true, length = 100)
    private String username;

    @Column(name = "password", nullable = false)
    private String password;

    @Column(name = "full_name", length = 150)
    private String fullName;

    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false, length = 20)
    private Role role;

    @Column(name = "enabled", nullable = false)
    @Builder.Default
    private boolean enabled = true;

    @Override
    public String toString() {
        return "AppUser{id=" + id + ", username='" + username + "', role=" + role + "}";
    }
}
