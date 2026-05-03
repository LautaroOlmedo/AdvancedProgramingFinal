package ar.com.barnies.advancedprogramingfinal.application.service;

import ar.com.barnies.advancedprogramingfinal.domain.exception.AnimeNotFoundException;
import ar.com.barnies.advancedprogramingfinal.domain.model.Anime;
import ar.com.barnies.advancedprogramingfinal.domain.model.AnimeSeries;
import ar.com.barnies.advancedprogramingfinal.infrastructure.adapter.out.persistence.InMemoryAnimeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AnimeServiceTest {

    private InMemoryAnimeRepository repo;
    private Clock fixed;
    private AnimeService service;

    @BeforeEach
    void setUp() {
        repo = new InMemoryAnimeRepository();
        fixed = Clock.fixed(Instant.parse("2026-05-03T10:00:00Z"), ZoneOffset.UTC);
        service = new AnimeService(repo, fixed);
    }

    @Test
    void createAssignsIdCreatedAtAndActive() {
        Anime created = service.create("Naruto Shippuden", AnimeSeries.NARUTO, 500, 200);

        assertNotNull(created.id());
        assertEquals(Instant.parse("2026-05-03T10:00:00Z"), created.createdAt());
        assertTrue(created.active());
        assertEquals("Naruto Shippuden", created.name());
    }

    @Test
    void deleteFlipsActiveFalse() {
        Anime created = service.create("DBZ", AnimeSeries.DRAGON_BALL_Z, 291, 50);

        service.delete(created.id());

        Anime stored = repo.findById(created.id()).orElseThrow();
        assertFalse(stored.active());
    }

    @Test
    void getActiveByIdHidesInactive() {
        Anime created = service.create("DB", AnimeSeries.DRAGON_BALL, 153, 40);
        service.delete(created.id());

        assertThrows(AnimeNotFoundException.class, () -> service.getActiveById(created.id()));
    }

    @Test
    void listActiveFiltersInactiveAndSeries() {
        Anime naruto = service.create("Naruto", AnimeSeries.NARUTO, 220, 100);
        service.create("One Piece", AnimeSeries.ONE_PIECE, 1100, 500);
        Anime dbz = service.create("DBZ", AnimeSeries.DRAGON_BALL_Z, 291, 50);
        service.delete(dbz.id());

        List<Anime> all = service.listActive(Optional.empty());
        assertEquals(2, all.size());

        List<Anime> onlyNaruto = service.listActive(Optional.of(AnimeSeries.NARUTO));
        assertEquals(1, onlyNaruto.size());
        assertEquals(naruto.id(), onlyNaruto.get(0).id());
    }

    @Test
    void updateOnInactiveThrows() {
        Anime created = service.create("DB", AnimeSeries.DRAGON_BALL, 153, 40);
        service.delete(created.id());

        assertThrows(AnimeNotFoundException.class,
                () -> service.update(created.id(), "x", AnimeSeries.DRAGON_BALL, 1, 1));
    }

    @Test
    void updateUnknownIdThrows() {
        assertThrows(AnimeNotFoundException.class,
                () -> service.update(UUID.randomUUID(), "x", AnimeSeries.DRAGON_BALL, 1, 1));
    }
}
