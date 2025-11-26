package pl.derleta.chess.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.hateoas.MediaTypes;
import org.springframework.hateoas.PagedModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import pl.derleta.chess.controller.annotations.PublicRequest;
import pl.derleta.chess.controller.assembler.GameSaveRankingSeasonAssembler;
import pl.derleta.chess.domain.response.ErrorResponse;
import pl.derleta.chess.domain.types.ResponseErrorType;
import pl.derleta.chess.exceptions.InvalidPaginationParametersException;
import pl.derleta.chess.service.game.save.GameSaveRankingSeasonProvider;

import java.time.LocalDateTime;
import java.util.UUID;


/**
 * REST controller for managing seasonal rankings of game saves.
 * Provides an endpoint to retrieve paginated seasonal rankings for a specific game save and ranking ID.
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/game/save/ranking/season")
public final class GameSaveRankingSeasonController {

    private final GameSaveRankingSeasonProvider provider;
    private final GameSaveRankingSeasonAssembler assembler;

    /**
     * Retrieves a paginated list of seasonal rankings for a specific game save and ranking ID.
     * Handles invalid pagination parameters by returning a bad request response.
     *
     * @param gameSaveId the unique identifier of the game save; used to fetch the rankings
     * @param rankingId  the unique identifier of the ranking; used to fetch the rankings
     * @param pageSize   the number of items per page for pagination; defaults to 10
     * @param pageNumber the page number for pagination; defaults to 0
     * @return a {@link ResponseEntity} containing the paginated rankings if successful,
     * or a bad request response if pagination parameters are invalid
     */
    @PublicRequest
    @GetMapping(produces = MediaTypes.HAL_JSON_VALUE)
    public ResponseEntity<?> findByGameSaveIdAndRankingId(
            @RequestParam UUID gameSaveId,
            @RequestParam Integer rankingId,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(defaultValue = "0") Integer pageNumber) {

        try {
            var page = provider.findPageByGameSaveIdAndRankingId(gameSaveId, rankingId, pageNumber, pageSize);
            var response = page.map(assembler::toModel);
            return ResponseEntity.ok(createPagedModel(response));
        } catch (InvalidPaginationParametersException e) {
            return createBadRequestResponse();
        }
    }

    /**
     * Creates a bad request response with an error message.
     *
     * @return a {@link ResponseEntity} containing an error response with a BAD_REQUEST status
     */
    private ResponseEntity<ErrorResponse> createBadRequestResponse() {
        return ResponseEntity.badRequest().body(new ErrorResponse(
                ResponseErrorType.GAME_SAVE_RANKING_SEASON_DOESNT_EXIST.getInfo(),
                ResponseErrorType.GAME_SAVE_RANKING_SEASON_DOESNT_EXIST.getErrorCode(),
                LocalDateTime.now()));
    }

    /**
     * Creates a paginated model for the given page of data.
     *
     * @param page the paginated data to be converted into a model
     * @return a {@link PagedModel} containing the paginated data and metadata
     */
    private PagedModel<?> createPagedModel(Page<?> page) {
        return PagedModel.of(
                page.getContent(),
                new PagedModel.PageMetadata(
                        page.getSize(),
                        page.getNumber(),
                        page.getTotalElements(),
                        page.getTotalPages()
                )
        );
    }

}
