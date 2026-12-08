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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ClubService {

    private final ClubRepository clubRepository;
    private final CoachRepository coachRepository;

    public ClubService(ClubRepository clubRepository, CoachRepository coachRepository) {
        this.clubRepository = clubRepository;
        this.coachRepository = coachRepository;
    }

    @Transactional(readOnly = true)
    public List<ClubResponse> getAllClubs() {
        return clubRepository.findAll().stream()
                .map(this::toClubResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ClubResponse getClubById(Long id) {
        Club club = clubRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Club not found with id: " + id));
        return toClubResponse(club);
    }

    public ClubResponse createClub(ClubRequest request) {
        if (clubRepository.existsByNameIgnoreCase(request.name())) {
            throw new DuplicateResourceException("Club already exists with name: " + request.name());
        }
        Club club = new Club(request.name(), request.city(), request.sport(), request.foundedYear(), request.email());
        return toClubResponse(clubRepository.save(club));
    }

    public ClubResponse updateClub(Long id, ClubRequest request) {
        Club club = clubRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Club not found with id: " + id));
        club.setName(request.name());
        club.setCity(request.city());
        club.setSport(request.sport());
        club.setFoundedYear(request.foundedYear());
        club.setEmail(request.email());
        return toClubResponse(clubRepository.save(club));
    }

    public void deleteClub(Long id) {
        if (!clubRepository.existsById(id)) {
            throw new ResourceNotFoundException("Club not found with id: " + id);
        }
        clubRepository.deleteById(id);
    }

    public CoachResponse addCoach(Long clubId, CoachRequest request) {
        Club club = clubRepository.findById(clubId)
                .orElseThrow(() -> new ResourceNotFoundException("Club not found with id: " + clubId));
        if (coachRepository.existsByEmailIgnoreCase(request.email())) {
            throw new DuplicateResourceException("Coach already exists with email: " + request.email());
        }
        Coach coach = new Coach(request.firstName(), request.lastName(), request.specialty(), request.email(), club);
        return toCoachResponse(coachRepository.save(coach));
    }

    @Transactional(readOnly = true)
    public List<CoachResponse> getCoachesByClub(Long clubId) {
        if (!clubRepository.existsById(clubId)) {
            throw new ResourceNotFoundException("Club not found with id: " + clubId);
        }
        return coachRepository.findByClubId(clubId).stream()
                .map(this::toCoachResponse)
                .toList();
    }

    public void deleteCoach(Long clubId, Long coachId) {
        Coach coach = coachRepository.findById(coachId)
                .orElseThrow(() -> new ResourceNotFoundException("Coach not found with id: " + coachId));
        if (!coach.getClub().getId().equals(clubId)) {
            throw new ResourceNotFoundException("Coach " + coachId + " does not belong to club " + clubId);
        }
        coachRepository.delete(coach);
    }

    private ClubResponse toClubResponse(Club club) {
        return new ClubResponse(
                club.getId(),
                club.getName(),
                club.getCity(),
                club.getSport(),
                club.getFoundedYear(),
                club.getEmail(),
                club.getCreatedAt()
        );
    }

    private CoachResponse toCoachResponse(Coach coach) {
        return new CoachResponse(
                coach.getId(),
                coach.getFirstName(),
                coach.getLastName(),
                coach.getSpecialty(),
                coach.getEmail(),
                coach.getClub().getId(),
                coach.getClub().getName(),
                coach.getCreatedAt()
        );
    }
}
