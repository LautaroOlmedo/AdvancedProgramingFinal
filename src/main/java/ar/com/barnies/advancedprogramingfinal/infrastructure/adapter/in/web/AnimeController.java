package ar.com.barnies.advancedprogramingfinal.infrastructure.adapter.in.web;

import ar.com.barnies.advancedprogramingfinal.application.port.in.CreateAnimeUseCase;
import ar.com.barnies.advancedprogramingfinal.application.port.in.DeleteAnimeUseCase;
import ar.com.barnies.advancedprogramingfinal.application.port.in.GetAnimeUseCase;
import ar.com.barnies.advancedprogramingfinal.application.port.in.UpdateAnimeUseCase;
import ar.com.barnies.advancedprogramingfinal.domain.model.Anime;
import ar.com.barnies.advancedprogramingfinal.domain.model.AnimeSeries;
import ar.com.barnies.advancedprogramingfinal.infrastructure.adapter.in.web.dto.AnimeRequest;
import ar.com.barnies.advancedprogramingfinal.infrastructure.adapter.in.web.dto.AnimeResponse;
import ar.com.barnies.advancedprogramingfinal.infrastructure.adapter.in.web.mapper.AnimeWebMapper;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/animes")
public class AnimeController {

    private final CreateAnimeUseCase createAnime;
    private final UpdateAnimeUseCase updateAnime;
    private final DeleteAnimeUseCase deleteAnime;
    private final GetAnimeUseCase getAnime;

    public AnimeController(CreateAnimeUseCase createAnime,
                           UpdateAnimeUseCase updateAnime,
                           DeleteAnimeUseCase deleteAnime,
                           GetAnimeUseCase getAnime) {
        this.createAnime = createAnime;
        this.updateAnime = updateAnime;
        this.deleteAnime = deleteAnime;
        this.getAnime = getAnime;
    }

    @GetMapping
    public List<AnimeResponse> list(@RequestParam(required = false) AnimeSeries series) {
        return getAnime.listActive(Optional.ofNullable(series)).stream()
                .map(AnimeWebMapper::toResponse)
                .toList();
    }

    @GetMapping("/{id}")
    public AnimeResponse getById(@PathVariable UUID id) {
        return AnimeWebMapper.toResponse(getAnime.getActiveById(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AnimeResponse> create(@Valid @RequestBody AnimeRequest request) {
        Anime created = createAnime.create(
                request.name(), request.series(), request.episodeCount(), request.characterCount());
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(AnimeWebMapper.toResponse(created));
    }

    @PutMapping("/{id}")
    public AnimeResponse update(@PathVariable UUID id, @Valid @RequestBody AnimeRequest request) {
        Anime updated = updateAnime.update(
                id, request.name(), request.series(), request.episodeCount(), request.characterCount());
        return AnimeWebMapper.toResponse(updated);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @org.springframework.web.bind.annotation.ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        deleteAnime.delete(id);
    }
}
