package ar.com.barnies.advancedprogramingfinal.infrastructure.adapter.in.web.mapper;

import ar.com.barnies.advancedprogramingfinal.domain.model.Anime;
import ar.com.barnies.advancedprogramingfinal.infrastructure.adapter.in.web.dto.AnimeResponse;

public final class AnimeWebMapper {

    private AnimeWebMapper() {}

    public static AnimeResponse toResponse(Anime anime) {
        return new AnimeResponse(
                anime.id(),
                anime.name(),
                anime.series(),
                anime.episodeCount(),
                anime.characterCount(),
                anime.createdAt(),
                anime.active()
        );
    }
}
