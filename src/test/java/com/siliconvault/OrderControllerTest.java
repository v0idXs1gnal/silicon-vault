package com.siliconvault;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;

// Integration test for the OrderController, focusing on checkout behavior and basket management.
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:order-controller-tests;DB_CLOSE_DELAY=-1",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureMockMvc
class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    // Tests that empty checkout redirects to the basket with a zero subtotal.
    @Test
    void emptyCheckoutRedirectsToBasket() throws Exception {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("userId", 1L);

        mockMvc.perform(get("/checkout").session(session))
                .andExpect(status().is3xxRedirection()) 
                .andExpect(redirectedUrl("/basket")); 

        mockMvc.perform(get("/basket").session(session))
                .andExpect(status().isOk())
                .andExpect(view().name("basket"))
                .andExpect(model().attribute("subtotal", BigDecimal.ZERO));
    }
}
