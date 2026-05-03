package ar.com.barnies.advancedprogramingfinal.application.port.in;

import ar.com.barnies.advancedprogramingfinal.domain.model.Anime;
import ar.com.barnies.advancedprogramingfinal.domain.model.AnimeSeries;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface GetAnimeUseCase {
    List<Anime> listActive(Optional<AnimeSeries> series);
    Anime getActiveById(UUID id);
}
