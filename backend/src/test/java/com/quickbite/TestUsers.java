package com.quickbite;

import com.quickbite.model.SignUpRequest;
import com.quickbite.security.QuickBiteUser;
import com.quickbite.service.CustomerService;

import java.util.UUID;

/** Creates a fresh customer (with an empty cart) for each test, so tests don't share state. */
final class TestUsers {

    private TestUsers() {
    }

    static QuickBiteUser newCustomer(CustomerService customerService) {
        String email = "user-" + UUID.randomUUID() + "@example.com";
        var dto = customerService.signUp(new SignUpRequest(email, "password123", "Test", "User"));
        return new QuickBiteUser(dto.id(), email, "unused", true);
    }
}
