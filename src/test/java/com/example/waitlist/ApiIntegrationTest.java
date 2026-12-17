package com.example.waitlist;

import com.example.waitlist.domain.OfferingState;
import com.example.waitlist.eligibility.InMemoryEligibilityStrategy;
import com.example.waitlist.repository.InMemoryOfferingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class ApiIntegrationTest {
    @Autowired private MockMvc mockMvc;
    @Autowired private InMemoryOfferingRepository repository;
    @Autowired private InMemoryEligibilityStrategy eligibility;

    @BeforeEach
    void setUp() {
        repository.add(new OfferingState("TESTAPI", 2));
        for (int i = 1; i <= 5; i++) {
            eligibility.setEligible("L%03d".formatted(i), true);
        }
    }

    @Test
    void enrollAndGetOfferingSummary() throws Exception {
        mockMvc.perform(post("/api/offerings/TESTAPI/enrollments/L001"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.offeringId").value("TESTAPI"))
                .andExpect(jsonPath("$.learnerId").value("L001"))
                .andExpect(jsonPath("$.status").value("ENROLLED"));

        mockMvc.perform(get("/api/offerings/TESTAPI"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.capacity").value(2))
                .andExpect(jsonPath("$.enrolledCount").value(1))
                .andExpect(jsonPath("$.availableSeats").value(1));
    }

    @Test
    void duplicateEnrollmentReturnsConflict() throws Exception {
        mockMvc.perform(post("/api/offerings/TESTAPI/enrollments/L001"))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/api/offerings/TESTAPI/enrollments/L001"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("DUPLICATE_REGISTRATION"));
    }

    @Test
    void waitlistAndCapacityEndpointsPreserveFifo() throws Exception {
        mockMvc.perform(post("/api/offerings/TESTAPI/enrollments/L001")).andExpect(status().isCreated());
        mockMvc.perform(post("/api/offerings/TESTAPI/enrollments/L002")).andExpect(status().isCreated());
        mockMvc.perform(post("/api/offerings/TESTAPI/enrollments/L003")).andExpect(status().isAccepted());
        mockMvc.perform(post("/api/offerings/TESTAPI/enrollments/L004")).andExpect(status().isAccepted());

        mockMvc.perform(get("/api/offerings/TESTAPI/waitlist"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].learnerId").value("L003"))
                .andExpect(jsonPath("$[0].position").value(1))
                .andExpect(jsonPath("$[1].learnerId").value("L004"));

        mockMvc.perform(patch("/api/offerings/TESTAPI/capacity")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"capacity\":3}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.enrolledCount").value(3))
                .andExpect(jsonPath("$.waitlistCount").value(1));
    }

    @Test
    void negativeCapacityReturnsConsistentError() throws Exception {
        mockMvc.perform(patch("/api/offerings/TESTAPI/capacity")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"capacity\":-1}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_REQUEST"));
    }

    @Test
    void repeatedDropAndUnknownOfferingReturnClearErrors() throws Exception {
        mockMvc.perform(post("/api/offerings/TESTAPI/enrollments/L001"))
                .andExpect(status().isCreated());
        mockMvc.perform(delete("/api/offerings/TESTAPI/enrollments/L001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DROPPED"));
        mockMvc.perform(delete("/api/offerings/TESTAPI/enrollments/L001"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("LEARNER_NOT_ENROLLED"));

        mockMvc.perform(get("/api/offerings/MISSING"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("OFFERING_NOT_FOUND"));
    }
}
