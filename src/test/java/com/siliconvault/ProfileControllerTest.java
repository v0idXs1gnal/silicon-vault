package com.siliconvault;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import com.siliconvault.model.User;
import com.siliconvault.repository.UserRepository;

// Integration tests for the ProfileController, focusing on access control and verifying the presence of the orders model attribute.
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:profile-controller-tests;DB_CLOSE_DELAY=-1",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureMockMvc
public class ProfileControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    // Tests that a guest user is redirected to the login page when trying to access the profile page.
    @Test
    void guestIsRedirectedToLogin() throws Exception {
        mockMvc.perform(get("/profile"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    // Tests that the orders model attribute is present when a signed-in user accesses the profile page.
    @Test
    void signedInUserCanViewProfile() throws Exception {
        User user = userRepository.save(new User(UUID.randomUUID() + "@example.com", "test-hash"));
        mockMvc.perform(get("/profile").sessionAttr("userId", user.getId()))
                .andExpect(status().isOk())
                .andExpect(view().name("profile"))
                .andExpect(model().attributeExists("orders"));
    }
}
