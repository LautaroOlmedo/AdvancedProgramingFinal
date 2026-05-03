package ar.com.barnies.advancedprogramingfinal.infrastructure.adapter.in.web;

import ar.com.barnies.advancedprogramingfinal.application.port.in.TokenBundle;
import ar.com.barnies.advancedprogramingfinal.application.service.AuthService;
import ar.com.barnies.advancedprogramingfinal.domain.model.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@TestPropertySource(properties = {
        "jwt.secret=test-secret-test-secret-test-secret-test-secret",
        "jwt.access-token-ttl=PT15M",
        "jwt.refresh-token-ttl=P1D",
        "admin.bootstrap.username=admin",
        "admin.bootstrap.password=admin1234"
})
class AnimeControllerSecurityIT {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private AuthService authService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .apply(springSecurity())
                .build();
    }

    @Test
    void anonymousGetIsRejected() throws Exception {
        mockMvc.perform(get("/api/animes"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void userCanReadButNotCreate() throws Exception {
        authService.register("regular", "password1", Role.USER);
        TokenBundle user = authService.login("regular", "password1");

        mockMvc.perform(get("/api/animes")
                        .header("Authorization", "Bearer " + user.accessToken()))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/animes")
                        .header("Authorization", "Bearer " + user.accessToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Naruto","series":"NARUTO","episodeCount":220,"characterCount":100}
                                """))
                .andExpect(status().isForbidden());
    }

    @Test
    void unknownEndpointReturns404ForAuthenticatedCaller() throws Exception {
        TokenBundle admin = authService.login("admin", "admin1234");

        mockMvc.perform(get("/api/does-not-exist")
                        .header("Authorization", "Bearer " + admin.accessToken()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"));
    }

    @Test
    void unknownEndpointReturns401WhenAnonymous() throws Exception {
        mockMvc.perform(get("/api/does-not-exist"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void adminCanCreateAndDelete() throws Exception {
        TokenBundle admin = authService.login("admin", "admin1234");

        String location = mockMvc.perform(post("/api/animes")
                        .header("Authorization", "Bearer " + admin.accessToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Naruto","series":"NARUTO","episodeCount":220,"characterCount":100}
                                """))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getHeader("Location");

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                        .delete(location.replaceFirst("^https?://[^/]+", ""))
                        .header("Authorization", "Bearer " + admin.accessToken()))
                .andExpect(status().isNoContent());
    }
}
