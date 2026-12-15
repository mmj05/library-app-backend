package com.jobayer.springbootlibrary.security;

import com.jobayer.springbootlibrary.dao.UserRepository;
import com.jobayer.springbootlibrary.entity.User;
import com.jobayer.springbootlibrary.support.IntegrationTestBase;
import com.jobayer.springbootlibrary.utils.JwtUtil;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Regression tests for the security holes found in the Dec 2026 audit. */
@AutoConfigureMockMvc
class SecurityIntegrationTest extends IntegrationTestBase {

    private static final String USER_EMAIL = "security-user@test.com";

    @Autowired private MockMvc mvc;
    @Autowired private UserRepository userRepository;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private JwtUtil jwtUtil;

    private String userToken;

    @BeforeEach
    void createUser() {
        User user = userRepository.findByEmail(USER_EMAIL).orElseGet(() -> {
            User u = new User();
            u.setEmail(USER_EMAIL);
            u.setPassword(passwordEncoder.encode("correct-horse-battery"));
            u.setFirstName("Sec");
            u.setLastName("User");
            u.setRole(User.Role.USER);
            return userRepository.save(u);
        });
        userToken = "Bearer " + jwtUtil.generateToken(user);
    }

    @Test
    void adminSelfRegistrationEndpointIsGone() throws Exception {
        mvc.perform(post("/api/auth/register/admin")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"attacker@test.com","password":"password123","firstName":"A","lastName":"B"}
                                """))
                .andExpect(status().is4xxClientError());

        assertThat(userRepository.findByEmail("attacker@test.com")).isEmpty();
    }

    @Test
    void userRepositoryIsNotExposedAndHashesNeverLeak() throws Exception {
        mvc.perform(get("/api/users").header(HttpHeaders.AUTHORIZATION, userToken))
                .andExpect(status().isNotFound())
                .andExpect(content().string(not(containsString("$2a$"))));
    }

    @Test
    void usersCannotEditTheirOwnFeesThroughDataRest() throws Exception {
        mvc.perform(patch("/api/payments/1")
                        .header(HttpHeaders.AUTHORIZATION, userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"amount\":0}"))
                .andExpect(status().is4xxClientError());
    }

    @Test
    void messagesAndHistoryAreNotPublic() throws Exception {
        mvc.perform(get("/api/messages")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/histories")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/messages/secure/mine")).andExpect(status().isUnauthorized());
    }

    @Test
    void ownMessagesAreAvailableToTheirOwner() throws Exception {
        mvc.perform(get("/api/messages/secure/mine").header(HttpHeaders.AUTHORIZATION, userToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray());
    }

    @Test
    void regularUserCannotUseAdminEndpoints() throws Exception {
        mvc.perform(get("/api/admin/secure/messages/open").header(HttpHeaders.AUTHORIZATION, userToken))
                .andExpect(status().isForbidden());
    }

    @Test
    void tokenSignedWithAnotherKeyIsRejected() throws Exception {
        String forged = Jwts.builder()
                .subject(USER_EMAIL)
                .claim("role", "ADMIN")
                .claim("userType", "admin")
                .signWith(Keys.hmacShaKeyFor("attacker-controlled-key-at-least-32-bytes".getBytes(StandardCharsets.UTF_8)))
                .compact();

        mvc.perform(get("/api/admin/secure/messages/open").header(HttpHeaders.AUTHORIZATION, "Bearer " + forged))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void catalogIsPublic() throws Exception {
        mvc.perform(get("/api/books")).andExpect(status().isOk());
    }

    @Test
    void registrationValidatesInput() throws Exception {
        mvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"not-an-email","password":"short","firstName":"","lastName":"X"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.email").exists())
                .andExpect(jsonPath("$.fieldErrors.password").exists());
    }
}
