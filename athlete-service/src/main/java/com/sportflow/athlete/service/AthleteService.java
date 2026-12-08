package com.sportflow.athlete.service;

import com.sportflow.athlete.dto.AthleteRequest;
import com.sportflow.athlete.dto.AthleteResponse;
import com.sportflow.athlete.entity.Athlete;
import com.sportflow.athlete.exception.DuplicateLicenseException;
import com.sportflow.athlete.exception.ResourceNotFoundException;
import com.sportflow.athlete.repository.AthleteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class AthleteService {

    private final AthleteRepository athleteRepository;

    public AthleteService(AthleteRepository athleteRepository) {
        this.athleteRepository = athleteRepository;
    }

    @Transactional(readOnly = true)
    public List<AthleteResponse> findAll(Long clubId) {
        List<Athlete> athletes = (clubId != null)
                ? athleteRepository.findByClubId(clubId)
                : athleteRepository.findAll();
        return athletes.stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public AthleteResponse findById(Long id) {
        Athlete athlete = athleteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Athlete not found with id: " + id));
        return toResponse(athlete);
    }

    public AthleteResponse create(AthleteRequest request) {
        if (athleteRepository.existsByLicenseNumber(request.licenseNumber())) {
            throw new DuplicateLicenseException("Athlete already exists with license: " + request.licenseNumber());
        }
        Athlete athlete = new Athlete(
                request.firstName(),
                request.lastName(),
                request.age(),
                request.weight(),
                request.licenseNumber(),
                request.clubId()
        );
        return toResponse(athleteRepository.save(athlete));
    }

    public AthleteResponse update(Long id, AthleteRequest request) {
        Athlete athlete = athleteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Athlete not found with id: " + id));

        if (!athlete.getLicenseNumber().equals(request.licenseNumber())
                && athleteRepository.existsByLicenseNumber(request.licenseNumber())) {
            throw new DuplicateLicenseException("Athlete already exists with license: " + request.licenseNumber());
        }

        athlete.setFirstName(request.firstName());
        athlete.setLastName(request.lastName());
        athlete.setAge(request.age());
        athlete.setWeight(request.weight());
        athlete.setLicenseNumber(request.licenseNumber());
        athlete.setClubId(request.clubId());
        return toResponse(athleteRepository.save(athlete));
    }

    public void delete(Long id) {
        if (!athleteRepository.existsById(id)) {
            throw new ResourceNotFoundException("Athlete not found with id: " + id);
        }
        athleteRepository.deleteById(id);
    }

    private AthleteResponse toResponse(Athlete athlete) {
        return new AthleteResponse(
                athlete.getId(),
                athlete.getFirstName(),
                athlete.getLastName(),
                athlete.getAge(),
                athlete.getWeight(),
                athlete.getLicenseNumber(),
                athlete.getClubId(),
                athlete.getAgeCategory(),
                athlete.getWeightCategory(),
                athlete.getCreatedAt()
        );
    }
}
