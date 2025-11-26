package pl.derleta.chess.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.MediaTypes;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pl.derleta.chess.controller.assembler.GameSaveAwardAssembler;
import pl.derleta.chess.domain.response.ErrorResponse;
import pl.derleta.chess.domain.types.ResponseErrorType;
import pl.derleta.chess.service.game.save.GameSaveAwardProvider;
import pl.derleta.chess.service.token.TokenProvider;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;


/**
 * The GameSaveAwardController class provides RESTful endpoints for managing game save awards.
 * It includes methods to retrieve awards by game save ID and season ID, and utility methods for error handling.
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/game/save/award")
public final class GameSaveAwardController {

    private final TokenProvider tokenProvider;
    private final GameSaveAwardProvider provider;
    private final GameSaveAwardAssembler assembler;

    /**
     * Retrieves game save awards for a specific game save and season.
     * Validates the provided access token before processing the request.
     *
     * @param accessToken the JWT token extracted from the "accessToken" cookie; used to validate the user's session
     * @param gameSaveId  the unique identifier of the game save; used to fetch the awards
     * @param seasonId    the unique identifier of the season; used to fetch the awards
     * @return a {@link ResponseEntity} containing the awards if the access token is valid,
     * or an HTTP status of FORBIDDEN if the access token is invalid
     */
    @GetMapping(produces = MediaTypes.HAL_JSON_VALUE)
    public ResponseEntity<?> findByGameSaveIdAndSeasonId(@CookieValue("accessToken") String accessToken,
                                                         @RequestParam UUID gameSaveId,
                                                         @RequestParam UUID seasonId) {
        if (!tokenProvider.isValid(accessToken)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return findByGameSaveIdAndSeasonId(gameSaveId, seasonId);
    }

    /**
     * Retrieves game save awards for a specific game save and season.
     * Validates the input parameters before processing the request.
     *
     * @param gameSaveId the unique identifier of the game save; must not be null
     * @param seasonId   the unique identifier of the season; must not be null
     * @return a {@link ResponseEntity} containing the awards if the input is valid,
     * otherwise a {@link ResponseEntity} containing an error message with a NOT_FOUND status
     */
    private ResponseEntity<?> findByGameSaveIdAndSeasonId(UUID gameSaveId, UUID seasonId) {
        if (gameSaveId == null || seasonId == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ErrorResponse(ResponseErrorType.GAME_SAVE_AWARD_GROUP_DOESNT_EXIST.getInfo(),
                            ResponseErrorType.GAME_SAVE_AWARD_GROUP_DOESNT_EXIST.getErrorCode(),
                            LocalDateTime.now()));
        }

        var awards = provider.findByGameSaveIdAndSeasonId(gameSaveId, seasonId);
        var responses = awards.stream()
                .map(assembler::toModel)
                .toList();
        var collectionModel = CollectionModel.of(responses);
        collectionModel.add(linkTo(GameSaveAwardController.class).withSelfRel());
        return ResponseEntity.ok(collectionModel);
    }

}
