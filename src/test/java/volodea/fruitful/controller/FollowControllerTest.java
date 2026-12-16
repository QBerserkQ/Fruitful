package volodea.fruitful.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import volodea.fruitful.TestcontainersConfig;
import volodea.fruitful.config.jwt.JwtService;
import volodea.fruitful.entity.Role;
import volodea.fruitful.entity.User;
import volodea.fruitful.repository.UserRepository;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@ActiveProfiles("test")
@Import(TestcontainersConfig.class)
class FollowControllerTest {

    private static final String URL = "/api/users/{id}/follow";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtService jwtService;

    private User alice;
    private User bob;
    private String auth;

    @BeforeEach
    void setUp() {
        alice = createUser("alice_ctrl");
        bob = createUser("bob_ctrl");
        auth = "Bearer " + jwtService.generateJwtToken(alice, 1L);
    }

    @Test
    void followTwiceReturns204() throws Exception {
        for (int i = 0; i < 2; i++) {
            mockMvc.perform(put(URL, bob.getId()).header(HttpHeaders.AUTHORIZATION, auth))
                    .andExpect(status().isNoContent());
        }
    }

    @Test
    void followYourselfReturns400() throws Exception {
        mockMvc.perform(put(URL, alice.getId()).header(HttpHeaders.AUTHORIZATION, auth))
                .andExpect(status().isBadRequest());
    }

    @Test
    void followMissingUserReturns404() throws Exception {
        mockMvc.perform(put(URL, Long.MAX_VALUE).header(HttpHeaders.AUTHORIZATION, auth))
                .andExpect(status().isNotFound());
    }

    @Test
    void unfollowReturns204() throws Exception {
        mockMvc.perform(delete(URL, bob.getId()).header(HttpHeaders.AUTHORIZATION, auth))
                .andExpect(status().isNoContent());
    }

    @Test
    void withoutTokenReturns401() throws Exception {
        mockMvc.perform(put(URL, bob.getId()))
                .andExpect(status().isUnauthorized());
    }

    private User createUser(String username) {
        return userRepository.saveAndFlush(User.builder()
                .username(username)
                .email(username + "@test.com")
                .passwordHash("hash")
                .role(Role.USER)
                .build());
    }
}