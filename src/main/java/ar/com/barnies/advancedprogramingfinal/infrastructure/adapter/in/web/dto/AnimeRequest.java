package ar.com.barnies.advancedprogramingfinal.infrastructure.adapter.in.web.dto;

import ar.com.barnies.advancedprogramingfinal.domain.model.AnimeSeries;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record AnimeRequest(
        @NotBlank @Size(min = 1, max = 100) String name,
        @NotNull AnimeSeries series,
        @PositiveOrZero int episodeCount,
        @PositiveOrZero int characterCount
) {}
