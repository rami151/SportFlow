package com.sportflow.competition.service;

import com.sportflow.competition.client.EligibilityCheckResult;
import com.sportflow.competition.client.EligibilityClient;
import com.sportflow.competition.client.FederationClient;
import com.sportflow.competition.client.LicenseVerificationResult;
import com.sportflow.competition.dto.*;
import com.sportflow.competition.entity.*;
import com.sportflow.competition.event.CompetitionCreatedEvent;
import com.sportflow.competition.event.EventPublisher;
import com.sportflow.competition.event.RegistrationCreatedEvent;
import com.sportflow.competition.event.RegistrationRejectedEvent;
import com.sportflow.competition.exception.*;
import com.sportflow.competition.repository.CompetitionRepository;
import com.sportflow.competition.repository.RegistrationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class CompetitionService {

    private static final Logger log = LoggerFactory.getLogger(CompetitionService.class);

    private final CompetitionRepository competitionRepository;
    private final RegistrationRepository registrationRepository;
    private final FederationClient federationClient;
    private final EligibilityClient eligibilityClient;
    private final EventPublisher eventPublisher;

    public CompetitionService(CompetitionRepository competitionRepository,
                              RegistrationRepository registrationRepository,
                              FederationClient federationClient,
                              EligibilityClient eligibilityClient,
                              EventPublisher eventPublisher) {
        this.competitionRepository = competitionRepository;
        this.registrationRepository = registrationRepository;
        this.federationClient = federationClient;
        this.eligibilityClient = eligibilityClient;
        this.eventPublisher = eventPublisher;
    }

    @Transactional(readOnly = true)
    public List<CompetitionResponse> getAllCompetitions() {
        return competitionRepository.findAll().stream()
                .map(this::toCompetitionResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public CompetitionResponse getCompetitionById(UUID id) {
        Competition comp = competitionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Competition not found with id: " + id));
        return toCompetitionResponse(comp);
    }

    public CompetitionResponse createCompetition(CompetitionCreateRequest request) {
        Competition comp = new Competition();
        comp.setName(request.name());
        comp.setSport(request.sport());
        comp.setLocation(request.location());
        comp.setDate(request.date());
        comp.setCategory(request.category());
        comp.setMaxParticipants(request.maxParticipants());
        comp.setStatus(CompetitionStatus.OPEN);
        comp.setCreatedAt(Instant.now());

        Competition saved = competitionRepository.save(comp);
        log.info("Created competition '{}' with id {}", saved.getName(), saved.getId());
        eventPublisher.publishCompetitionCreated(new CompetitionCreatedEvent(
                saved.getId(),
                saved.getName(),
                saved.getDate(),
                Instant.now()
        ));
        return toCompetitionResponse(saved);
    }

    public CompetitionResponse updateCompetition(UUID id, CompetitionUpdateRequest request) {
        Competition comp = competitionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Competition not found with id: " + id));

        comp.setName(request.name());
        comp.setSport(request.sport());
        comp.setLocation(request.location());
        comp.setDate(request.date());
        comp.setCategory(request.category());
        comp.setMaxParticipants(request.maxParticipants());
        comp.setStatus(request.status());

        Competition updated = competitionRepository.save(comp);
        log.info("Updated competition '{}' with id {}", updated.getName(), updated.getId());
        return toCompetitionResponse(updated);
    }

    public void deleteCompetition(UUID id) {
        if (!competitionRepository.existsById(id)) {
            throw new ResourceNotFoundException("Competition not found with id: " + id);
        }
        competitionRepository.deleteById(id);
        log.info("Deleted competition with id {}", id);
    }

    @Transactional(noRollbackFor = EligibilityServiceUnavailableException.class)
    public RegistrationResponse registerAthlete(UUID competitionId, RegistrationCreateRequest request) {
        log.info("Registering athlete {} for competition {}", request.athleteId(), competitionId);

        Competition competition = competitionRepository.findById(competitionId)
                .orElseThrow(() -> new ResourceNotFoundException("Competition not found with id: " + competitionId));

        // Rule 1: Cannot register to a CLOSED or FINISHED competition
        if (competition.getStatus() != CompetitionStatus.OPEN) {
            throw new CompetitionClosedException("Cannot register to competition in status: " + competition.getStatus());
        }

        // Rule 2: No duplicate registration of the same athlete in the same competition
        if (registrationRepository.existsByCompetitionIdAndAthleteId(competitionId, request.athleteId())) {
            throw new DuplicateRegistrationException("Athlete " + request.athleteId() + " is already registered for this competition");
        }

        // Rule 3: Respect maxParticipants
        long currentCount = registrationRepository.countByCompetitionIdAndStatusNot(competitionId, RegistrationStatus.REJECTED);
        if (currentCount >= competition.getMaxParticipants()) {
            throw new CompetitionFullException("Competition has reached max capacity of " + competition.getMaxParticipants());
        }

        // Save registration initially as PENDING
        Registration registration = new Registration();
        registration.setCompetitionId(competitionId);
        registration.setAthleteId(request.athleteId());
        registration.setAthleteAge(request.athleteAge());
        registration.setAthleteWeight(request.athleteWeight());
        registration.setLicenseNumber(request.licenseNumber());
        registration.setCategory(request.category());
        registration.setStatus(RegistrationStatus.PENDING);
        registration.setRejectionReason(null);
        registration.setCreatedAt(Instant.now());

        Registration saved = registrationRepository.saveAndFlush(registration);
        log.info("Athlete {} registration saved as PENDING, registrationId: {}", request.athleteId(), saved.getId());

        eventPublisher.publishRegistrationCreated(new RegistrationCreatedEvent(
                saved.getId(),
                saved.getAthleteId(),
                saved.getCompetitionId(),
                saved.getStatus().name(),
                Instant.now()
        ));

        // Step 1: Federation SOAP/Mock License Verification BEFORE Eligibility gRPC
        try {
            LicenseVerificationResult licenseResult = federationClient.verifyLicense(request.licenseNumber());
            if (!licenseResult.valid()) {
                log.info("License '{}' invalid/expired for athlete {}, registration {} REJECTED",
                        request.licenseNumber(), request.athleteId(), saved.getId());
                return rejectRegistration(saved, "LICENSE_EXPIRED");
            }
        } catch (LicenseNotFoundException ex) {
            log.info("License '{}' not found for athlete {}, registration {} REJECTED: {}",
                    request.licenseNumber(), request.athleteId(), saved.getId(), ex.getMessage());
            return rejectRegistration(saved, "LICENSE_NOT_FOUND");
        }

        // Step 2: Perform gRPC Eligibility Check
        try {
            EligibilityCheckResult eligibilityResult = eligibilityClient.checkEligibility(
                    request.athleteId(),
                    competitionId,
                    request.athleteAge(),
                    request.athleteWeight(),
                    request.licenseNumber(),
                    request.category()
            );

            if (eligibilityResult.eligible()) {
                saved.setStatus(RegistrationStatus.ACCEPTED);
                saved.setRejectionReason(null);
                saved = registrationRepository.save(saved);
                log.info("Eligibility check passed for athlete {}, registration {} ACCEPTED", request.athleteId(), saved.getId());
                return toRegistrationResponse(saved);
            }

            return rejectRegistration(saved, eligibilityResult.reason());

        } catch (EligibilityServiceUnavailableException ex) {
            log.error("Eligibility service unavailable for registration {}. Keeping status PENDING.", saved.getId());
            saved.setStatus(RegistrationStatus.PENDING);
            saved.setRejectionReason("ELIGIBILITY_SERVICE_UNAVAILABLE");
            registrationRepository.save(saved);

            throw new EligibilityServiceUnavailableException(
                    "Eligibility service is unavailable. Registration retained as PENDING.",
                    ex,
                    saved.getId()
            );
        }
    }

    private RegistrationResponse rejectRegistration(Registration registration, String reason) {
        registration.setStatus(RegistrationStatus.REJECTED);
        registration.setRejectionReason(reason);
        Registration saved = registrationRepository.save(registration);
        log.info("Registration {} REJECTED with reason: {}", saved.getId(), reason);

        eventPublisher.publishRegistrationRejected(new RegistrationRejectedEvent(
                saved.getId(),
                saved.getAthleteId(),
                saved.getCompetitionId(),
                saved.getRejectionReason(),
                Instant.now()
        ));
        return toRegistrationResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<RegistrationResponse> getRegistrationsForCompetition(UUID competitionId) {
        if (!competitionRepository.existsById(competitionId)) {
            throw new ResourceNotFoundException("Competition not found with id: " + competitionId);
        }
        return registrationRepository.findByCompetitionId(competitionId).stream()
                .map(this::toRegistrationResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public RegistrationResponse getRegistrationById(UUID id) {
        Registration reg = registrationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Registration not found with id: " + id));
        return toRegistrationResponse(reg);
    }

    private CompetitionResponse toCompetitionResponse(Competition comp) {
        long currentParticipants = registrationRepository.countByCompetitionIdAndStatusNot(comp.getId(), RegistrationStatus.REJECTED);
        return new CompetitionResponse(
                comp.getId(),
                comp.getName(),
                comp.getSport(),
                comp.getLocation(),
                comp.getDate(),
                comp.getCategory(),
                comp.getMaxParticipants(),
                comp.getStatus(),
                currentParticipants,
                comp.getCreatedAt()
        );
    }

    private RegistrationResponse toRegistrationResponse(Registration reg) {
        return new RegistrationResponse(
                reg.getId(),
                reg.getCompetitionId(),
                reg.getAthleteId(),
                reg.getAthleteAge(),
                reg.getAthleteWeight(),
                reg.getLicenseNumber(),
                reg.getCategory(),
                reg.getStatus(),
                reg.getRejectionReason(),
                reg.getCreatedAt()
        );
    }
}
