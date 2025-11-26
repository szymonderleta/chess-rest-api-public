package pl.derleta.chess.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.hateoas.MediaTypes;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pl.derleta.chess.controller.assembler.SeasonPhaseGroupAssembler;
import pl.derleta.chess.domain.response.ErrorResponse;
import pl.derleta.chess.domain.types.ResponseErrorType;
import pl.derleta.chess.service.season.SeasonPhaseGroupProvider;
import pl.derleta.chess.service.token.TokenProvider;

import java.time.LocalDateTime;
import java.util.UUID;


/**
 * REST controller for managing season phase groups.
 * Provides an endpoint to retrieve a list of groups associated with a specific season phase.
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/season/phase/group")
public final class SeasonPhaseGroupController {

    private final TokenProvider tokenProvider;

    private final SeasonPhaseGroupProvider provider;
    private final SeasonPhaseGroupAssembler assembler;

    /**
     * Retrieves a list of groups for a specific season phase.
     * Validates the access token before processing the request.
     *
     * @param accessToken the access token retrieved from the user's cookies; used to validate the user's session
     * @param phaseId     the unique identifier of the season phase; used to fetch the groups
     * @return a {@link ResponseEntity} containing the list of groups if the access token is valid,
     * or a FORBIDDEN status if the access token is invalid
     */
    @GetMapping(value = "/list", produces = MediaTypes.HAL_JSON_VALUE)
    public ResponseEntity<?> findByPhaseId(@CookieValue("accessToken") String accessToken,
                                           @RequestParam UUID phaseId) {
        if (!tokenProvider.isValid(accessToken)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return createSuccessResponseForGetList(phaseId);
    }

    /**
     * Creates a success response containing the list of groups for the specified season phase.
     * Returns a NOT_FOUND status if the phase ID is null.
     *
     * @param phaseId the unique identifier of the season phase; used to fetch the groups
     * @return a {@link ResponseEntity} containing the list of groups if the phase ID is valid,
     * or a NOT_FOUND status if the phase ID is null
     */
    private ResponseEntity<?> createSuccessResponseForGetList(final UUID phaseId) {
        if (phaseId == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ErrorResponse(
                            ResponseErrorType.SEASON_PHASE_GROUPS_DOESNT_EXIST.getInfo(),
                            ResponseErrorType.SEASON_PHASE_GROUPS_DOESNT_EXIST.getErrorCode(),
                            LocalDateTime.now()));
        }
        var result = provider.findByPhaseId(phaseId);
        var response = assembler.toModel(result);
        return ResponseEntity.ok(response);
    }

}
