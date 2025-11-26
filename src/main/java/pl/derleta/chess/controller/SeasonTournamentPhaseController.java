package pl.derleta.chess.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.hateoas.MediaTypes;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pl.derleta.chess.controller.assembler.SeasonTournamentPhaseAssembler;
import pl.derleta.chess.domain.response.ErrorResponse;
import pl.derleta.chess.domain.types.ResponseErrorType;
import pl.derleta.chess.service.season.SeasonTournamentPhaseProvider;
import pl.derleta.chess.service.token.TokenProvider;

import java.time.LocalDateTime;
import java.util.UUID;


/**
 * REST controller for managing tournament phases in a season.
 * Provides an endpoint to retrieve a list of phases associated with a specific tournament.
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/season/tournament/phase")
public final class SeasonTournamentPhaseController {

    private final TokenProvider tokenProvider;

    private final SeasonTournamentPhaseProvider provider;
    private final SeasonTournamentPhaseAssembler assembler;

    /**
     * Retrieves a list of phases for a specific tournament.
     * Validates the access token before processing the request.
     *
     * @param accessToken  the access token retrieved from the user's cookies; used to validate the user's session
     * @param tournamentId the unique identifier of the tournament; used to fetch the phases
     * @return a {@link ResponseEntity} containing the list of phases if the access token is valid,
     * or a FORBIDDEN status if the access token is invalid
     */
    @GetMapping(value = "/list", produces = MediaTypes.HAL_JSON_VALUE)
    public ResponseEntity<?> findByTournamentId(@CookieValue("accessToken") String accessToken,
                                                @RequestParam UUID tournamentId) {
        if (!tokenProvider.isValid(accessToken)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return createSuccessResponseForGetList(tournamentId);
    }

    /**
     * Creates a success response containing the list of phases for the specified tournament.
     * Returns a NOT_FOUND status if the tournament ID is null.
     *
     * @param tournamentId the unique identifier of the tournament; used to fetch the phases
     * @return a {@link ResponseEntity} containing the list of phases if the tournament ID is valid,
     * or a NOT_FOUND status if the tournament ID is null
     */
    private ResponseEntity<?> createSuccessResponseForGetList(final UUID tournamentId) {
        if (tournamentId == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ErrorResponse(
                            ResponseErrorType.SEASON_TOURNAMENT_PHASES_DOESNT_EXIST.getInfo(),
                            ResponseErrorType.SEASON_TOURNAMENT_PHASES_DOESNT_EXIST.getErrorCode(),
                            LocalDateTime.now()));
        }
        var result = provider.findByTournamentId(tournamentId);
        var response = assembler.toModel(result);
        return ResponseEntity.ok(response);
    }

}
