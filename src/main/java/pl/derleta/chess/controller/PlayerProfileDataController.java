package pl.derleta.chess.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.hateoas.MediaTypes;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pl.derleta.chess.controller.assembler.PlayerProfileDataAssembler;
import pl.derleta.chess.domain.response.ErrorResponse;
import pl.derleta.chess.domain.response.Response;
import pl.derleta.chess.domain.types.ResponseErrorType;
import pl.derleta.chess.service.profile.PlayerProfileDataProvider;
import pl.derleta.chess.service.token.TokenProvider;

import java.time.LocalDateTime;
import java.util.UUID;


/**
 * REST controller for managing player profile data.
 * Provides an endpoint to retrieve the latest profile data for a specific player, game save, and season.
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/profile")
public final class PlayerProfileDataController {

    private final TokenProvider tokenProvider;

    private final PlayerProfileDataProvider provider;
    private final PlayerProfileDataAssembler assembler;

    /**
     * Retrieves the latest player profile data for a specific game save, season, and player.
     * Validates the access token before processing the request.
     *
     * @param accessToken the access token retrieved from the user's cookies; used to validate the user's session
     * @param gameSaveId  the unique identifier of the game save; used to fetch the profile data
     * @param seasonId    the unique identifier of the season; used to fetch the profile data
     * @param playerId    the unique identifier of the player; used to fetch the profile data
     * @return a {@link ResponseEntity} containing the profile data if the access token is valid,
     * or a FORBIDDEN status if the access token is invalid
     */
    @GetMapping(value = "/data", produces = MediaTypes.HAL_JSON_VALUE)
    public ResponseEntity<Response> getLatest(@CookieValue("accessToken") String accessToken,
                                              @RequestParam UUID gameSaveId,
                                              @RequestParam UUID seasonId,
                                              @RequestParam UUID playerId) {
        if (!tokenProvider.isValid(accessToken)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return createSuccessResponse(gameSaveId, seasonId, playerId);
    }

    /**
     * Creates a success response containing the player profile data.
     * Returns a NOT_FOUND status if any of the required identifiers are null.
     *
     * @param gameSaveId the unique identifier of the game save; used to fetch the profile data
     * @param seasonId   the unique identifier of the season; used to fetch the profile data
     * @param playerId   the unique identifier of the player; used to fetch the profile data
     * @return a {@link ResponseEntity} containing the profile data if the identifiers are valid,
     * or a NOT_FOUND status if any identifier is null
     */
    private ResponseEntity<Response> createSuccessResponse(final UUID gameSaveId, final UUID seasonId, final UUID playerId) {
        var data = provider.findFinishedByGameSaveIdAndPlayerId(gameSaveId, seasonId, playerId);
        if (gameSaveId == null || playerId == null || seasonId == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ErrorResponse(ResponseErrorType.PLAYER_PROFILE_DATA_DOESNT_EXIST.getInfo(), ResponseErrorType.PLAYER_PROFILE_DATA_DOESNT_EXIST.getErrorCode(), LocalDateTime.now()));
        }
        var response = assembler.toModel(data);
        return ResponseEntity.ok(response);
    }

}
