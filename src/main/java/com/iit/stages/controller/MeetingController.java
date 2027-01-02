package com.iit.stages.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.iit.stages.entity.FollowUpMeeting;
import com.iit.stages.service.BusinessException;
import com.iit.stages.service.CurrentUserService;
import com.iit.stages.service.MeetingService;

import jakarta.validation.Valid;

/** Gestion des réunions de suivi par l'enseignant. */
@Controller
@RequestMapping("/teacher")
public class MeetingController {

    private final MeetingService meetingService;
    private final CurrentUserService currentUserService;

    public MeetingController(MeetingService meetingService, CurrentUserService currentUserService) {
        this.meetingService = meetingService;
        this.currentUserService = currentUserService;
    }

    // Sécurité : le formulaire peut remplir seulement ces champs (pas l'id ni le stage)
    @InitBinder("meeting")
    public void limitFormFields(WebDataBinder binder) {
        binder.setAllowedFields("subject", "meetingDate", "notes");
    }

    @GetMapping("/internships/{internshipId}/meetings")
    public String list(@PathVariable Long internshipId, Model model) {
        model.addAttribute("meeting", new FollowUpMeeting());
        return showList(internshipId, model);
    }

    @PostMapping("/internships/{internshipId}/meetings")
    public String create(@PathVariable Long internshipId,
            @Valid @ModelAttribute("meeting") FollowUpMeeting meeting, BindingResult result,
            Model model, RedirectAttributes redirectAttributes) {
        currentUserService.findAllowedInternship(internshipId);
        if (result.hasErrors()) {
            return showList(internshipId, model);
        }
        try {
            meetingService.create(internshipId, meeting);
        } catch (BusinessException exception) {
            model.addAttribute("error", exception.getMessage());
            return showList(internshipId, model);
        }
        redirectAttributes.addFlashAttribute("success", "Réunion ajoutée");
        return "redirect:/teacher/internships/" + internshipId + "/meetings";
    }

    @GetMapping("/meetings/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        FollowUpMeeting meeting = findAllowedMeeting(id);
        model.addAttribute("meeting", meeting);
        return prepareEditPage(meeting, model);
    }

    @PostMapping("/meetings/{id}")
    public String update(@PathVariable Long id, @Valid @ModelAttribute("meeting") FollowUpMeeting meeting,
            BindingResult result, Model model, RedirectAttributes redirectAttributes) {
        FollowUpMeeting savedMeeting = findAllowedMeeting(id);
        if (result.hasErrors()) {
            return prepareEditPage(savedMeeting, model);
        }
        FollowUpMeeting updated = meetingService.update(id, meeting);
        redirectAttributes.addFlashAttribute("success", "Réunion modifiée");
        return redirectToList(updated);
    }

    @PostMapping("/meetings/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        FollowUpMeeting meeting = findAllowedMeeting(id);
        meetingService.delete(id);
        redirectAttributes.addFlashAttribute("success", "Réunion supprimée");
        return redirectToList(meeting);
    }

    // Refuse la réunion d'un étudiant suivi par un autre enseignant
    private FollowUpMeeting findAllowedMeeting(Long id) {
        FollowUpMeeting meeting = meetingService.findById(id);
        currentUserService.checkAccess(meeting.getInternship());
        return meeting;
    }

    // Page avec la liste des réunions et le formulaire d'ajout
    private String showList(Long internshipId, Model model) {
        model.addAttribute("internship", currentUserService.findAllowedInternship(internshipId));
        model.addAttribute("meetings", meetingService.findByInternship(internshipId));
        return "teacher/meetings";
    }

    private String prepareEditPage(FollowUpMeeting savedMeeting, Model model) {
        model.addAttribute("meetingId", savedMeeting.getId());
        model.addAttribute("internship", savedMeeting.getInternship());
        return "teacher/meeting-form";
    }

    private String redirectToList(FollowUpMeeting meeting) {
        return "redirect:/teacher/internships/" + meeting.getInternship().getId() + "/meetings";
    }
}
