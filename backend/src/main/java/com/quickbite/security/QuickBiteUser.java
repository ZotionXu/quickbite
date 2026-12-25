package com.quickbite.security;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;

import java.util.List;

/** The logged-in user. Keeps the customer id so endpoints don't have to look it up by email each time. */
public class QuickBiteUser extends User {

    private final long customerId;

    public QuickBiteUser(long customerId, String email, String passwordHash, boolean enabled) {
        super(email, passwordHash, enabled, true, true, true, List.of(new SimpleGrantedAuthority("ROLE_CUSTOMER")));
        this.customerId = customerId;
    }

    public long getCustomerId() {
        return customerId;
    }
}
