package com.quickbite.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

@Table("customers")
public record CustomerEntity(
        @Id Long id,
        String email,
        String password,   // BCrypt hash, never the plain password
        boolean enabled,
        String firstName,
        String lastName
) {
}
