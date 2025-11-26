package pl.derleta.chess.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.hateoas.MediaTypes;
import org.springframework.hateoas.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pl.derleta.chess.controller.assembler.GameSaveHistoryAssembler;
import pl.derleta.chess.domain.model.game.save.GameSaveHistorySeason;
import pl.derleta.chess.domain.response.ErrorResponse;
import pl.derleta.chess.domain.response.game.save.GameSaveHistorySeasonResponse;
import pl.derleta.chess.domain.types.ResponseErrorType;
import pl.derleta.chess.service.game.save.GameSaveHistoryProvider;
import pl.derleta.chess.service.token.TokenProvider;

import java.time.LocalDateTime;
import java.util.UUID;


/**
 * REST controller for managing game save history.
 * Provides endpoints to retrieve historical data related to game saves.
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/game/save/history")
public final class GameSaveHistoryController {

    private final TokenProvider tokenProvider;
    private final GameSaveHistoryProvider historyProvider;
    private final GameSaveHistoryAssembler assembler;

    /**
     * Retrieves a paginated list of game save history seasons for a specific game save and player.
     * Validates the provided access token before processing the request.
     *
     * @param accessToken the JWT token extracted from the "accessToken" cookie; used to validate the user's session
     * @param gameSaveId  the unique identifier of the game save; used to fetch the history
     * @param playerId    the unique identifier of the player; used to fetch the history
     * @param page        the page number for pagination; defaults to 0
     * @param size        the number of items per page for pagination; defaults to 10
     * @return a {@link ResponseEntity} containing the paginated history data if the access token is valid,
     * or an HTTP status of FORBIDDEN if the access token is invalid
     */
    @GetMapping(value = "/season", produces = MediaTypes.HAL_JSON_VALUE)
    public ResponseEntity<?> getHistorySeasons(
            @CookieValue("accessToken") String accessToken,
            @RequestParam UUID gameSaveId,
            @RequestParam UUID playerId,
            @RequestParam(defaultValue = "0") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {

        if (!tokenProvider.isValid(accessToken)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        Page<GameSaveHistorySeason> seasonHistory = historyProvider
                .getPageSeason(gameSaveId, playerId, page, size);

        return createHistoryResponse(seasonHistory);
    }

    /**
     * Creates a response entity for the game save history data.
     * If the provided page is empty, it returns a NOT_FOUND status with an error message.
     *
     * @param page the paginated data of game save history seasons
     * @return a {@link ResponseEntity} containing the paginated history data if available,
     * or an error response with a NOT_FOUND status if the page is empty
     */
    private ResponseEntity<?> createHistoryResponse(Page<GameSaveHistorySeason> page) {
        if (page.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ErrorResponse(
                            ResponseErrorType.GAME_SAVE_HISTORY_SEASON_DOESNT_EXIST.getInfo(),
                            ResponseErrorType.GAME_SAVE_HISTORY_SEASON_DOESNT_EXIST.getErrorCode(),
                            LocalDateTime.now()
                    ));
        }

        PagedModel<GameSaveHistorySeasonResponse> response = assembler
                .toPagedModel(page);

        return ResponseEntity.ok(response);
    }

}
