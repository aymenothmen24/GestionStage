package com.iit.stages.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Avancement déclaré par l'étudiant. */
public record ProgressDto(
        // Integer et non int : un champ absent donne null (refusé), et non 0
        @NotNull(message = "L'avancement est obligatoire")
        @Min(value = 0, message = "Le minimum est 0")
        @Max(value = 100, message = "Le maximum est 100")
        Integer progress,

        @Size(max = 2000, message = "2000 caractères maximum")
        String note) {
}
