package pl.derleta.chess.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.MediaTypes;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pl.derleta.chess.controller.assembler.GameSaveSeasonAssembler;
import pl.derleta.chess.domain.model.game.save.GameSaveSeason;
import pl.derleta.chess.domain.response.game.save.GameSaveSeasonResponse;
import pl.derleta.chess.service.game.save.GameSaveSeasonProvider;
import pl.derleta.chess.service.token.TokenProvider;

import java.util.List;
import java.util.UUID;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;


/**
 * REST controller for managing game save seasons.
 * Provides an endpoint to retrieve the last ten seasons for a specific game save.
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/game/save/season")
public final class GameSaveSeasonController {

    private final TokenProvider tokenProvider;

    private final GameSaveSeasonProvider provider;
    private final GameSaveSeasonAssembler assembler;

    /**
     * Retrieves the last ten seasons for a specific game save.
     * Validates the access token before processing the request.
     *
     * @param accessToken the access token retrieved from the user's cookies; used to validate the user's session
     * @param gameSaveId  the unique identifier of the game save; used to fetch the seasons
     * @return a {@link ResponseEntity} containing the last ten seasons if the access token is valid,
     * or a FORBIDDEN status if the access token is invalid
     */
    @GetMapping(produces = MediaTypes.HAL_JSON_VALUE)
    public ResponseEntity<?> findLastTenByGameSaveId(@CookieValue("accessToken") String accessToken,
                                                     @RequestParam UUID gameSaveId) {
        if (!tokenProvider.isValid(accessToken)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        var list = provider.findLastTenByGameSaveId(gameSaveId);
        return createOkResponse(list);
    }

    /**
     * Creates an OK response containing the game save season data.
     *
     * @param items the list of game save seasons to include in the response
     * @return a {@link ResponseEntity} containing the game save season data wrapped in a {@link CollectionModel}
     */
    private ResponseEntity<CollectionModel<GameSaveSeasonResponse>> createOkResponse(
            List<GameSaveSeason> items) {
        List<GameSaveSeasonResponse> responses = items.stream()
                .map(assembler::toModel)
                .toList();

        CollectionModel<GameSaveSeasonResponse> collectionModel = CollectionModel.of(responses);
        collectionModel.add(linkTo(GameSaveSeasonController.class).withSelfRel());

        return ResponseEntity.ok(collectionModel);
    }

}
