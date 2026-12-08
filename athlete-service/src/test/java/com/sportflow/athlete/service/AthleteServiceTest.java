package com.sportflow.athlete.service;

import com.sportflow.athlete.dto.AthleteRequest;
import com.sportflow.athlete.dto.AthleteResponse;
import com.sportflow.athlete.entity.AgeCategory;
import com.sportflow.athlete.entity.Athlete;
import com.sportflow.athlete.entity.WeightCategory;
import com.sportflow.athlete.exception.DuplicateLicenseException;
import com.sportflow.athlete.exception.ResourceNotFoundException;
import com.sportflow.athlete.repository.AthleteRepository;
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
class AthleteServiceTest {

    @Mock
    private AthleteRepository athleteRepository;

    @InjectMocks
    private AthleteService athleteService;

    @Test
    @DisplayName("create computes AgeCategory and WeightCategory automatically")
    void createComputesCategories() {
        AthleteRequest req = new AthleteRequest("Ahmed", "Ben Salah", 24, 73.0, "LIC-1001", 1L);
        when(athleteRepository.existsByLicenseNumber("LIC-1001")).thenReturn(false);
        when(athleteRepository.save(any(Athlete.class))).thenAnswer(inv -> {
            Athlete a = inv.getArgument(0);
            a.setId(1L);
            return a;
        });

        AthleteResponse res = athleteService.create(req);
        assertThat(res.id()).isEqualTo(1L);
        assertThat(res.ageCategory()).isEqualTo(AgeCategory.SENIOR);
        assertThat(res.weightCategory()).isEqualTo(WeightCategory.MIDDLEWEIGHT);
    }

    @Test
    @DisplayName("create rejects duplicate licenseNumber")
    void createDuplicateLicense() {
        AthleteRequest req = new AthleteRequest("Ahmed", "Ben Salah", 24, 73.0, "LIC-1001", 1L);
        when(athleteRepository.existsByLicenseNumber("LIC-1001")).thenReturn(true);

        assertThatThrownBy(() -> athleteService.create(req))
                .isInstanceOf(DuplicateLicenseException.class);
    }

    @Test
    @DisplayName("findAll filters by clubId when provided")
    void findAllByClubId() {
        Athlete a = new Athlete("Sarra", "Trabelsi", 16, 55.0, "LIC-1002", 2L);
        a.setId(2L);
        when(athleteRepository.findByClubId(2L)).thenReturn(List.of(a));

        List<AthleteResponse> res = athleteService.findAll(2L);
        assertThat(res).hasSize(1);
        assertThat(res.get(0).ageCategory()).isEqualTo(AgeCategory.JUNIOR);
        assertThat(res.get(0).weightCategory()).isEqualTo(WeightCategory.LIGHTWEIGHT);
    }

    @Test
    @DisplayName("findById throws ResourceNotFoundException when missing")
    void findByIdNotFound() {
        when(athleteRepository.findById(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> athleteService.findById(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("delete removes existing athlete")
    void deleteSuccess() {
        when(athleteRepository.existsById(1L)).thenReturn(true);
        athleteService.delete(1L);
        verify(athleteRepository).deleteById(1L);
    }
}
