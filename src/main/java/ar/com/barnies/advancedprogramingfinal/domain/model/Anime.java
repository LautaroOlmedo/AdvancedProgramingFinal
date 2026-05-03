package ar.com.barnies.advancedprogramingfinal.domain.model;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public final class Anime {

    private final UUID id;
    private final String name;
    private final AnimeSeries series;
    private final int episodeCount;
    private final int characterCount;
    private final Instant createdAt;
    private final boolean active;

    public Anime(UUID id,
                 String name,
                 AnimeSeries series,
                 int episodeCount,
                 int characterCount,
                 Instant createdAt,
                 boolean active) {
        this.id = Objects.requireNonNull(id, "id");
        this.name = Objects.requireNonNull(name, "name");
        this.series = Objects.requireNonNull(series, "series");
        if (episodeCount < 0) {
            throw new IllegalArgumentException("episodeCount must be >= 0");
        }
        if (characterCount < 0) {
            throw new IllegalArgumentException("characterCount must be >= 0");
        }
        this.episodeCount = episodeCount;
        this.characterCount = characterCount;
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt");
        this.active = active;
    }

    public Anime withUpdates(String name, AnimeSeries series, int episodeCount, int characterCount) {
        return new Anime(id, name, series, episodeCount, characterCount, createdAt, active);
    }

    public Anime deactivated() {
        return new Anime(id, name, series, episodeCount, characterCount, createdAt, false);
    }

    public UUID id() { return id; }
    public String name() { return name; }
    public AnimeSeries series() { return series; }
    public int episodeCount() { return episodeCount; }
    public int characterCount() { return characterCount; }
    public Instant createdAt() { return createdAt; }
    public boolean active() { return active; }
}
