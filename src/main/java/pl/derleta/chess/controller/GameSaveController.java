package pl.derleta.chess.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.hateoas.MediaTypes;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pl.derleta.chess.controller.assembler.GameSaveAssembler;
import pl.derleta.chess.domain.request.game.save.GameSaveCreateDataRequest;
import pl.derleta.chess.domain.request.game.save.GameSaveRequest;
import pl.derleta.chess.domain.response.ErrorResponse;
import pl.derleta.chess.domain.response.Response;
import pl.derleta.chess.domain.types.ResponseErrorType;
import pl.derleta.chess.service.game.save.GameSaveProvider;
import pl.derleta.chess.service.game.save.GameSaveUpdater;
import pl.derleta.chess.service.token.TokenProvider;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * The GameSaveController provides REST endpoints for managing and accessing game save data.
 * It facilitates interaction with game save resources through an authenticated user's access token.
 * <p>
 * This controller supports the retrieval of the latest game save associated with a user while ensuring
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
@RequestMapping("/api/v1/game/save")
public final class GameSaveController {

    private final TokenProvider tokenProvider;

    private final GameSaveProvider provider;
    private final GameSaveUpdater updater;
    private final GameSaveAssembler assembler;

    /**
     * Retrieves the latest game save associated with the authenticated user, identified via the provided access token.
     * If the access token is invalid, a 403 Forbidden response is returned.
     *
     * @param accessToken the JWT access token extracted from the "accessToken" cookie, used for user authentication
     * @return a {@link ResponseEntity} containing the latest {@link Response} model for the game save
     * or a 403 Forbidden status if the access token is invalid
     */
    @GetMapping(value = "/latest", produces = MediaTypes.HAL_JSON_VALUE)
    public ResponseEntity<Response> getLatest(@CookieValue("accessToken") String accessToken) {
        if (!tokenProvider.isValid(accessToken)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return createSuccessResponseForGetLatest(accessToken);
    }

    /**
     * Constructs a successful response containing the latest game save for the user identified by the access token.
     * If no game save is found, a 404 Not Found response is returned.
     *
     * @param accessToken the JWT access token used to identify the user
     * @return a {@link ResponseEntity} containing the latest game save response or a 404 Not Found status
     */
    private ResponseEntity<Response> createSuccessResponseForGetLatest(String accessToken) {
        long userId = tokenProvider.getUserId(accessToken);
        var gameSave = provider.getLatest(userId);
        if (gameSave == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ErrorResponse(ResponseErrorType.GAME_SAVE_DOESNT_EXIST.getInfo(), ResponseErrorType.GAME_SAVE_DOESNT_EXIST.getErrorCode(), LocalDateTime.now()));
        }
        var response = assembler.toModel(gameSave);
        return ResponseEntity.ok(response);
    }

    /**
     * Retrieves a list of game saves associated with the user identified by the access token.
     * Validates the provided access token and fetches the game saves if authorized.
     * Returns an appropriate response based on the result.
     *
     * @param accessToken the access token from the user's cookie used to identify the user
     * @return a ResponseEntity with the list of game saves when found,
     * or an error response with the appropriate HTTP status when unauthorized or not found
     */
    @GetMapping(value = "/list", produces = MediaTypes.HAL_JSON_VALUE)
    public ResponseEntity<?> getList(@CookieValue("accessToken") String accessToken) {
        if (!tokenProvider.isValid(accessToken)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        long userId = tokenProvider.getUserId(accessToken);
        var gameSaves = provider.findAllByUserId(userId);
        if (gameSaves == null || gameSaves.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ErrorResponse(ResponseErrorType.GAME_SAVE_DOESNT_EXIST.getInfo(), ResponseErrorType.GAME_SAVE_DOESNT_EXIST.getErrorCode(), LocalDateTime.now()));
        }
        var response = gameSaves.stream()
                .map(assembler::toModel)
                .toList();
        return ResponseEntity.ok(response);
    }

    /**
     * Retrieves a specific game save identified by its unique ID, provided the user is authenticated via a valid access token.
     * If the access token is invalid, a 403 Forbidden response is returned.
     * If the specified game save is not found, a 404 Not Found response is returned.
     *
     * @param accessToken the JWT access token extracted from the "accessToken" cookie, used for user authentication
     * @param gameSaveId  the UUID of the game save to be retrieved
     * @return a {@link ResponseEntity} containing the game save data as a {@link Response} model,
     * or an error response in case of invalid access token or missing game save
     */
    @GetMapping(produces = MediaTypes.HAL_JSON_VALUE)
    public ResponseEntity<Response> findById(@CookieValue("accessToken") String accessToken, @RequestParam UUID gameSaveId) {
        if (!tokenProvider.isValid(accessToken)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        var gameSave = provider.getById(gameSaveId);
        if (gameSave == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ErrorResponse(ResponseErrorType.GAME_SAVE_DOESNT_EXIST.getInfo(), ResponseErrorType.GAME_SAVE_DOESNT_EXIST.getErrorCode(), LocalDateTime.now()));
        }
        var response = assembler.toModel(gameSave);
        return ResponseEntity.ok(response);
    }


