package com.sportflow.club.controller;

import com.sportflow.club.dto.ClubRequest;
import com.sportflow.club.dto.ClubResponse;
import com.sportflow.club.dto.CoachRequest;
import com.sportflow.club.dto.CoachResponse;
import com.sportflow.club.service.ClubService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/clubs")
public class ClubController {

    private final ClubService clubService;

    public ClubController(ClubService clubService) {
        this.clubService = clubService;
    }

    @GetMapping
    public ResponseEntity<List<ClubResponse>> getAllClubs() {
        return ResponseEntity.ok(clubService.getAllClubs());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ClubResponse> getClubById(@PathVariable Long id) {
        return ResponseEntity.ok(clubService.getClubById(id));
    }

    @PostMapping
    public ResponseEntity<ClubResponse> createClub(@Valid @RequestBody ClubRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(clubService.createClub(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ClubResponse> updateClub(@PathVariable Long id,
                                                 @Valid @RequestBody ClubRequest request) {
        return ResponseEntity.ok(clubService.updateClub(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteClub(@PathVariable Long id) {
        clubService.deleteClub(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/coaches")
    public ResponseEntity<List<CoachResponse>> getCoaches(@PathVariable("id") Long clubId) {
        return ResponseEntity.ok(clubService.getCoachesByClub(clubId));
    }

    @PostMapping("/{id}/coaches")
    public ResponseEntity<CoachResponse> addCoach(@PathVariable("id") Long clubId,
                                                  @Valid @RequestBody CoachRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(clubService.addCoach(clubId, request));
    }

    @DeleteMapping("/{clubId}/coaches/{coachId}")
    public ResponseEntity<Void> deleteCoach(@PathVariable Long clubId, @PathVariable Long coachId) {
        clubService.deleteCoach(clubId, coachId);
        return ResponseEntity.noContent().build();
    }
}
