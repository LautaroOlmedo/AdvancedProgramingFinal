package ar.com.barnies.advancedprogramingfinal.application.port.out;

import ar.com.barnies.advancedprogramingfinal.domain.model.Anime;
import ar.com.barnies.advancedprogramingfinal.domain.model.AnimeSeries;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AnimeRepository {
    Anime save(Anime anime);
    Optional<Anime> findById(UUID id);
    List<Anime> findAllActive(Optional<AnimeSeries> seriesFilter);
}
