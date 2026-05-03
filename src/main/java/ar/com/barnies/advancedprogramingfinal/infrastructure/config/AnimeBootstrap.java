package ar.com.barnies.advancedprogramingfinal.infrastructure.config;

import ar.com.barnies.advancedprogramingfinal.application.port.in.CreateAnimeUseCase;
import ar.com.barnies.advancedprogramingfinal.application.port.out.AnimeRepository;
import ar.com.barnies.advancedprogramingfinal.domain.model.AnimeSeries;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;
import java.util.Optional;

@Configuration
public class AnimeBootstrap {

    private static final Logger log = LoggerFactory.getLogger(AnimeBootstrap.class);

    private record SeedAnime(String name, AnimeSeries series, int episodeCount, int characterCount) {}

    private static final List<SeedAnime> SEED = List.of(
            new SeedAnime("Dragon Ball", AnimeSeries.DRAGON_BALL, 153, 40),
            new SeedAnime("Dragon Ball Z", AnimeSeries.DRAGON_BALL_Z, 291, 70),
            new SeedAnime("Naruto", AnimeSeries.NARUTO, 220, 100)
    );

    @Bean
    public ApplicationRunner seedAnimes(AnimeRepository animeRepository, CreateAnimeUseCase createAnime) {
        return args -> {
            if (!animeRepository.findAllActive(Optional.empty()).isEmpty()) {
                log.info("Skipping anime bootstrap: repository is not empty");
                return;
            }
            SEED.forEach(seed ->
                    createAnime.create(seed.name(), seed.series(), seed.episodeCount(), seed.characterCount()));
            log.info("Bootstrapped {} animes: {}",
                    SEED.size(),
                    SEED.stream().map(SeedAnime::name).toList());
        };
    }
}
