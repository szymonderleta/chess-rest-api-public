package pl.derleta.chess.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.MediaTypes;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pl.derleta.chess.controller.assembler.GameSaveAchievementAssembler;
import pl.derleta.chess.controller.assembler.VAchievementProgressAssembler;
import pl.derleta.chess.domain.response.ErrorResponse;
import pl.derleta.chess.domain.types.ResponseErrorType;
import pl.derleta.chess.service.game.save.GameSaveAchievementProvider;
import pl.derleta.chess.service.token.TokenProvider;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;

/**
 * The GameSaveController provides REST endpoints for managing and accessing game save data.
 * It facilitates interaction with game save resources through an authenticated user's access token.
 * <p>
 * This controller supports the retrieval of the latest game save associated with a user, while ensuring
 * authentication and authorization via a provided JWT access token.
 * <p>
 * Core Responsibilities:
 * - Exposes endpoints to fetch the latest game save data.
 * - Validates user access tokens for permission verification.
 * - Maps domain objects to HATEOAS-compliant response models for API consumption.
 * <p>
 * Dependencies:
 * - TokenProvider: Validates and extracts user information from the access token.
 * - GameSaveProvider: Fetches the game save data for a given user.
 * - GameSaveAssembler: Converts domain data into response models with hypermedia links.
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/game/save/achievement")
public final class GameSaveAchievementController {

    private final TokenProvider tokenProvider;

    private final GameSaveAchievementProvider provider;
    private final GameSaveAchievementAssembler assembler;
    private final VAchievementProgressAssembler progressAssembler;

    /**
     * Retrieves achievements associated with a specific game save and type, based on the provided access token,
     * game save ID, and type ID. Ensures the access token is valid before processing the request.
     *
     * @param accessToken the JWT token extracted from the "accessToken" cookie; used to validate the user's session
     * @param gameSaveId  the unique identifier of the game save; used to fetch related achievements
     * @param typeId      the type ID used to filter achievements for the specified game save
     * @return a {@link ResponseEntity} containing a HATEOAS-compliant collection of achievements if the access token
     * and parameters are valid, or an HTTP status of FORBIDDEN if the access token is invalid
     */
    @GetMapping(produces = MediaTypes.HAL_JSON_VALUE)
    public ResponseEntity<?> getAchievements(@CookieValue("accessToken") String accessToken,
                                             @RequestParam UUID gameSaveId,
                                             @RequestParam Integer typeId) {
        if (!tokenProvider.isValid(accessToken)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return createGetAchievementSuccessResponse(gameSaveId, typeId);
    }

    /**
     * Constructs a success response representing a collection of game save achievements based on the provided game save ID
     * and type ID. If the input parameters are null, it returns a response with a NOT_FOUND status and an appropriate error
     * message.
     *
     * @param gameSaveId the unique identifier of the game save; must not be null
     * @param typeId     the type ID of the achievements to filter by; must not be null
     * @return a ResponseEntity containing a HATEOAS-compliant collection of achievements if the inputs are valid,
     * otherwise a ResponseEntity containing an error message with a NOT_FOUND status
     */
    private ResponseEntity<?> createGetAchievementSuccessResponse(UUID gameSaveId, Integer typeId) {
        if (gameSaveId == null || typeId == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ErrorResponse(ResponseErrorType.GAME_SAVE_ACHIEVEMENT_GROUP_DOESNT_EXIST.getInfo(), ResponseErrorType.GAME_SAVE_ACHIEVEMENT_GROUP_DOESNT_EXIST.getErrorCode(), LocalDateTime.now()));
        }

        var achievements = provider.findByGameSaveIdAndTypeId(gameSaveId, typeId);
        var responses = achievements.stream()
                .map(assembler::toModel)
                .toList();
        var collectionModel = CollectionModel.of(responses);
        collectionModel.add(linkTo(GameSaveAchievementController.class).withSelfRel());
        return ResponseEntity.ok(collectionModel);
    }

    /**
     * Retrieves the achievement progress for a specific game save.
     * Validates the provided access token before processing the request.
     *
     * @param accessToken the JWT token extracted from the "accessToken" cookie; used to validate the user's session
     * @param gameSaveId  the unique identifier of the game save; used to fetch the achievement progress
     * @return a {@link ResponseEntity} containing the achievement progress if the access token is valid,
     * or an HTTP status of FORBIDDEN if the access token is invalid
     */
    @GetMapping(value = "/progress", produces = MediaTypes.HAL_JSON_VALUE)
    public ResponseEntity<?> getAchievementProgress(@CookieValue("accessToken") String accessToken,
                                                    @RequestParam UUID gameSaveId) {
        if (!tokenProvider.isValid(accessToken)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return createGetAchievementProgressSuccessResponse(gameSaveId);
    }

    /**
     * Constructs a success response representing the achievement progress for a specific game save.
     * If the game save ID is null, it returns a response with a NOT_FOUND status and an appropriate error message.
     *
     * @param gameSaveId the unique identifier of the game save; must not be null
     * @return a {@link ResponseEntity} containing the achievement progress if the input is valid,
     * otherwise a {@link ResponseEntity} containing an error message with a NOT_FOUND status
     */
    private ResponseEntity<?> createGetAchievementProgressSuccessResponse(UUID gameSaveId) {
        if (gameSaveId == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ErrorResponse(ResponseErrorType.GAME_SAVE_DOESNT_EXIST.getInfo(), ResponseErrorType.GAME_SAVE_DOESNT_EXIST.getErrorCode(), LocalDateTime.now()));
        }

        var progress = provider.findProgressByGameSaveId(gameSaveId);
        var response = progressAssembler.toModel(progress);
        return ResponseEntity.ok(response);
    }

}
