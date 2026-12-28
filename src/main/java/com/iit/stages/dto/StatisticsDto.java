package com.iit.stages.dto;

/** Nombre de stages, au total et par statut. */
public record StatisticsDto(long total, long planned, long inProgress, long completed) {
}
