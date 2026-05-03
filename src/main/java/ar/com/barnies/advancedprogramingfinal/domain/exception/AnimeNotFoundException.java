package ar.com.barnies.advancedprogramingfinal.domain.exception;

import java.util.UUID;

public class AnimeNotFoundException extends RuntimeException {
    public AnimeNotFoundException(UUID id) {
        super("Anime not found: " + id);
    }
}
