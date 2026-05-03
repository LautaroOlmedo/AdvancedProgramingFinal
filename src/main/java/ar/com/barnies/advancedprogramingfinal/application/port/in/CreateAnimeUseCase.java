package ar.com.barnies.advancedprogramingfinal.application.port.in;

import ar.com.barnies.advancedprogramingfinal.domain.model.Anime;
import ar.com.barnies.advancedprogramingfinal.domain.model.AnimeSeries;

public interface CreateAnimeUseCase {
    Anime create(String name, AnimeSeries series, int episodeCount, int characterCount);
}
