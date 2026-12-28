package com.iit.stages.dto;

import java.time.LocalDate;

import com.iit.stages.entity.Deliverable;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record DeliverableDto(
        Long id,

        @NotBlank(message = "Le titre est obligatoire")
        @Size(max = 255, message = "Le titre est trop long")
        String title,

        @Size(max = 2000, message = "2000 caractères maximum")
        String description,

        @Pattern(regexp = "^(https?://.*)?$", message = "Le lien doit commencer par http:// ou https://")
        @Size(max = 255, message = "Le lien est trop long")
        String link,

        LocalDate submittedAt) {

    public static DeliverableDto from(Deliverable deliverable) {
        return new DeliverableDto(deliverable.getId(), deliverable.getTitle(), deliverable.getDescription(),
                deliverable.getLink(), deliverable.getSubmittedAt());
    }

    // La date est mise automatiquement par l'entité
    public Deliverable toEntity() {
        Deliverable deliverable = new Deliverable();
        deliverable.setTitle(title);
        deliverable.setDescription(description);
        deliverable.setLink(link);
        return deliverable;
    }
}
