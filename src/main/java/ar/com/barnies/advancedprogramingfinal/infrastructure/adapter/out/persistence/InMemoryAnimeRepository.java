package ar.com.barnies.advancedprogramingfinal.infrastructure.adapter.out.persistence;

import ar.com.barnies.advancedprogramingfinal.application.port.out.AnimeRepository;
import ar.com.barnies.advancedprogramingfinal.domain.model.Anime;
import ar.com.barnies.advancedprogramingfinal.domain.model.AnimeSeries;
import org.springframework.stereotype.Repository;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Repository
public class InMemoryAnimeRepository implements AnimeRepository {

    private final ConcurrentMap<UUID, Anime> store = new ConcurrentHashMap<>();

    @Override
    public Anime save(Anime anime) {
        store.put(anime.id(), anime);
        return anime;
    }

    @Override
    public Optional<Anime> findById(UUID id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<Anime> findAllActive(Optional<AnimeSeries> seriesFilter) {
        return store.values().stream()
                .filter(Anime::active)
                .filter(a -> seriesFilter.map(s -> s == a.series()).orElse(true))
                .sorted(Comparator.comparing(Anime::createdAt))
                .toList();
    }
}
