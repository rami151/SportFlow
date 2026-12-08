package com.sportflow.club.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sportflow.club.dto.ClubRequest;
import com.sportflow.club.dto.ClubResponse;
import com.sportflow.club.dto.CoachRequest;
import com.sportflow.club.dto.CoachResponse;
import com.sportflow.club.exception.ResourceNotFoundException;
import com.sportflow.club.service.ClubService;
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
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = ClubController.class)
class ClubControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ClubService clubService;

    @Test
    @DisplayName("GET /api/clubs returns list of clubs")
    void getAllClubs() throws Exception {
        ClubResponse club = new ClubResponse(1L, "EST Judo", "Tunis", "Judo", 1919, "judo@est.tn", Instant.now());
        when(clubService.getAllClubs()).thenReturn(List.of(club));

        mockMvc.perform(get("/api/clubs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("EST Judo"));
    }

    @Test
    @DisplayName("POST /api/clubs creates club and returns 201")
    void createClub() throws Exception {
        ClubRequest req = new ClubRequest("EST Judo", "Tunis", "Judo", 1919, "judo@est.tn");
        ClubResponse res = new ClubResponse(1L, "EST Judo", "Tunis", "Judo", 1919, "judo@est.tn", Instant.now());
        when(clubService.createClub(any(ClubRequest.class))).thenReturn(res);

        mockMvc.perform(post("/api/clubs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    @DisplayName("POST /api/clubs/{id}/coaches adds coach and returns 201")
    void addCoach() throws Exception {
        CoachRequest req = new CoachRequest("Ali", "Ben", "Judo", "ali@est.tn");
        CoachResponse res = new CoachResponse(5L, "Ali", "Ben", "Judo", "ali@est.tn", 1L, "EST Judo", Instant.now());
        when(clubService.addCoach(eq(1L), any(CoachRequest.class))).thenReturn(res);

        mockMvc.perform(post("/api/clubs/1/coaches")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.clubName").value("EST Judo"));
    }

    @Test
    @DisplayName("GET /api/clubs/99 returns 404 when missing")
    void getMissingClub() throws Exception {
        when(clubService.getClubById(99L)).thenThrow(new ResourceNotFoundException("Club not found with id: 99"));

        mockMvc.perform(get("/api/clubs/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }
}
