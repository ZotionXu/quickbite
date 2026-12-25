package com.quickbite;

import com.quickbite.repository.CartRepository;
import com.quickbite.repository.CustomerRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthApiTest {

    @Autowired
    MockMvc mockMvc;
    @Autowired
    CustomerRepository customerRepository;
    @Autowired
    CartRepository cartRepository;

    private String newEmail() {
        return "user-" + UUID.randomUUID() + "@example.com";
    }

    private void signUp(String email, String password) throws Exception {
        mockMvc.perform(post("/api/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email": "%s", "password": "%s", "first_name": "Zotion", "last_name": "Xu"}
                                """.formatted(email, password)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value(email))
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    void signUpStoresHashedPasswordAndCreatesCart() throws Exception {
        String email = newEmail();
        signUp(email, "correct-horse");

        var customer = customerRepository.findByEmail(email).orElseThrow();
        assertThat(customer.password()).startsWith("$2a$").isNotEqualTo("correct-horse");
        assertThat(cartRepository.findByCustomerId(customer.id())).isPresent();
    }

    @Test
    void signUpLoginAndMe() throws Exception {
        String email = newEmail();
        signUp(email, "correct-horse");

        MockHttpSession session = (MockHttpSession) mockMvc.perform(post("/api/auth/login")
                        .param("email", email)
                        .param("password", "correct-horse"))
                .andExpect(status().isOk())
                .andReturn().getRequest().getSession();

        mockMvc.perform(get("/api/auth/me").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(email))
                .andExpect(jsonPath("$.first_name").value("Zotion"));

        mockMvc.perform(post("/api/auth/logout").session(session))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/auth/me").session(session))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void wrongPasswordGives401() throws Exception {
        String email = newEmail();
        signUp(email, "correct-horse");

        mockMvc.perform(post("/api/auth/login").param("email", email).param("password", "wrong-pass"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void sameEmailTwiceGives409() throws Exception {
        String email = newEmail();
        signUp(email, "correct-horse");

        mockMvc.perform(post("/api/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email": "%s", "password": "another-pass", "first_name": "A", "last_name": "B"}
                                """.formatted(email.toUpperCase())))
                .andExpect(status().isConflict());
    }

    @Test
    void badSignUpInputGives400() throws Exception {
        mockMvc.perform(post("/api/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email": "not-an-email", "password": "short", "first_name": "A", "last_name": "B"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("email must be a well-formed email address; password must be 8 to 72 characters"));
    }

    @Test
    void meWithoutLoginGives401ButMenusStayPublic() throws Exception {
        mockMvc.perform(get("/api/auth/me")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/restaurants")).andExpect(status().isOk());
    }
}
