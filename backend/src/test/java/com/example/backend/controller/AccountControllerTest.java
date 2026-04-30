package com.example.backend.controller;

import com.example.backend.security.ClerkJwtAuthFilter;
import com.example.backend.service.ClerkUserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.BDDMockito.then;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AccountController.class)
@AutoConfigureMockMvc(addFilters = false)
class AccountControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ClerkJwtAuthFilter clerkJwtAuthFilter;

    @MockitoBean
    private ClerkUserService clerkUserService;


    @Test
    void deleteAccount_returnsNoContent_andDeleteAuthenticatedUser() throws Exception {
        var authenticationToken = new UsernamePasswordAuthenticationToken("clerk_123", null);

        mockMvc.perform(delete("/account")
                        .principal(authenticationToken))
                .andExpect(status().isNoContent());

        then(clerkUserService).should().deleteUser("clerk_123");
    }
}