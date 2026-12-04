package com.sportflow.notificationstats.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "statistics")
public class Statistics {

    public static final long SINGLETON_ID = 1L;

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private Long id;

    @Column(name = "competitions_created", nullable = false)
    private long competitionsCreated;

    @Column(name = "registrations_created", nullable = false)
    private long registrationsCreated;

    @Column(name = "registrations_rejected", nullable = false)
    private long registrationsRejected;

    @Column(name = "matches_finished", nullable = false)
    private long matchesFinished;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public Statistics() {
    }

    public Statistics(Long id, long competitionsCreated, long registrationsCreated,
                      long registrationsRejected, long matchesFinished, Instant updatedAt) {
        this.id = id;
        this.competitionsCreated = competitionsCreated;
        this.registrationsCreated = registrationsCreated;
        this.registrationsRejected = registrationsRejected;
        this.matchesFinished = matchesFinished;
        this.updatedAt = updatedAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public long getCompetitionsCreated() {
        return competitionsCreated;
    }

    public void setCompetitionsCreated(long competitionsCreated) {
        this.competitionsCreated = competitionsCreated;
    }

    public long getRegistrationsCreated() {
        return registrationsCreated;
    }

    public void setRegistrationsCreated(long registrationsCreated) {
        this.registrationsCreated = registrationsCreated;
    }

    public long getRegistrationsRejected() {
        return registrationsRejected;
    }

    public void setRegistrationsRejected(long registrationsRejected) {
        this.registrationsRejected = registrationsRejected;
    }

    public long getMatchesFinished() {
        return matchesFinished;
    }

    public void setMatchesFinished(long matchesFinished) {
        this.matchesFinished = matchesFinished;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }
}
