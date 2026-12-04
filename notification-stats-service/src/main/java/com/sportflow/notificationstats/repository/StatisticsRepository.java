package com.sportflow.notificationstats.repository;

import com.sportflow.notificationstats.entity.Statistics;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;

@Repository
public interface StatisticsRepository extends JpaRepository<Statistics, Long> {

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE Statistics s SET s.competitionsCreated = s.competitionsCreated + 1, s.updatedAt = :now WHERE s.id = 1")
    int incrementCompetitionsCreated(@Param("now") Instant now);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE Statistics s SET s.registrationsCreated = s.registrationsCreated + 1, s.updatedAt = :now WHERE s.id = 1")
    int incrementRegistrationsCreated(@Param("now") Instant now);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE Statistics s SET s.registrationsRejected = s.registrationsRejected + 1, s.updatedAt = :now WHERE s.id = 1")
    int incrementRegistrationsRejected(@Param("now") Instant now);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE Statistics s SET s.matchesFinished = s.matchesFinished + 1, s.updatedAt = :now WHERE s.id = 1")
    int incrementMatchesFinished(@Param("now") Instant now);
}
