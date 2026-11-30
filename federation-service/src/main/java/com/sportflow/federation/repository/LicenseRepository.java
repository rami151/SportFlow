package main.java.com.sportflow.federation.repository;

import com.sportflow.federation.entity.License;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface LicenseRepository extends JpaRepository<License, Long> {
    Optional<License> findByLicenseNumber(String licenseNumber);
}