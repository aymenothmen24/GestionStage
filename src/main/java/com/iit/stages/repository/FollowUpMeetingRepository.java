package com.iit.stages.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.iit.stages.entity.FollowUpMeeting;

public interface FollowUpMeetingRepository extends JpaRepository<FollowUpMeeting, Long> {

    // Réunions d'un stage, de la plus récente à la plus ancienne
    List<FollowUpMeeting> findByInternshipIdOrderByMeetingDateDesc(Long internshipId);
}
