package pl.derleta.chess.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.hateoas.MediaTypes;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pl.derleta.chess.controller.assembler.SeasonTournamentAssembler;
import pl.derleta.chess.domain.response.ErrorResponse;
import pl.derleta.chess.domain.types.ResponseErrorType;
import pl.derleta.chess.service.season.SeasonTournamentProvider;
import pl.derleta.chess.service.token.TokenProvider;

import java.time.LocalDateTime;
import java.util.UUID;


/**
 * REST controller for managing season tournaments.
 * Provides an endpoint to retrieve a list of tournaments associated with a specific season.
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/season/tournament")
public final class SeasonTournamentController {

    private final TokenProvider tokenProvider;

    private final SeasonTournamentProvider provider;
    private final SeasonTournamentAssembler assembler;

    /**
     * Retrieves a list of tournaments for a specific season.
     * Validates the access token before processing the request.
     *
     * @param accessToken the access token retrieved from the user's cookies; used to validate the user's session
     * @param seasonId    the unique identifier of the season; used to fetch the tournaments
     * @return a {@link ResponseEntity} containing the list of tournaments if the access token is valid,
     * or a FORBIDDEN status if the access token is invalid
     */
    @GetMapping(value = "/list", produces = MediaTypes.HAL_JSON_VALUE)
    public ResponseEntity<?> findBySeasonId(@CookieValue("accessToken") String accessToken,
                                            @RequestParam UUID seasonId) {
        if (!tokenProvider.isValid(accessToken)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return createSuccessResponseForGetList(seasonId);
    }

    /**
     * Creates a success response containing the list of tournaments for the specified season.
     * Returns a NOT_FOUND status if the season ID is null.
     *
     * @param seasonId the unique identifier of the season; used to fetch the tournaments
     * @return a {@link ResponseEntity} containing the list of tournaments if the season ID is valid,
     * or a NOT_FOUND status if the season ID is null
     */
    private ResponseEntity<?> createSuccessResponseForGetList(final UUID seasonId) {
        if (seasonId == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ErrorResponse(
                            ResponseErrorType.SEASON_TOURNAMENTS_DOESNT_EXIST.getInfo(),
                            ResponseErrorType.SEASON_TOURNAMENTS_DOESNT_EXIST.getErrorCode(),
                            LocalDateTime.now()));
        }
        var result = provider.findBySeasonId(seasonId);
        var response = assembler.toModel(result);
        return ResponseEntity.ok(response);
    }

}
