package pl.derleta.chess.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.hateoas.MediaTypes;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pl.derleta.chess.controller.assembler.SettingsAssembler;
import pl.derleta.chess.domain.request.settings.SettingsRequest;
import pl.derleta.chess.domain.response.ErrorResponse;
import pl.derleta.chess.domain.response.settings.SettingsResponse;
import pl.derleta.chess.domain.types.ResponseErrorType;
import pl.derleta.chess.service.settings.SettingsProvider;
import pl.derleta.chess.service.settings.SettingsUpdater;
import pl.derleta.chess.service.token.TokenProvider;

import java.time.LocalDateTime;
import java.util.UUID;

import static pl.derleta.chess.controller.utils.ControllerResponses.okOrNotFound;


/**
 * REST controller for managing application settings.
 * Provides endpoints to retrieve and update settings for a specific game save.
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/settings")
public final class SettingsController {

    private final TokenProvider tokenProvider;

    private final SettingsProvider provider;
    private final SettingsUpdater updater;
    private final SettingsAssembler assembler;

    /**
     * Retrieves settings for a specific game save.
     * Validates the access token before processing the request.
     *
     * @param accessToken the access token retrieved from the user's cookies; used to validate the user's session
     * @param gameSaveId  the unique identifier of the game save; used to fetch the settings
     * @return a {@link ResponseEntity} containing the settings if the access token is valid,
     * or a FORBIDDEN status if the access token is invalid
     */
    @GetMapping(produces = MediaTypes.HAL_JSON_VALUE)
    public ResponseEntity<?> findByGameSaveId(@CookieValue("accessToken") String accessToken,
                                              @RequestParam UUID gameSaveId) {
        if (!tokenProvider.isValid(accessToken)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return okOrNotFound(
                gameSaveId,
                provider::findByGameSaveId,
                assembler::toModel,
                () -> new ErrorResponse(
                        ResponseErrorType.SETTING_KEYPASS_LIST_DOESNT_EXIST.getInfo(),
                        ResponseErrorType.SETTING_KEYPASS_LIST_DOESNT_EXIST.getErrorCode(),
                        LocalDateTime.now())
        );
    }

    /**
     * Updates the settings based on the provided request.
     * Validates the access token before processing the request.
     *
     * @param accessToken the access token retrieved from the user's cookies; used to validate the user's session
     * @param request     the {@link SettingsRequest} object containing the updated settings data
     * @return a {@link ResponseEntity} containing the updated settings if the access token is valid,
     * or a FORBIDDEN status if the access token is invalid
     */
    @PutMapping(value = "/update", produces = MediaTypes.HAL_JSON_VALUE)
    public ResponseEntity<?> update(@CookieValue("accessToken") String accessToken,
                                    @RequestBody SettingsRequest request) {
        if (!tokenProvider.isValid(accessToken)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        var result = updater.update(request);
        SettingsResponse response = assembler.toModel(result);
        return ResponseEntity.ok(response);
    }

}
