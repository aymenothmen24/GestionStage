package com.iit.stages.dto;

import java.time.LocalDate;

import com.iit.stages.entity.Observation;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ObservationDto(
        Long id,

        @NotBlank(message = "L'observation est obligatoire")
        @Size(max = 2000, message = "2000 caractères maximum")
        String content,

        @Size(max = 2000, message = "2000 caractères maximum")
        String recommendation,

        LocalDate createdAt) {

    public static ObservationDto from(Observation observation) {
        return new ObservationDto(observation.getId(), observation.getContent(),
                observation.getRecommendation(), observation.getCreatedAt());
    }

    // La date est mise automatiquement par l'entité
    public Observation toEntity() {
        Observation observation = new Observation();
        observation.setContent(content);
        observation.setRecommendation(recommendation);
        return observation;
    }
}
