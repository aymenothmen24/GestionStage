package com.iit.stages.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.iit.stages.entity.FollowUpMeeting;
import com.iit.stages.entity.Internship;
import com.iit.stages.repository.FollowUpMeetingRepository;

@Service
public class MeetingService {

    private final FollowUpMeetingRepository meetingRepository;
    private final InternshipService internshipService;

    public MeetingService(FollowUpMeetingRepository meetingRepository, InternshipService internshipService) {
        this.meetingRepository = meetingRepository;
        this.internshipService = internshipService;
    }

    public List<FollowUpMeeting> findByInternship(Long internshipId) {
        return meetingRepository.findByInternshipIdOrderByMeetingDateDesc(internshipId);
    }

    public FollowUpMeeting findById(Long id) {
        return meetingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Réunion introuvable"));
    }

    // Pas de nouvelle réunion pour un stage terminé. Les anciennes restent modifiables (compte rendu)
    @Transactional
    public FollowUpMeeting create(Long internshipId, FollowUpMeeting meeting) {
        Internship internship = internshipService.findById(internshipId);
        internshipService.checkNotCompleted(internship);
        meeting.setInternship(internship);
        return meetingRepository.save(meeting);
    }

    @Transactional
    public FollowUpMeeting update(Long id, FollowUpMeeting newData) {
        FollowUpMeeting meeting = findById(id);
        meeting.setSubject(newData.getSubject());
        meeting.setMeetingDate(newData.getMeetingDate());
        meeting.setNotes(newData.getNotes());
        return meetingRepository.save(meeting);
    }

    @Transactional
    public void delete(Long id) {
        meetingRepository.delete(findById(id));
    }
}
