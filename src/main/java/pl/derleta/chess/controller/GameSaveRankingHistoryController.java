package pl.derleta.chess.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.MediaTypes;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pl.derleta.chess.controller.assembler.GameSaveRankingHistoryAssembler;
import pl.derleta.chess.domain.model.game.save.GameSaveRankingHistory;
import pl.derleta.chess.domain.response.ErrorResponse;
import pl.derleta.chess.domain.response.game.save.GameSaveRankingHistoryResponse;
import pl.derleta.chess.domain.types.ResponseErrorType;
import pl.derleta.chess.service.game.save.GameSaveRankingHistoryProvider;
import pl.derleta.chess.service.token.TokenProvider;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;


/**
 * REST controller for managing game save ranking history.
 * Provides endpoints to retrieve monthly and yearly ranking history for a specific game save.
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/game/save/ranking/history")
public final class GameSaveRankingHistoryController {

    private final TokenProvider tokenProvider;

    private final GameSaveRankingHistoryProvider provider;
    private final GameSaveRankingHistoryAssembler assembler;

    /**
     * Retrieves the monthly ranking history for a specific game save and user.
     * Validates the access token before processing the request.
     *
     * @param accessToken the access token retrieved from the user's cookies; used to validate the user's session
     * @param gameSaveId  the unique identifier of the game save; used to fetch the ranking history
     * @return a {@link ResponseEntity} containing the monthly ranking history if the access token is valid,
     * or a FORBIDDEN status if the access token is invalid
     */
    @GetMapping(value = "/monthly", produces = MediaTypes.HAL_JSON_VALUE)
    public ResponseEntity<?> findByGameSaveIdAndPlayerIdFromLastYear(@CookieValue("accessToken") String accessToken,
                                                                     @RequestParam UUID gameSaveId) {
        if (!tokenProvider.isValid(accessToken)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        final Long userId = tokenProvider.getUserId(accessToken);
        return findHistoryResponse(gameSaveId, userId, true);
    }

    /**
     * Retrieves the yearly ranking history for a specific game save and user.
     * Validates the access token before processing the request.
     *
     * @param accessToken the access token retrieved from the user's cookies; used to validate the user's session
     * @param gameSaveId  the unique identifier of the game save; used to fetch the ranking history
     * @return a {@link ResponseEntity} containing the yearly ranking history if the access token is valid,
     * or a FORBIDDEN status if the access token is invalid
     */
    @GetMapping(value = "/yearly", produces = MediaTypes.HAL_JSON_VALUE)
    public ResponseEntity<?> findByGameSaveIdAndPlayerIdFromLastTenYears(@CookieValue("accessToken") String accessToken,
                                                                         @RequestParam UUID gameSaveId) {
        if (!tokenProvider.isValid(accessToken)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        final Long userId = tokenProvider.getUserId(accessToken);
        return findHistoryResponse(gameSaveId, userId, false);
    }

    /**
     * Retrieves the ranking history for a specific game save and user based on the specified time range.
     *
     * @param gameSaveId the unique identifier of the game save; used to fetch the ranking history
     * @param userId     the unique identifier of the user; used to fetch the ranking history
     * @param isLastYear a flag indicating whether to fetch data from the last year (true) or the last ten years (false)
     * @return a {@link ResponseEntity} containing the ranking history if found,
     * or a NOT_FOUND status if the game save ID or user ID is null
     */
    private ResponseEntity<?> findHistoryResponse(UUID gameSaveId, Long userId, boolean isLastYear) {
        if (gameSaveId == null || userId == null) {
            return createNotFoundResponse();
        }

        List<GameSaveRankingHistory> rankingHistoryList = isLastYear
                ? provider.findByGameSaveIdAndSeasonIdFromLastYear(gameSaveId, userId)
                : provider.findByGameSaveIdAndSeasonIdFromLastTenYears(gameSaveId, userId);

        return createOkResponse(rankingHistoryList);
    }

    /**
     * Creates a NOT_FOUND response with an error message.
     *
     * @return a {@link ResponseEntity} containing an error response with a NOT_FOUND status
     */
    private ResponseEntity<ErrorResponse> createNotFoundResponse() {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ErrorResponse(
                        ResponseErrorType.GAME_SAVE_RANKING_HISTORY_DOESNT_EXIST.getInfo(),
                        ResponseErrorType.GAME_SAVE_RANKING_HISTORY_DOESNT_EXIST.getErrorCode(),
                        LocalDateTime.now()));
    }

    /**
     * Creates an OK response containing the ranking history data.
     *
     * @param awards the list of ranking history data to include in the response
     * @return a {@link ResponseEntity} containing the ranking history data wrapped in a {@link CollectionModel}
     */
    private ResponseEntity<CollectionModel<GameSaveRankingHistoryResponse>> createOkResponse(List<GameSaveRankingHistory> awards) {
        List<GameSaveRankingHistoryResponse> responses = awards.stream()
                .map(assembler::toModel)
                .toList();

        CollectionModel<GameSaveRankingHistoryResponse> collectionModel = CollectionModel.of(responses);
        collectionModel.add(linkTo(GameSaveRankingHistoryController.class).withSelfRel());

        return ResponseEntity.ok(collectionModel);
    }

}
