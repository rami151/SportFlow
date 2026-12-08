package com.sportflow.club.repository;

import com.sportflow.club.entity.Coach;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CoachRepository extends JpaRepository<Coach, Long> {
    List<Coach> findByClubId(Long clubId);
    boolean existsByEmailIgnoreCase(String email);
}
