package pl.derleta.chess.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.hateoas.MediaTypes;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pl.derleta.chess.controller.annotations.PublicRequest;
import pl.derleta.chess.controller.assembler.AchievementTypeAssembler;
import pl.derleta.chess.domain.response.reference.AchievementTypeResponse;
import pl.derleta.chess.service.reference.AchievementTypeProvider;

import java.util.Collection;

/**
 * A REST controller responsible for handling API endpoints related to achievement types.
 * Provides functionality to retrieve all available achievement types in a HATEOAS-compliant response format.
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/achievement/types")
public final class AchievementTypeController {

    private final AchievementTypeProvider provider;
    private final AchievementTypeAssembler modelAssembler;

    /**
     * Retrieves all achievement types as a collection of responses.
     * The response model is HATEOAS-compliant and includes the appropriate media type headers.
     *
     * @return a {@link ResponseEntity} containing a collection of {@link AchievementTypeResponse} objects
     * and an HTTP 200 (OK) status
     */
    @PublicRequest
    @GetMapping(produces = MediaTypes.HAL_JSON_VALUE)
    public ResponseEntity<Collection<AchievementTypeResponse>> getAll() {
        var responses = modelAssembler.toCollectionModel(
                provider.getAll()
        );
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaTypes.HAL_JSON);
        return new ResponseEntity<>(responses.getContent(), headers, HttpStatus.OK);
    }

}
