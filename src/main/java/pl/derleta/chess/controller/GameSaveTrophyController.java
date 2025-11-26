package pl.derleta.chess.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.MediaTypes;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pl.derleta.chess.controller.assembler.GameSaveTrophyAssembler;
import pl.derleta.chess.domain.response.ErrorResponse;
import pl.derleta.chess.domain.types.ResponseErrorType;
import pl.derleta.chess.service.game.save.GameSaveTrophyProvider;
import pl.derleta.chess.service.token.TokenProvider;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;


/**
 * REST controller for managing game save trophies.
 * Provides an endpoint to retrieve trophies associated with a specific game save.
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/game/save/trophy")
public final class GameSaveTrophyController {

    private final TokenProvider tokenProvider;

    private final GameSaveTrophyProvider provider;
    private final GameSaveTrophyAssembler assembler;

    /**
     * Retrieves trophies for a specific game save.
     * Validates the access token before processing the request.
     *
     * @param accessToken the access token retrieved from the user's cookies; used to validate the user's session
     * @param gameSaveId  the unique identifier of the game save; used to fetch the trophies
     * @return a {@link ResponseEntity} containing the trophies if the access token is valid,
     * or a FORBIDDEN status if the access token is invalid
     */
    @GetMapping(produces = MediaTypes.HAL_JSON_VALUE)
    public ResponseEntity<?> findByGameSave(@CookieValue("accessToken") String accessToken,
                                            @RequestParam UUID gameSaveId) {
        if (!tokenProvider.isValid(accessToken)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return findByGameSave(gameSaveId);
    }

    /**
     * Retrieves trophies for a specific game save.
     * Returns a NOT_FOUND status if the game save ID is null.
     *
     * @param gameSaveId the unique identifier of the game save; used to fetch the trophies
     * @return a {@link ResponseEntity} containing the trophies if the game save ID is valid,
     * or a NOT_FOUND status if the game save ID is null
     */
    private ResponseEntity<?> findByGameSave(UUID gameSaveId) {
        if (gameSaveId == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ErrorResponse(ResponseErrorType.GAME_SAVE_TROPHY_GROUP_DOESNT_EXIST.getInfo(),
                            ResponseErrorType.GAME_SAVE_TROPHY_GROUP_DOESNT_EXIST.getErrorCode(),
                            LocalDateTime.now()));
        }

        var items = provider.findByGameSaveId(gameSaveId);
        var responses = items.stream()
                .map(assembler::toModel)
                .toList();
        var collectionModel = CollectionModel.of(responses);
        collectionModel.add(linkTo(GameSaveTrophyController.class).withSelfRel());
        return ResponseEntity.ok(collectionModel);
    }

}
