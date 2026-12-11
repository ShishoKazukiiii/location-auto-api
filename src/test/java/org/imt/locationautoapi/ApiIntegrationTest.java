package org.imt.locationautoapi;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.time.LocalDate;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("demo")
@ExtendWith(OutputCaptureExtension.class)
class ApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @BeforeEach
    void reloadDemoData() throws Exception {
        send("/demo/reset", "").andExpect(status().isNoContent());
    }

    @Test
    void createsAContractAndReadsItBack() throws Exception {
        LocalDate start = LocalDate.now().plusDays(20);

        createContract(2, "EE-555-EE", start.toString(), start.plusDays(5).toString())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(8))
                .andExpect(jsonPath("$.state").value("PENDING"));

        mockMvc.perform(get("/api/v1/contracts/8"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.startDate").value(start.toString()));
    }

    @Test
    void translatesDomainRefusalsIntoHttpStatuses() throws Exception {
        LocalDate today = LocalDate.now();

        createContract(1, "FF-666-FF", today.toString(), today.toString())
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(containsString("en panne")));
        createContract(99, "EE-555-EE", today.toString(), today.toString()).andExpect(status().isNotFound());
        createContract(1, "EE-555-EE", today.toString(), today.minusDays(1).toString())
                .andExpect(status().isBadRequest());
    }

    @Test
    void rejectsMalformedRequestsBeforeTheDomain() throws Exception {
        createContract(1, "EE-555-EE", "abc", "2026-12-20").andExpect(status().isBadRequest());
        send("/contracts", "{}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(containsString("customerId")));
    }

    @Test
    void tellsWhichDomainRuleRefusedTheRequest() throws Exception {
        LocalDate today = LocalDate.now();

        createContract(1, "EE-555-EE", today.toString(), today.minusDays(1).toString())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("InvalidPeriodException"));
        createContract(1, "EE-555-EE", today.minusDays(1).toString(), today.toString())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("InvalidPeriodException"));
        createContract(1, "EE-555-EE", "abc", today.toString())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").doesNotExist());
    }

    @Test
    void acceptsARegistrationNumberInAnyCase() throws Exception {
        LocalDate start = LocalDate.now().plusDays(20);

        createContract(2, " ee-555-ee ", start.toString(), start.plusDays(5).toString())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.registrationNumber").value("EE-555-EE"));
        mockMvc.perform(get("/api/v1/vehicles/ee-555-ee")).andExpect(status().isOk());
        send("/vehicles/ee-555-ee/breakdown", "").andExpect(status().isOk());
    }

    @Test
    void rejectsATextTooLongForTheDatabase() throws Exception {
        send("/customers", """
                {"lastName": "Dupont", "firstName": "Jean", "birthDate": "1995-05-05",
                 "driverLicenseNumber": "999000111222", "address": "%s"}
                """.formatted("a".repeat(300)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(containsString("address")));
    }

    @Test
    void breakdownCancelsPendingContracts() throws Exception {
        send("/vehicles/AA-111-AA/breakdown", "")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.state").value("BROKEN_DOWN"));

        mockMvc.perform(get("/api/v1/contracts/5")).andExpect(jsonPath("$.state").value("CANCELLED"));
    }

    @Test
    void aLateReturnCancelsTheNextContract() throws Exception {
        send("/demo/scheduler/run", "").andExpect(jsonPath("$.started", contains(7)));
        send("/demo/clock/advance", "{\"days\": 1}").andExpect(status().isOk());
        send("/demo/scheduler/run", "").andExpect(jsonPath("$.cancelled", contains(4)));
    }

    @Test
    void allowsOnlyLocalOrigins() throws Exception {
        mockMvc.perform(get("/api/v1/vehicles").header("Origin", "http://localhost:5500"))
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:5500"));
        mockMvc.perform(get("/api/v1/vehicles").header("Origin", "http://localhost:63342"))
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:63342"));
        mockMvc.perform(get("/api/v1/vehicles").header("Origin", "http://example.com"))
                .andExpect(status().isForbidden());
    }

    @Test
    void logsARefusalWithoutAnyWrite(CapturedOutput output) throws Exception {
        LocalDate today = LocalDate.now();

        createContract(1, "FF-666-FF", today.toString(), today.toString()).andExpect(status().isConflict());

        assertTrue(output.getOut().contains("VehicleUnavailableException traduite en 409"));
        assertFalse(output.getOut().contains("Enregistrement en base"));
    }

    private ResultActions createContract(long customerId, String registrationNumber, String start, String end)
            throws Exception {
        return send("/contracts", """
                {"customerId": %d, "registrationNumber": "%s", "startDate": "%s", "endDate": "%s"}
                """.formatted(customerId, registrationNumber, start, end));
    }

    private ResultActions send(String path, String json) throws Exception {
        return mockMvc.perform(post("/api/v1" + path).contentType(MediaType.APPLICATION_JSON).content(json));
    }
}
