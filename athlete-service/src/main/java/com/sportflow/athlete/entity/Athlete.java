package com.sportflow.athlete.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "athletes")
public class Athlete {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "first_name", nullable = false)
    private String firstName;

    @Column(name = "last_name", nullable = false)
    private String lastName;

    @Column(name = "age", nullable = false)
    private int age;

    @Column(name = "weight", nullable = false)
    private double weight;

    @Column(name = "license_number", nullable = false, unique = true, length = 100)
    private String licenseNumber;

    @Column(name = "club_id", nullable = false)
    private Long clubId;

    @Enumerated(EnumType.STRING)
    @Column(name = "age_category", nullable = false, length = 30)
    private AgeCategory ageCategory;

    @Enumerated(EnumType.STRING)
    @Column(name = "weight_category", nullable = false, length = 30)
    private WeightCategory weightCategory;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    public Athlete() {
    }

    public Athlete(String firstName, String lastName, int age, double weight, String licenseNumber, Long clubId) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.age = age;
        this.weight = weight;
        this.licenseNumber = licenseNumber;
        this.clubId = clubId;
        this.ageCategory = AgeCategory.fromAge(age);
        this.weightCategory = WeightCategory.fromWeight(weight);
        this.createdAt = Instant.now();
    }

    @PrePersist
    public void prePersist() {
        if (this.createdAt == null) {
            this.createdAt = Instant.now();
        }
        recomputeCategories();
    }

    @PreUpdate
    public void recomputeCategories() {
        this.ageCategory = AgeCategory.fromAge(this.age);
        this.weightCategory = WeightCategory.fromWeight(this.weight);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
        this.ageCategory = AgeCategory.fromAge(age);
    }

    public double getWeight() {
        return weight;
    }

    public void setWeight(double weight) {
        this.weight = weight;
        this.weightCategory = WeightCategory.fromWeight(weight);
    }

    public String getLicenseNumber() {
        return licenseNumber;
    }

    public void setLicenseNumber(String licenseNumber) {
        this.licenseNumber = licenseNumber;
    }

    public Long getClubId() {
        return clubId;
    }

    public void setClubId(Long clubId) {
        this.clubId = clubId;
    }

    public AgeCategory getAgeCategory() {
        return ageCategory;
    }

    public WeightCategory getWeightCategory() {
        return weightCategory;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
