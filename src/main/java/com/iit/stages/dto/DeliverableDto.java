package com.iit.stages.dto;

import java.time.LocalDate;

import com.iit.stages.entity.Deliverable;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Livrable de l'étudiant échangé en JSON. */
public record DeliverableDto(
        Long id,

        @NotBlank(message = "Le titre est obligatoire")
        @Size(max = 255, message = "255 caractères maximum")
        String title,

        @Size(max = 2000, message = "2000 caractères maximum")
        String description,

        // Même règle que dans l'entité : refuse les liens dangereux (ex : javascript:)
        @Pattern(regexp = "^(https?://.*)?$", message = "Le lien doit commencer par http:// ou https://")
        @Size(max = 255, message = "255 caractères maximum")
        String link,

        LocalDate submittedAt) {

    public static DeliverableDto fromEntity(Deliverable deliverable) {
        return new DeliverableDto(deliverable.getId(), deliverable.getTitle(),
                deliverable.getDescription(), deliverable.getLink(), deliverable.getSubmittedAt());
    }

    // La date n'est pas copiée : c'est le serveur qui la choisit
    public Deliverable toEntity() {
        Deliverable deliverable = new Deliverable();
        deliverable.setTitle(title);
        deliverable.setDescription(description);
        deliverable.setLink(link);
        return deliverable;
    }
}
