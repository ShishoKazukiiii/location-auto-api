package org.imt.locationautoapi;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("prod")
class LocationAutoApiApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void startsWithoutTheDemoTools() throws Exception {
        mockMvc.perform(get("/api/v1/vehicles").header(HttpHeaders.AUTHORIZATION, "Bearer location-auto-demo"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/demo/clock").header(HttpHeaders.AUTHORIZATION, "Bearer location-auto-demo"))
                .andExpect(status().isNotFound());
    }
}
