package com.hcl.assignment7;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hcl.assignment7.security.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class SecurityFlowTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JwtService jwtService;

    @Test
    void publicEndpointAllowsAnonymousAccess() throws Exception {
        mockMvc.perform(get("/api/v1/public/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.access").value("PUBLIC"));
    }

    @Test
    void protectedEndpointRejectsAnonymousAccess() throws Exception {
        mockMvc.perform(get("/api/v1/student/profile"))
                .andExpect(status().isForbidden());
    }

    @Test
    void studentCanAccessStudentPortalButNotAdminDashboard() throws Exception {
        String token = loginAndGetToken("student1", "pass123");

        mockMvc.perform(get("/api/v1/student/profile")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.user").value("student1"))
                .andExpect(jsonPath("$.area").value("STUDENT_PORTAL"));

        mockMvc.perform(get("/api/v1/admin/dashboard")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminCanAccessBothStudentAndAdminEndpoints() throws Exception {
        String token = loginAndGetToken("admin1", "admin123");

        mockMvc.perform(get("/api/v1/student/profile")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.user").value("admin1"));

        mockMvc.perform(get("/api/v1/admin/dashboard")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.area").value("ADMIN_DASHBOARD"));
    }

    @Test
    void tamperedTokenIsRejected() throws Exception {
        String validToken = jwtService.generateToken("student1", "ROLE_STUDENT");
        char last = validToken.charAt(validToken.length() - 1);
        char replacement = (last == 'A') ? 'B' : 'A';
        String tamperedToken = validToken.substring(0, validToken.length() - 1) + replacement;

        mockMvc.perform(get("/api/v1/student/profile")
                        .header("Authorization", "Bearer " + tamperedToken))
                .andExpect(status().isForbidden());
    }

    private String loginAndGetToken(String username, String password) throws Exception {
        String body = """
                {"username":"%s","password":"%s"}
                """.formatted(username, password);

        MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").exists())
                .andReturn();

        return objectMapper.readTree(result.getResponse().getContentAsString())
                .get("token").asText();
    }
}
