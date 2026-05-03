package ar.com.barnies.advancedprogramingfinal.application.service;

import ar.com.barnies.advancedprogramingfinal.application.port.in.CreateAnimeUseCase;
import ar.com.barnies.advancedprogramingfinal.application.port.in.DeleteAnimeUseCase;
import ar.com.barnies.advancedprogramingfinal.application.port.in.GetAnimeUseCase;
import ar.com.barnies.advancedprogramingfinal.application.port.in.UpdateAnimeUseCase;
import ar.com.barnies.advancedprogramingfinal.application.port.out.AnimeRepository;
import ar.com.barnies.advancedprogramingfinal.domain.exception.AnimeNotFoundException;
import ar.com.barnies.advancedprogramingfinal.domain.model.Anime;
import ar.com.barnies.advancedprogramingfinal.domain.model.AnimeSeries;

import java.time.Clock;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class AnimeService implements
        CreateAnimeUseCase, UpdateAnimeUseCase, DeleteAnimeUseCase, GetAnimeUseCase {

    private final AnimeRepository repository;
    private final Clock clock;

    public AnimeService(AnimeRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    @Override
    public Anime create(String name, AnimeSeries series, int episodeCount, int characterCount) {
        Anime anime = new Anime(
                UUID.randomUUID(),
                name,
                series,
                episodeCount,
                characterCount,
                clock.instant(),
                true
        );
        return repository.save(anime);
    }

    @Override
    public Anime update(UUID id, String name, AnimeSeries series, int episodeCount, int characterCount) {
        Anime existing = requireActive(id);
        Anime updated = existing.withUpdates(name, series, episodeCount, characterCount);
        return repository.save(updated);
    }

    @Override
    public void delete(UUID id) {
        Anime existing = requireActive(id);
        repository.save(existing.deactivated());
    }

    @Override
    public List<Anime> listActive(Optional<AnimeSeries> series) {
        return repository.findAllActive(series);
    }

    @Override
    public Anime getActiveById(UUID id) {
        return requireActive(id);
    }

    private Anime requireActive(UUID id) {
        return repository.findById(id)
                .filter(Anime::active)
                .orElseThrow(() -> new AnimeNotFoundException(id));
    }
}
