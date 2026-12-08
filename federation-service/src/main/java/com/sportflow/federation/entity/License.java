package com.sportflow.federation.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "licenses")
public class License {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "license_number", nullable = false, unique = true)
    private String licenseNumber;

    @Column(name = "athlete_name", nullable = false)
    private String athleteName;

    @Column(name = "expiration_date", nullable = false)
    private LocalDate expirationDate;

    protected License() {
    }

    public License(String licenseNumber, String athleteName, LocalDate expirationDate) {
        this.licenseNumber = licenseNumber;
        this.athleteName = athleteName;
        this.expirationDate = expirationDate;
    }

    public Long getId() {
        return id;
    }

    public String getLicenseNumber() {
        return licenseNumber;
    }

    public String getAthleteName() {
        return athleteName;
    }

    public LocalDate getExpirationDate() {
        return expirationDate;
    }

    public boolean isValid() {
        return !expirationDate.isBefore(LocalDate.now());
    }
}
