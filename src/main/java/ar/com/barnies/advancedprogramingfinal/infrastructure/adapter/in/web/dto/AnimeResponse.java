package ar.com.barnies.advancedprogramingfinal.infrastructure.adapter.in.web.dto;

import ar.com.barnies.advancedprogramingfinal.domain.model.AnimeSeries;

import java.time.Instant;
import java.util.UUID;

public record AnimeResponse(
        UUID id,
        String name,
        AnimeSeries series,
        int episodeCount,
        int characterCount,
        Instant createdAt,
        boolean active
) {}
