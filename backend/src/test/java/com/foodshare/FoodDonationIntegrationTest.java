package com.foodshare;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class FoodDonationIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void fullFoodDonationWorkflowTest() throws Exception {
        // 1. Register Donor
        String donorPayload = objectMapper.writeValueAsString(Map.of(
                "name", "Test Heritage Hotel",
                "organizationType", "Hotel",
                "email", "heritage.hotel@example.com",
                "phone", "9876543210",
                "address", "MG Road",
                "city", "Bhopal"
        ));
        MvcResult donorResult = mockMvc.perform(post("/api/donors")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(donorPayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andReturn();
        long donorId = objectMapper.readTree(donorResult.getResponse().getContentAsString()).get("id").asLong();

        // 2. Register NGO
        String ngoPayload = objectMapper.writeValueAsString(Map.of(
                "name", "Hope Meals NGO",
                "registrationNumber", "NGO-TEST-9001",
                "contactPerson", "Anita Rao",
                "email", "hopemeals@example.org",
                "phone", "9123456789",
                "address", "Arera Colony",
                "city", "Bhopal",
                "capacityKg", 120.0
        ));
        MvcResult ngoResult = mockMvc.perform(post("/api/ngos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ngoPayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andReturn();
        long ngoId = objectMapper.readTree(ngoResult.getResponse().getContentAsString()).get("id").asLong();

        // 3. Post Surplus Food Donation
        String expiry = LocalDateTime.now().plusHours(6).format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        String donationPayload = objectMapper.writeValueAsString(Map.of(
                "donorId", donorId,
                "foodName", "Paneer Pulao & Dal",
                "foodType", "Cooked Meal",
                "quantityKg", 15.0,
                "servingsCount", 40,
                "pickupLocation", "MG Road Service Gate",
                "expiryTime", expiry,
                "description", "Packed in clean steel containers"
        ));
        MvcResult donationResult = mockMvc.perform(post("/api/donations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(donationPayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("Available"))
                .andReturn();
        long donationId = objectMapper.readTree(donationResult.getResponse().getContentAsString()).get("id").asLong();

        // 4. View Available Donations
        mockMvc.perform(get("/api/donations/available"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].id", hasItem((int) donationId)));

        // 5. NGO Requests Food Collection
        String reqPayload = objectMapper.writeValueAsString(Map.of(
                "ngoId", ngoId,
                "requestedQuantityKg", 15.0,
                "pickupNotes", "Van will arrive in 20 minutes"
        ));
        MvcResult reqResult = mockMvc.perform(post("/api/donations/" + donationId + "/request")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(reqPayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("Pending"))
                .andReturn();
        JsonNode reqNode = objectMapper.readTree(reqResult.getResponse().getContentAsString());
        long requestId = reqNode.get("id").asLong();

        // 6. Donor Rejects Request -> Donation returns to Available
        String rejectPayload = objectMapper.writeValueAsString(Map.of(
                "status", "Rejected",
                "requestId", requestId
        ));
        mockMvc.perform(put("/api/donations/" + donationId + "/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(rejectPayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("Available"));

        // 7. NGO Requests Again -> Donor Accepts -> Mark Collected
        MvcResult req2Result = mockMvc.perform(post("/api/donations/" + donationId + "/request")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(reqPayload))
                .andExpect(status().isCreated())
                .andReturn();
        long requestId2 = objectMapper.readTree(req2Result.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(put("/api/donations/" + donationId + "/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "status", "Accepted",
                                "requestId", requestId2
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("Accepted"));

        mockMvc.perform(put("/api/donations/" + donationId + "/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "status", "Collected",
                                "requestId", requestId2
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("Collected"));

        // 8. Verify Statistics Endpoint
        mockMvc.perform(get("/api/donations/statistics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalDonations").value(greaterThanOrEqualTo(1)))
                .andExpect(jsonPath("$.collectedDonations").value(greaterThanOrEqualTo(1)))
                .andExpect(jsonPath("$.totalQuantityCollectedKg").value(greaterThanOrEqualTo(15.0)));
    }
}
