package pl.derleta.chess.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.web.PagedResourcesAssembler;
import org.springframework.hateoas.MediaTypes;
import org.springframework.hateoas.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pl.derleta.chess.controller.assembler.GameAssembler;
import pl.derleta.chess.domain.model.game.Game;
import pl.derleta.chess.domain.response.ErrorResponse;
import pl.derleta.chess.domain.response.game.GameResponse;
import pl.derleta.chess.domain.types.ResponseErrorType;
import pl.derleta.chess.service.game.GameProvider;
import pl.derleta.chess.service.token.TokenProvider;

import java.sql.Date;
import java.time.LocalDateTime;
import java.util.UUID;


/**
 * The GameController class provides RESTful endpoints for managing games.
 * It includes methods to retrieve finished games, games by date range,
 * and utility methods for error handling and parameter validation.
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/game")
public final class GameController {

    private final TokenProvider tokenProvider;

    private final GameProvider provider;
    private final GameAssembler assembler;

    /**
     * Retrieves a paginated list of finished games for a given game save and player.
     *
     * @param accessToken             the access token provided as a cookie to authenticate the request
     * @param gameSaveId              the unique identifier of the game save
     * @param playerId                the unique identifier of the player
     * @param pageSize                the number of items per page (default is 10)
     * @param pageNumber              the page number to retrieve (default is 0)
     * @param pagedResourcesAssembler the assembler to convert the paginated result into a HATEOAS-compliant response
     * @return a `ResponseEntity` containing the paginated list of finished games
     * or an appropriate error response if the request is invalid
     */
    @GetMapping(value = "/finished", produces = MediaTypes.HAL_JSON_VALUE)
    public ResponseEntity<?> getFinishedGames(@CookieValue("accessToken") String accessToken,
                                              @RequestParam UUID gameSaveId,
                                              @RequestParam UUID playerId,
                                              @RequestParam(defaultValue = "10") Integer pageSize,
                                              @RequestParam(defaultValue = "0") Integer pageNumber,
                                              PagedResourcesAssembler<Game> pagedResourcesAssembler) {

        if (!tokenProvider.isValid(accessToken)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        if (isNotValidParameters(gameSaveId, playerId)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(createErrorResponseForGameHistory());
        }

        Page<Game> result = provider.findFinishedByGameSaveIdAndPlayerId(gameSaveId, playerId, pageNumber, pageSize);
        PagedModel<GameResponse> response = assembler.toPagedModel(result, pagedResourcesAssembler);
        return ResponseEntity.ok(response);
    }


    /**
     * Retrieves games by a specified date range for a given game save and player.
     *
     * @param accessToken the access token provided as a cookie to authenticate the request
     * @param gameSaveId  the unique identifier of the game save
     * @param playerId    the unique identifier of the player
     * @param startDate   the start date of the date ranges in the format "yyyy-MM-dd"
     * @param endDate     the end date of the date range in the format "yyyy-MM-dd"
     * @return a `ResponseEntity` containing the games within the specified date range
     * or an appropriate error response if the request is invalid
     */
    @GetMapping(value = "/by-date", produces = MediaTypes.HAL_JSON_VALUE)
    public ResponseEntity<?> getGamesByDate(@CookieValue("accessToken") String accessToken,
                                            @RequestParam UUID gameSaveId,
                                            @RequestParam UUID playerId,
                                            @RequestParam String startDate,
                                            @RequestParam String endDate) {
        if (!tokenProvider.isValid(accessToken)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        if (isNotValidParameters(gameSaveId, playerId)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(createErrorResponseForGamesByDateRange());
        }

        var start = Date.valueOf(startDate);
        var end = Date.valueOf(endDate);
        var result = provider.findByGameSaveIdAndPlayerIdAndDateBetween(gameSaveId, playerId, start, end);
        return ResponseEntity.ok(assembler.toModel(result));
    }

    /**
     * Checks if the provided parameters are invalid.
     *
     * @param gameSaveId the unique identifier of the game save
     * @param playerId   the unique identifier of the player
     * @return true if either `gameSaveId` or `playerId` is null, false otherwise
     */
    private boolean isNotValidParameters(UUID gameSaveId, UUID playerId) {
        return gameSaveId == null || playerId == null;
    }

    /**
     * Creates an error response for a missing game history.
     *
     * @return an {@link ErrorResponse} indicating that the game history does not exist
     */
    private ErrorResponse createErrorResponseForGameHistory() {
        return new ErrorResponse(
                ResponseErrorType.GAME_HISTORY_DOESNT_EXIST.getInfo(),
                ResponseErrorType.GAME_HISTORY_DOESNT_EXIST.getErrorCode(),
                LocalDateTime.now());
    }

    /**
     * Creates an error response for a missing game within a specified date range.
     *
     * @return an {@link ErrorResponse} indicating that no games exist for the given date range
     */
    private ErrorResponse createErrorResponseForGamesByDateRange() {
        return new ErrorResponse(
                ResponseErrorType.GAME_BY_DATE_RANGE_DOESNT_EXIST.getInfo(),
                ResponseErrorType.GAME_BY_DATE_RANGE_DOESNT_EXIST.getErrorCode(),
                LocalDateTime.now());
    }

}
