package pl.derleta.chess.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.hateoas.MediaTypes;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pl.derleta.chess.controller.assembler.SeasonGroupPlayerAssembler;
import pl.derleta.chess.domain.response.ErrorResponse;
import pl.derleta.chess.domain.types.ResponseErrorType;
import pl.derleta.chess.service.season.SeasonGroupPlayerProvider;
import pl.derleta.chess.service.token.TokenProvider;

import java.time.LocalDateTime;
import java.util.UUID;


/**
 * REST controller for managing players in a season group.
 * Provides an endpoint to retrieve a list of players associated with a specific season group.
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/season/group/player")
public final class SeasonGroupPlayerController {

    private final TokenProvider tokenProvider;

    private final SeasonGroupPlayerProvider provider;
    private final SeasonGroupPlayerAssembler assembler;

    /**
     * Retrieves a list of players for a specific season group.
     * Validates the access token before processing the request.
     *
     * @param accessToken the access token retrieved from the user's cookies; used to validate the user's session
     * @param groupId     the unique identifier of the season group; used to fetch the players
     * @return a {@link ResponseEntity} containing the list of players if the access token is valid,
     * or a FORBIDDEN status if the access token is invalid
     */
    @GetMapping(value = "/list", produces = MediaTypes.HAL_JSON_VALUE)
    public ResponseEntity<?> findByGroupId(@CookieValue("accessToken") String accessToken,
                                           @RequestParam UUID groupId) {
        if (!tokenProvider.isValid(accessToken)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return createSuccessResponseForGetList(groupId);
    }

    /**
     * Creates a success response containing the list of players for the specified season group.
     * Returns a NOT_FOUND status if the group ID is null.
     *
     * @param groupId the unique identifier of the season group; used to fetch the players
     * @return a {@link ResponseEntity} containing the list of players if the group ID is valid,
     * or a NOT_FOUND status if the group ID is null
     */
    private ResponseEntity<?> createSuccessResponseForGetList(final UUID groupId) {
        if (groupId == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ErrorResponse(
                            ResponseErrorType.SEASON_GROUP_PLAYERS_DOESNT_EXIST.getInfo(),
                            ResponseErrorType.SEASON_GROUP_PLAYERS_DOESNT_EXIST.getErrorCode(),
                            LocalDateTime.now()));
        }
        var result = provider.findByGroupId(groupId);
        var response = assembler.toModel(result);
        return ResponseEntity.ok(response);
    }

}
