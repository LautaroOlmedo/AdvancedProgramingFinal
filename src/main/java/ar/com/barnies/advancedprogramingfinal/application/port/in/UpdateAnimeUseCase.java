package ar.com.barnies.advancedprogramingfinal.application.port.in;

import ar.com.barnies.advancedprogramingfinal.domain.model.Anime;
import ar.com.barnies.advancedprogramingfinal.domain.model.AnimeSeries;

import java.util.UUID;

public interface UpdateAnimeUseCase {
    Anime update(UUID id, String name, AnimeSeries series, int episodeCount, int characterCount);
}
