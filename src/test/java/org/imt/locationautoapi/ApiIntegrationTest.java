package org.imt.locationautoapi;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.time.LocalDate;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("demo")
@ExtendWith(OutputCaptureExtension.class)
class ApiIntegrationTest {

    private static final String TOKEN = "Bearer location-auto-demo";

    @Autowired
    private MockMvc mockMvc;

    @BeforeEach
    void reloadDemoData() throws Exception {
        send("/demo/resets", "").andExpect(status().isNoContent());
    }

    @Test
    void createsAContractAndReadsItBack() throws Exception {
        LocalDate start = LocalDate.now().plusDays(20);

        createContract(2, "EE-555-EE", start.toString(), start.plusDays(5).toString())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(8))
                .andExpect(jsonPath("$.state").value("PENDING"));

        read("/contracts/8")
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
        read("/vehicles/ee-555-ee").andExpect(status().isOk());
        change("/vehicles/ee-555-ee", "BROKEN_DOWN").andExpect(status().isOk());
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
        change("/vehicles/AA-111-AA", "BROKEN_DOWN")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.state").value("BROKEN_DOWN"));

        read("/contracts/5").andExpect(jsonPath("$.state").value("CANCELLED"));
    }

    @Test
    void aLateReturnCancelsTheNextContract() throws Exception {
        send("/demo/scheduler-runs", "")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.started", contains(7)));
        changeClock("{\"daysAhead\": 1}").andExpect(status().isOk()).andExpect(jsonPath("$.daysAhead").value(1));
        send("/demo/scheduler-runs", "").andExpect(jsonPath("$.cancelled", contains(4)));
    }

    @Test
    void allowsOnlyLocalOrigins() throws Exception {
        mockMvc.perform(authorized(get("/api/v1/vehicles")).header("Origin", "http://localhost:5500"))
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:5500"));
        mockMvc.perform(authorized(get("/api/v1/vehicles")).header("Origin", "http://localhost:63342"))
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:63342"));
        mockMvc.perform(authorized(get("/api/v1/vehicles")).header("Origin", "http://example.com"))
                .andExpect(status().isForbidden());
    }

    @Test
    void logsARefusalWithoutAnyWrite(CapturedOutput output) throws Exception {
        LocalDate today = LocalDate.now();

        createContract(1, "FF-666-FF", today.toString(), today.toString()).andExpect(status().isConflict());

        assertTrue(output.getOut().contains("VehicleUnavailableException traduite en 409"));
        assertFalse(output.getOut().contains("Enregistrement en base"));
    }

    @Test
    void refusesARequestWithoutAValidToken() throws Exception {
        mockMvc.perform(get("/api/v1/vehicles")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/v1/vehicles").header(HttpHeaders.AUTHORIZATION, "Bearer wrong"))
                .andExpect(status().isUnauthorized())
                .andExpect(header().string(HttpHeaders.WWW_AUTHENTICATE, "Bearer"));
    }

    @Test
    void linksAContractToItsCustomerAndVehicle() throws Exception {
        read("/contracts/5")
                .andExpect(jsonPath("$.links.self").value("/api/v1/contracts/5"))
                .andExpect(jsonPath("$.links.customer").value("/api/v1/customers/1"))
                .andExpect(jsonPath("$.links.vehicle").value("/api/v1/vehicles/AA-111-AA"));
        read("/customers/1/contracts").andExpect(jsonPath("$[*].id", contains(1, 5)));
        read("/vehicles/CC-333-CC/contracts").andExpect(jsonPath("$[*].id", contains(3, 4)));
    }

    @Test
    void changesAContractStateThroughItsRepresentation() throws Exception {
        change("/contracts/2", "COMPLETED")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.state").value("COMPLETED"));
        change("/contracts/5", "CANCELLED").andExpect(jsonPath("$.state").value("CANCELLED"));
        change("/contracts/4", "IN_PROGRESS")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(containsString("state")));
        change("/contracts/1", "CANCELLED").andExpect(status().isConflict());
    }

    @Test
    void notifiesTheCustomerAfterABreakdownCancelledTheirContract(CapturedOutput output) throws Exception {
        change("/vehicles/AA-111-AA", "BROKEN_DOWN").andExpect(status().isOk());

        assertTrue(output.getOut().contains("Événement publié : ContractCancelledEvent pour le contrat n°5"));
        assertTrue(waitFor(output, "Notification au client n°1 : votre contrat n°5 sur AA-111-AA est annulé"));
    }

    @Test
    void confirmsANewReservationToTheCustomer(CapturedOutput output) throws Exception {
        LocalDate start = LocalDate.now().plusDays(20);

        createContract(2, "EE-555-EE", start.toString(), start.plusDays(5).toString())
                .andExpect(status().isCreated());

        assertTrue(waitFor(output, "Notification au client n°2 : votre réservation n°8 sur EE-555-EE du "
                + start + " au " + start.plusDays(5) + " est confirmée."));
    }

    @Test
    void remindsTheCustomerWhoseVehicleIsLate(CapturedOutput output) throws Exception {
        changeClock("{\"daysAhead\": 6}").andExpect(status().isOk());
        send("/demo/scheduler-runs", "").andExpect(jsonPath("$.late", contains(2)));

        assertTrue(waitFor(output, "Notification au client n°2 : le véhicule BB-222-BB du contrat n°2 devait être rendu le "
                + LocalDate.now().plusDays(5) + "."));
    }

    private static boolean waitFor(CapturedOutput output, String text) throws InterruptedException {
        for (int attempt = 0; attempt < 50 && !output.getOut().contains(text); attempt++) {
            Thread.sleep(100);
        }
        return output.getOut().contains(text);
    }

    private ResultActions createContract(long customerId, String registrationNumber, String start, String end)
            throws Exception {
        return send("/contracts", """
                {"customerId": %d, "registrationNumber": "%s", "startDate": "%s", "endDate": "%s"}
                """.formatted(customerId, registrationNumber, start, end));
    }

    private ResultActions read(String path) throws Exception {
        return mockMvc.perform(authorized(get("/api/v1" + path)));
    }

    private ResultActions send(String path, String json) throws Exception {
        return mockMvc.perform(authorized(post("/api/v1" + path)).contentType(MediaType.APPLICATION_JSON).content(json));
    }

    @Test
    void setsTheDemoClockRatherThanPushingIt() throws Exception {
        String tomorrow = LocalDate.now().plusDays(1).toString();

        changeClock("{\"daysAhead\": 1}").andExpect(jsonPath("$.today").value(tomorrow));
        changeClock("{\"daysAhead\": 1}").andExpect(jsonPath("$.today").value(tomorrow));
        changeClock("{\"daysAhead\": -1}").andExpect(status().isBadRequest());
    }

    private ResultActions changeClock(String json) throws Exception {
        return mockMvc.perform(authorized(patch("/api/v1/demo/clock")).contentType(MediaType.APPLICATION_JSON).content(json));
    }

    private ResultActions change(String path, String state) throws Exception {
        return mockMvc.perform(authorized(patch("/api/v1" + path))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"state\": \"%s\"}".formatted(state)));
    }

    private static MockHttpServletRequestBuilder authorized(MockHttpServletRequestBuilder request) {
        return request.header(HttpHeaders.AUTHORIZATION, TOKEN);
    }
}
