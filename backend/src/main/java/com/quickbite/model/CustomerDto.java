package com.quickbite.model;

// What we send back about a customer. No password field, on purpose.
public record CustomerDto(
        Long id,
        String email,
        String firstName,
        String lastName
) {
    public static CustomerDto from(CustomerEntity entity) {
        return new CustomerDto(entity.id(), entity.email(), entity.firstName(), entity.lastName());
    }
}
