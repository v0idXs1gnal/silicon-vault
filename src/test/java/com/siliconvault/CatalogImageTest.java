package com.siliconvault;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import com.siliconvault.model.Product;
import com.siliconvault.repository.ProductRepository;

// Integration test for catalog and product detail pages, focusing on verifying that seeded images are displayed correctly.
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:catalog-image-tests;DB_CLOSE_DELAY=-1",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureMockMvc
class CatalogImageTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ProductRepository productRepository;

    // Tests that the catalog and product detail pages display the seeded images correctly.
    @Test
    void catalogAndDetailDisplaySeededImages() throws Exception {
        List<Product> products = productRepository.findAllByOrderByNameAsc();
        Product product = products.get(0);
        String catalog = mockMvc.perform(get("/products"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        for (String imageUrl : products.stream().map(Product::getImageUrl).distinct().toList()) {
            assertTrue(catalog.contains("src=\"" + imageUrl + "\""));
            mockMvc.perform(get(imageUrl)).andExpect(status().isOk());
        }

        mockMvc.perform(get("/products/{id}", product.getId()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("src=\"" + product.getImageUrl() + "\"")));
    }
}
