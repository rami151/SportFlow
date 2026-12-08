package com.sportflow.athlete.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sportflow.athlete.dto.AthleteRequest;
import com.sportflow.athlete.dto.AthleteResponse;
import com.sportflow.athlete.entity.AgeCategory;
import com.sportflow.athlete.entity.WeightCategory;
import com.sportflow.athlete.exception.ResourceNotFoundException;
import com.sportflow.athlete.service.AthleteService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = AthleteController.class)
class AthleteControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AthleteService athleteService;

    @Test
    @DisplayName("GET /api/athletes returns list")
    void findAll() throws Exception {
        AthleteResponse res = new AthleteResponse(
                1L, "Ahmed", "Ben Salah", 24, 73.0, "LIC-1001", 1L,
                AgeCategory.SENIOR, WeightCategory.MIDDLEWEIGHT, Instant.now()
        );
        when(athleteService.findAll(null)).thenReturn(List.of(res));

        mockMvc.perform(get("/api/athletes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].licenseNumber").value("LIC-1001"));
    }

    @Test
    @DisplayName("POST /api/athletes creates athlete and returns 201")
    void create() throws Exception {
        AthleteRequest req = new AthleteRequest("Ahmed", "Ben Salah", 24, 73.0, "LIC-1001", 1L);
        AthleteResponse res = new AthleteResponse(
                1L, "Ahmed", "Ben Salah", 24, 73.0, "LIC-1001", 1L,
                AgeCategory.SENIOR, WeightCategory.MIDDLEWEIGHT, Instant.now()
        );
        when(athleteService.create(any(AthleteRequest.class))).thenReturn(res);

        mockMvc.perform(post("/api/athletes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.ageCategory").value("SENIOR"))
                .andExpect(jsonPath("$.weightCategory").value("MIDDLEWEIGHT"));
    }

    @Test
    @DisplayName("GET /api/athletes/99 returns 404 when missing")
    void findByIdNotFound() throws Exception {
        when(athleteService.findById(99L)).thenThrow(new ResourceNotFoundException("Athlete not found with id: 99"));

        mockMvc.perform(get("/api/athletes/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }
}
