package com.jobayer.springbootlibrary.messages;

import com.jobayer.springbootlibrary.dao.MessageRepository;
import com.jobayer.springbootlibrary.dao.UserRepository;
import com.jobayer.springbootlibrary.entity.Message;
import com.jobayer.springbootlibrary.entity.User;
import com.jobayer.springbootlibrary.support.IntegrationTestBase;
import com.jobayer.springbootlibrary.utils.JwtUtil;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Unread indicators for the user <-> admin message flow. */
@AutoConfigureMockMvc
class UnreadMessagesIntegrationTest extends IntegrationTestBase {

    private static final String USER_EMAIL = "unread-user@test.com";
    private static final String OTHER_EMAIL = "unread-other@test.com";
    private static final String ADMIN_EMAIL = "unread-admin@test.com";

    @Autowired private MockMvc mvc;
    @Autowired private UserRepository userRepository;
    @Autowired private MessageRepository messageRepository;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private JwtUtil jwtUtil;
    @Autowired private ObjectMapper objectMapper;

    private String userToken;
    private String otherToken;
    private String adminToken;

    @BeforeEach
    void setUp() {
        userToken = tokenFor(USER_EMAIL, User.Role.USER);
        otherToken = tokenFor(OTHER_EMAIL, User.Role.USER);
        adminToken = tokenFor(ADMIN_EMAIL, User.Role.ADMIN);
        // Start every test from a clean "everything seen" state.
        messageRepository.markAllReadForAdmin();
        messageRepository.markAllReadForUser(USER_EMAIL);
        messageRepository.markAllReadForUser(OTHER_EMAIL);
    }

    @Test
    void questionIsUnreadForAdminAndResponseIsUnreadForUser() throws Exception {
        assertThat(userUnread(userToken)).isZero();
        assertThat(adminUnread()).isZero();

        postQuestion(userToken, "Late fee?", "Why was I charged?");

        // Admin sees it; the author does not get a badge for their own question.
        assertThat(adminUnread()).isEqualTo(1);
        assertThat(userUnread(userToken)).isZero();

        Message message = messageRepository.findByUserEmail(USER_EMAIL,
                org.springframework.data.domain.PageRequest.of(0, 1,
                        org.springframework.data.domain.Sort.by("id").descending())).getContent().get(0);

        mvc.perform(put("/api/messages/secure/admin/message")
                        .header(HttpHeaders.AUTHORIZATION, adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":" + message.getId() + ",\"response\":\"Waived.\"}"))
                .andExpect(status().isOk());

        // The response is unread for the user, and no longer counts for the admin.
        assertThat(userUnread(userToken)).isEqualTo(1);
        assertThat(adminUnread()).isZero();

        // Someone else's inbox is unaffected.
        assertThat(userUnread(otherToken)).isZero();

        mvc.perform(put("/api/messages/secure/mark-read").header(HttpHeaders.AUTHORIZATION, userToken))
                .andExpect(status().isOk());
        assertThat(userUnread(userToken)).isZero();
    }

    @Test
    void adminMarkReadClearsTheAdminBadge() throws Exception {
        postQuestion(userToken, "Hours", "When do you open?");
        postQuestion(otherToken, "Parking", "Is there parking?");
        assertThat(adminUnread()).isEqualTo(2);

        mvc.perform(put("/api/admin/secure/messages/mark-read").header(HttpHeaders.AUTHORIZATION, adminToken))
                .andExpect(status().isOk());

        assertThat(adminUnread()).isZero();
    }

    @Test
    void markReadOnlyAffectsTheCallersOwnMessages() throws Exception {
        Message m = new Message("Mine", "Q");
        m.setUserEmail(OTHER_EMAIL);
        m.setUserRead(false);
        m.setClosed(true);
        m.setResponse("A");
        m.setAdminEmail(ADMIN_EMAIL);
        messageRepository.save(m);

        mvc.perform(put("/api/messages/secure/mark-read").header(HttpHeaders.AUTHORIZATION, userToken))
                .andExpect(status().isOk());

        assertThat(userUnread(otherToken)).isEqualTo(1);
    }

    @Test
    void endpointsRequireTheRightRole() throws Exception {
        mvc.perform(get("/api/messages/secure/unread-count")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/admin/secure/messages/unread-count")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/admin/secure/messages/unread-count").header(HttpHeaders.AUTHORIZATION, userToken))
                .andExpect(status().isForbidden());
        mvc.perform(put("/api/admin/secure/messages/mark-read").header(HttpHeaders.AUTHORIZATION, userToken))
                .andExpect(status().isForbidden());
    }

    // ---- helpers

    private String tokenFor(String email, User.Role role) {
        User user = userRepository.findByEmail(email).orElseGet(() -> {
            User u = new User();
            u.setEmail(email);
            u.setPassword(passwordEncoder.encode("correct-horse-battery"));
            u.setFirstName("Unread");
            u.setLastName("Test");
            u.setRole(role);
            return userRepository.save(u);
        });
        return "Bearer " + jwtUtil.generateToken(user);
    }

    private void postQuestion(String token, String title, String question) throws Exception {
        mvc.perform(post("/api/messages/secure/add/message")
                        .header(HttpHeaders.AUTHORIZATION, token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"" + title + "\",\"question\":\"" + question + "\"}"))
                .andExpect(status().isOk());
    }

    private long userUnread(String token) throws Exception {
        return count(get("/api/messages/secure/unread-count").header(HttpHeaders.AUTHORIZATION, token));
    }

    private long adminUnread() throws Exception {
        return count(get("/api/admin/secure/messages/unread-count").header(HttpHeaders.AUTHORIZATION, adminToken));
    }

    private long count(org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder request) throws Exception {
        String body = mvc.perform(request).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        JsonNode json = objectMapper.readTree(body);
        return json.get("count").asLong();
    }
}
