package com.highspring.shoppingcart.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
    "spring.cloud.config.enabled=false",
    "spring.config.import=optional:configserver:"
})
@AutoConfigureMockMvc
@DisplayName("GlobalExceptionHandler Tests")
class GlobalExceptionHandlerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("Should handle invalid enum value")
    void shouldHandleInvalidEnumValue() throws Exception {
        String invalidJson = """
            {
                "items": [{
                    "name": "Test Item",
                    "price": 10.00,
                    "quantity": 1,
                    "category": "INVALID_CATEGORY"
                }]
            }
            """;

        mockMvc.perform(post("/api/cart/calculate")
                .contentType(MediaType.APPLICATION_JSON)
                .content(invalidJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("JSON parse / type conversion failed"))
                .andExpect(jsonPath("$.fieldErrors['items.null[0].category']").exists());
    }

    @Test
    @DisplayName("Should handle malformed JSON")
    void shouldHandleMalformedJson() throws Exception {
        String malformedJson = "{invalid json}";

        mockMvc.perform(post("/api/cart/calculate")
                .contentType(MediaType.APPLICATION_JSON)
                .content(malformedJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("JSON parse / type conversion failed"))
                .andExpect(jsonPath("$.fieldErrors.requestBody").exists());
    }
}
