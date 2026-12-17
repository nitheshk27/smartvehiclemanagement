package com.vehicle;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.vehicle.model.VehicleCategory;
import com.vehicle.repository.VehicleCategoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ApiSecurityIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private VehicleCategoryRepository categoryRepository;

    private Long categoryId;

    @BeforeEach
    void initCategory() {
        categoryId = categoryRepository.findByNameIgnoreCase("Passenger Car")
                .map(VehicleCategory::getId)
                .orElseGet(() -> categoryRepository.save(new VehicleCategory("Passenger Car", "Cars", 2500.0)).getId());
    }

    @Test
    void oopDemoEndpoint_returnsAllDemonstrations() throws Exception {
        mockMvc.perform(get("/api/oop-demo"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.constructorExecutionOrder", hasSize(4)))
                .andExpect(jsonPath("$.dynamicMethodDispatch", hasSize(5)))
                .andExpect(jsonPath("$.finalKeywordDemo.finalClass", containsString("FinalCompliancePolicy")));
    }

    @Test
    void protectedEndpoint_rejectsUnauthenticatedRequests() throws Exception {
        mockMvc.perform(get("/api/vehicles"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void registerLoginCreateVehicleAndDownloadReports_endToEnd() throws Exception {
        String registerBody = """
            {
              "fullName": "Kiran Rao",
              "email": "kiran.rao@vtu.edu.in",
              "username": "kiran_vtu",
              "password": "Password@123",
              "phone": "+91-9876543210",
              "licenseNumber": "KA05-20260001",
              "city": "Bengaluru",
              "address": "Jayanagar 4th Block"
            }
            """;

        MvcResult regRes = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token", not(emptyOrNullString())))
                .andExpect(jsonPath("$.role", is("OWNER")))
                .andReturn();

        JsonNode regJson = objectMapper.readTree(regRes.getResponse().getContentAsString());
        String token = regJson.get("token").asText();

        String vehicleBody = """
            {
              "vehicleType": "CAR",
              "registrationNumber": "KA05VTU2026",
              "brand": "Honda",
              "model": "City ZX",
              "manufactureYear": 2024,
              "color": "White",
              "purchasePrice": 1550000,
              "odometerKm": 2500,
              "categoryId": %d,
              "engineCapacityCc": 1498,
              "fuelType": "Petrol",
              "mileageKmpl": 18.4,
              "numberOfDoors": 4,
              "seatingCapacity": 5,
              "transmissionType": "Automatic",
              "bodyType": "Sedan",
              "hasSunroof": true,
              "airbagCount": 6
            }
            """.formatted(categoryId);

        mockMvc.perform(post("/api/vehicles")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(vehicleBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.registrationNumber", is("KA05VTU2026")))
                .andExpect(jsonPath("$.categoryLabel", is("Passenger Car")));

        // Verify CSV & PDF report generation
        mockMvc.perform(get("/api/reports/vehicles?format=csv")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("text/csv"));

        mockMvc.perform(get("/api/reports/vehicles?format=pdf")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(content().contentType("application/pdf"));

        // Verify validation error format on invalid input
        mockMvc.perform(post("/api/vehicles")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"vehicleType\":\"CAR\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors.registrationNumber", notNullValue()));
    }
}
