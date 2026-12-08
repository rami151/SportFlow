package com.sportflow.athlete.repository;

import com.sportflow.athlete.entity.Athlete;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AthleteRepository extends JpaRepository<Athlete, Long> {
    List<Athlete> findByClubId(Long clubId);
    boolean existsByLicenseNumber(String licenseNumber);
}
