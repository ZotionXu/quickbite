package com.quickbite.security;

import com.quickbite.repository.CustomerRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Locale;

/**
 * Tells Spring Security how to load a user at login: look the email up in the customers table.
 * Spring Security then checks the typed password against the stored BCrypt hash itself.
 */
@Service
public class CustomerUserDetailsService implements UserDetailsService {

    private final CustomerRepository customerRepository;

    public CustomerUserDetailsService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        return customerRepository.findByEmail(email.trim().toLowerCase(Locale.ROOT))
                .map(c -> User.withUsername(c.email())
                        .password(c.password())
                        .disabled(!c.enabled())
                        .roles("CUSTOMER")
                        .build())
                .orElseThrow(() -> new UsernameNotFoundException("No customer with that email"));
    }
}
