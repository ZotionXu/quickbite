package com.quickbite.service;

import com.quickbite.model.CartEntity;
import com.quickbite.model.CustomerDto;
import com.quickbite.model.CustomerEntity;
import com.quickbite.model.SignUpRequest;
import com.quickbite.repository.CartRepository;
import com.quickbite.repository.CustomerRepository;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final CartRepository cartRepository;
    private final PasswordEncoder passwordEncoder;

    public CustomerService(CustomerRepository customerRepository,
                           CartRepository cartRepository,
                           PasswordEncoder passwordEncoder) {
        this.customerRepository = customerRepository;
        this.cartRepository = cartRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Creates the customer and their empty cart in one transaction:
     * either both rows are saved or neither is.
     */
    @Transactional
    public CustomerDto signUp(SignUpRequest request) {
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        if (customerRepository.existsByEmail(email)) {
            throw new EmailAlreadyUsedException(email);
        }
        CustomerEntity saved;
        try {
            saved = customerRepository.save(new CustomerEntity(
                    null, email, passwordEncoder.encode(request.password()), true,
                    request.firstName().trim(), request.lastName().trim()));
        } catch (DuplicateKeyException e) {
            // two sign-ups with the same email at the same moment: the UNIQUE index catches the second one
            throw new EmailAlreadyUsedException(email);
        }
        cartRepository.save(new CartEntity(null, saved.id()));
        return CustomerDto.from(saved);
    }

    public CustomerDto getById(long customerId) {
        return customerRepository.findById(customerId)
                .map(CustomerDto::from)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));
    }
}