    /**
     * Creates a new game save using the provided user data request and authenticates the user via the access token.
     * If the access token is invalid, a 403 Forbidden response is returned.
     * If the user data request is invalid, a 404 Not Found response with an error is returned.
     *
     * @param accessToken               the JWT access token extracted from the "accessToken" cookie, used for user authentication
     * @param gameSaveCreateDataRequest the user-provided data to create the game save, encapsulated in a {@link GameSaveCreateDataRequest} object
     * @return a {@link ResponseEntity} containing the created game save as a {@link Response} model
     * or an error response in case of invalid access token or user data
     */
    @PostMapping(value = "/create", produces = MediaTypes.HAL_JSON_VALUE)
    public ResponseEntity<Response> create(@CookieValue("accessToken") String accessToken,
                                           @RequestBody GameSaveCreateDataRequest gameSaveCreateDataRequest) {
        if (!tokenProvider.isValid(accessToken)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        if (isInvalidUserDataRequest(accessToken, gameSaveCreateDataRequest)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ErrorResponse(
                            ResponseErrorType.GAME_SAVE_CREATING_ERROR.getInfo(),
                            ResponseErrorType.GAME_SAVE_CREATING_ERROR.getErrorCode(),
                            LocalDateTime.now()));
        }
        var result = updater.create(gameSaveCreateDataRequest);
        var response = assembler.toModel(result);
        return ResponseEntity.ok(response);
    }

    /**
     * Validates whether the provided user data request is invalid.
     * A request is considered invalid if the `userDataRequest` is null
     * or if the `id` in the request does not match the user ID extracted
     * from the provided access token.
     *
     * @param accessToken               the JWT access token used to extract the user ID
     * @param gameSaveCreateDataRequest the user data request containing details to be validated
     * @return true if the user data request is invalid, false otherwise
     */
    private boolean isInvalidUserDataRequest(String accessToken, GameSaveCreateDataRequest gameSaveCreateDataRequest) {
        return gameSaveCreateDataRequest == null
                || gameSaveCreateDataRequest.getUserData() == null
                || tokenProvider.getUserId(accessToken) != gameSaveCreateDataRequest.getUserData().getId();
    }

    /**
     * Updates the name of a saved game.
     *
     * @param accessToken the access token provided by the client to validate authorization
     * @param gameSaveId  the unique identifier of the game save to update
     * @param name        the new name to assign to the game save
     * @return a ResponseEntity containing the updated game save information if successful,
     * a FORBIDDEN status if authentication fails, or a NOT_FOUND status if the game save does not exist
     */
    @PatchMapping(value = "/update-name", produces = MediaTypes.HAL_JSON_VALUE)
    public ResponseEntity<Response> updateName(@CookieValue("accessToken") String accessToken, @RequestParam UUID gameSaveId, @RequestParam String name) {
        if (!tokenProvider.isValid(accessToken)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        var result = updater.updateName(gameSaveId, name);
        if (result == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ErrorResponse(ResponseErrorType.GAME_SAVE_DOESNT_EXIST.getInfo(),
                            ResponseErrorType.GAME_SAVE_DOESNT_EXIST.getErrorCode(),
                            LocalDateTime.now()));
        }
        var response = assembler.toModel(result);
        return ResponseEntity.ok(response);
    }

    /**
     * Deletes a game save identified by the provided gameSaveId.
     * Validates the access token before performing the delete operation.
     *
     * @param accessToken the access token extracted from the Cookie header
     * @param gameSaveId  the UUID that identifies the game save to be deleted
     * @return ResponseEntity containing a Boolean indicating the success or failure of the delete operation
     */
    @DeleteMapping(value = "/delete", produces = MediaTypes.HAL_JSON_VALUE)
    public ResponseEntity<Boolean> delete(@CookieValue("accessToken") String accessToken, @RequestParam UUID gameSaveId) {
        if (!tokenProvider.isValid(accessToken)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        var result = updater.delete(gameSaveId);
        return ResponseEntity.ok(result);
    }

    /**
     * Handles the transition to the next step in the game based on the provided game state and request.
     *
     * @param accessToken the access token retrieved from cookies to authenticate the user
     * @param request     the request body containing information about the current game state and the next step
     * @return a {@link ResponseEntity} containing the response model of type {@link Response} if the step is successfully processed,
     * or a {@link ResponseEntity} with an appropriate HTTP status code if the access token is invalid
     */
    @PutMapping(value = "/next-step", produces = MediaTypes.HAL_JSON_VALUE)
    public ResponseEntity<Response> handleNextStep(@CookieValue("accessToken") String accessToken,
                                                   @RequestBody GameSaveRequest request) {
        if (!tokenProvider.isValid(accessToken)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        var result = updater.handleNextStep(request);
        var response = assembler.toModel(result);
        return ResponseEntity.ok(response);
    }

}
