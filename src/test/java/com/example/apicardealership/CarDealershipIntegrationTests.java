package com.example.apicardealership;

import com.example.apicardealership.repository.BrandRepository;
import com.example.apicardealership.repository.CarRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class CarDealershipIntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private CarRepository carRepository;

    @Autowired
    private BrandRepository brandRepository;

    @BeforeEach
    void setUp() {
        carRepository.deleteAll();
        brandRepository.deleteAll();
    }

    @Test
    void brandAndCarFullLifecycle() throws Exception {
        // 1. Create Brand
        String brandPayload = """
                {
                  "name": "Toyota",
                  "country": "Japón",
                  "foundedYear": 1937
                }
                """;

        MvcResult brandResult = mockMvc.perform(post("/api/v1/brands")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(brandPayload))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/api/v1/brands/")))
                .andExpect(jsonPath("$.name").value("Toyota"))
                .andExpect(jsonPath("$.country").value("Japón"))
                .andExpect(jsonPath("$.carCount").value(0))
                .andReturn();

        Long brandId = extractId(brandResult);

        // 2. Duplicate Brand Name -> 409 Conflict
        mockMvc.perform(post("/api/v1/brands")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(brandPayload))
                .andExpect(status().isConflict());

        // 3. Create Car linked to Brand
        String carPayload = """
                {
                  "model": "Corolla Cross",
                  "year": 2025,
                  "color": "Blanco Perla",
                  "vin": "jtdbu4ee9a9123456",
                  "price": 32500.00,
                  "mileage": 10,
                  "fuelType": "HYBRID",
                  "transmission": "CVT",
                  "brandId": %d
                }
                """.formatted(brandId);

        MvcResult carResult = mockMvc.perform(post("/api/v1/cars")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(carPayload))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/api/v1/cars/")))
                .andExpect(jsonPath("$.model").value("Corolla Cross"))
                .andExpect(jsonPath("$.vin").value("JTDBU4EE9A9123456"))
                .andExpect(jsonPath("$.status").value("AVAILABLE"))
                .andExpect(jsonPath("$.brand.id").value(brandId))
                .andExpect(jsonPath("$.brand.name").value("Toyota"))
                .andReturn();

        Long carId = extractId(carResult);

        // 4. Duplicate VIN -> 409 Conflict
        mockMvc.perform(post("/api/v1/cars")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(carPayload))
                .andExpect(status().isConflict());

        // 5. Brand carCount updated & list cars by brand
        mockMvc.perform(get("/api/v1/brands/{id}", brandId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.carCount").value(1));

        mockMvc.perform(get("/api/v1/brands/{id}/cars", brandId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(carId));

        // 6. Filter cars
        mockMvc.perform(get("/api/v1/cars")
                        .param("brandId", brandId.toString())
                        .param("fuelType", "HYBRID")
                        .param("minPrice", "30000")
                        .param("maxPrice", "40000")
                        .param("model", "corolla"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        // 7. Patch car status
        mockMvc.perform(patch("/api/v1/cars/{id}/status", carId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\": \"RESERVED\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("RESERVED"));

        // 8. Update car
        String updatedCarPayload = """
                {
                  "model": "Corolla Cross GR-Sport",
                  "year": 2026,
                  "color": "Rojo",
                  "vin": "JTDBU4EE9A9123456",
                  "price": 35900.00,
                  "mileage": 0,
                  "fuelType": "HYBRID",
                  "transmission": "CVT",
                  "status": "SOLD",
                  "brandId": %d
                }
                """.formatted(brandId);

        mockMvc.perform(put("/api/v1/cars/{id}", carId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updatedCarPayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.model").value("Corolla Cross GR-Sport"))
                .andExpect(jsonPath("$.status").value("SOLD"));

        // 9. Prevent deleting brand while cars exist -> 409 Conflict
        mockMvc.perform(delete("/api/v1/brands/{id}", brandId))
                .andExpect(status().isConflict());

        // 10. Delete car, then delete brand -> 204 No Content
        mockMvc.perform(delete("/api/v1/cars/{id}", carId))
                .andExpect(status().isNoContent());

        mockMvc.perform(delete("/api/v1/brands/{id}", brandId))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/brands/{id}", brandId))
                .andExpect(status().isNotFound());
    }

    @Test
    void validationErrorsReturnBadRequestWithFieldDetails() throws Exception {
        String invalidBrand = """
                {
                  "name": "",
                  "country": "",
                  "foundedYear": 1500
                }
                """;

        mockMvc.perform(post("/api/v1/brands")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidBrand))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.name").exists())
                .andExpect(jsonPath("$.fieldErrors.country").exists())
                .andExpect(jsonPath("$.fieldErrors.foundedYear").exists());
    }

    @Test
    void brandFilteringByNameAndCountry() throws Exception {
        mockMvc.perform(post("/api/v1/brands")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\": \"BMW\", \"country\": \"Alemania\", \"foundedYear\": 1916}"))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/v1/brands")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\": \"Mazda\", \"country\": \"Japón\", \"foundedYear\": 1920}"))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/v1/brands").param("country", "alemania"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].name").value("BMW"));
    }

    private Long extractId(MvcResult result) throws Exception {
        JsonNode root = objectMapper.readTree(result.getResponse().getContentAsString());
        return root.get("id").asLong();
    }
}
