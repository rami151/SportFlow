package com.sportflow.club.service;

import com.sportflow.club.dto.ClubRequest;
import com.sportflow.club.dto.ClubResponse;
import com.sportflow.club.dto.CoachRequest;
import com.sportflow.club.dto.CoachResponse;
import com.sportflow.club.entity.Club;
import com.sportflow.club.entity.Coach;
import com.sportflow.club.exception.DuplicateResourceException;
import com.sportflow.club.exception.ResourceNotFoundException;
import com.sportflow.club.repository.ClubRepository;
import com.sportflow.club.repository.CoachRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ClubServiceTest {

    @Mock
    private ClubRepository clubRepository;

    @Mock
    private CoachRepository coachRepository;

    @InjectMocks
    private ClubService clubService;

    private Club club;

    @BeforeEach
    void setUp() {
        club = new Club("Club Africain Judo", "Tunis", "Judo", 1920, "judo@ca.tn");
        club.setId(1L);
    }

    @Test
    @DisplayName("createClub saves new club")
    void createClub() {
        ClubRequest req = new ClubRequest("Club Africain Judo", "Tunis", "Judo", 1920, "judo@ca.tn");
        when(clubRepository.existsByNameIgnoreCase("Club Africain Judo")).thenReturn(false);
        when(clubRepository.save(any(Club.class))).thenReturn(club);

        ClubResponse res = clubService.createClub(req);
        assertThat(res.id()).isEqualTo(1L);
        assertThat(res.name()).isEqualTo("Club Africain Judo");
    }

    @Test
    @DisplayName("createClub rejects duplicate club name")
    void createClubDuplicate() {
        ClubRequest req = new ClubRequest("Club Africain Judo", "Tunis", "Judo", 1920, "judo@ca.tn");
        when(clubRepository.existsByNameIgnoreCase("Club Africain Judo")).thenReturn(true);

        assertThatThrownBy(() -> clubService.createClub(req))
                .isInstanceOf(DuplicateResourceException.class);
    }

    @Test
    @DisplayName("addCoach associates coach with existing club")
    void addCoach() {
        CoachRequest req = new CoachRequest("Ali", "Mansouri", "Judo", "ali@ca.tn");
        Coach saved = new Coach("Ali", "Mansouri", "Judo", "ali@ca.tn", club);
        saved.setId(10L);

        when(clubRepository.findById(1L)).thenReturn(Optional.of(club));
        when(coachRepository.existsByEmailIgnoreCase("ali@ca.tn")).thenReturn(false);
        when(coachRepository.save(any(Coach.class))).thenReturn(saved);

        CoachResponse res = clubService.addCoach(1L, req);
        assertThat(res.id()).isEqualTo(10L);
        assertThat(res.clubId()).isEqualTo(1L);
        assertThat(res.clubName()).isEqualTo("Club Africain Judo");
    }

    @Test
    @DisplayName("getCoachesByClub returns coaches for existing club")
    void getCoachesByClub() {
        Coach coach = new Coach("Ali", "Mansouri", "Judo", "ali@ca.tn", club);
        coach.setId(10L);

        when(clubRepository.existsById(1L)).thenReturn(true);
        when(coachRepository.findByClubId(1L)).thenReturn(List.of(coach));

        List<CoachResponse> list = clubService.getCoachesByClub(1L);
        assertThat(list).hasSize(1);
        assertThat(list.get(0).firstName()).isEqualTo("Ali");
    }

    @Test
    @DisplayName("getClubById throws ResourceNotFoundException when missing")
    void getClubNotFound() {
        when(clubRepository.findById(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> clubService.getClubById(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("deleteClub deletes existing club")
    void deleteClub() {
        when(clubRepository.existsById(1L)).thenReturn(true);
        clubService.deleteClub(1L);
        verify(clubRepository).deleteById(1L);
    }
}
