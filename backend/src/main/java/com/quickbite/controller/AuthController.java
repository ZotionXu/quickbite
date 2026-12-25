package com.quickbite.controller;

import com.quickbite.model.CustomerDto;
import com.quickbite.model.SignUpRequest;
import com.quickbite.service.CustomerService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.User;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Login and logout are handled by Spring Security's filters (see SecurityConfig),
 * so this controller only needs sign-up and "who am I".
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final CustomerService customerService;

    public AuthController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @PostMapping("/signup")
    @ResponseStatus(HttpStatus.CREATED)
    public CustomerDto signUp(@Valid @RequestBody SignUpRequest request) {
        return customerService.signUp(request);
    }

    @GetMapping("/me")
    public CustomerDto me(@AuthenticationPrincipal User user) {
        return customerService.getByEmail(user.getUsername());
    }
}
