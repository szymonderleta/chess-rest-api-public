package pl.derleta.chess.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.MediaTypes;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pl.derleta.chess.controller.assembler.SettingsKeypassAssembler;
import pl.derleta.chess.domain.model.settings.SettingsKeypass;
import pl.derleta.chess.domain.request.settings.SettingsKeypassRequest;
import pl.derleta.chess.domain.response.ErrorResponse;
import pl.derleta.chess.domain.response.settings.SettingsKeypassResponse;
import pl.derleta.chess.domain.types.ResponseErrorType;
import pl.derleta.chess.service.settings.SettingsKeypassProvider;
import pl.derleta.chess.service.settings.SettingsKeypassUpdater;
import pl.derleta.chess.service.token.TokenProvider;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static pl.derleta.chess.controller.utils.ControllerResponses.okOrNotFound;


/**
 * REST controller for managing settings keypass.
 * Provides endpoints to retrieve and update keypass settings for a specific game save.
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/settings/keypass")
public final class SettingsKeypassController {

    private final TokenProvider tokenProvider;

    private final SettingsKeypassProvider provider;
    private final SettingsKeypassUpdater updater;
    private final SettingsKeypassAssembler assembler;

    /**
     * Retrieves the list of keypass settings for a specific game save.
     * Validates the access token before processing the request.
     *
     * @param accessToken the access token retrieved from the user's cookies; used to validate the user's session
     * @param gameSaveId  the unique identifier of the game save; used to fetch the keypass settings
     * @return a {@link ResponseEntity} containing the list of keypass settings if the access token is valid,
     * or a FORBIDDEN status if the access token is invalid
     */
    @GetMapping(value = "/list", produces = MediaTypes.HAL_JSON_VALUE)
    public ResponseEntity<?> getList(@CookieValue("accessToken") String accessToken,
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
     * Saves or updates the list of keypass settings for a specific game save.
     * Validates the access token before processing the request.
     *
     * @param accessToken the access token retrieved from the user's cookies; used to validate the user's session
     * @param gameSaveId  the unique identifier of the game save; used to associate the keypass settings
     * @param keypassList the list of {@link SettingsKeypassRequest} objects containing the updated keypass settings data
     * @return a {@link ResponseEntity} containing the updated list of keypass settings if the access token is valid,
     * or a FORBIDDEN status if the access token is invalid
     */
    @PutMapping(value = "/list", produces = MediaTypes.HAL_JSON_VALUE)
    public ResponseEntity<?> saveOrUpdateList(@CookieValue("accessToken") String accessToken,
                                              @RequestParam UUID gameSaveId,
                                              @RequestBody List<SettingsKeypassRequest> keypassList) {
        if (!tokenProvider.isValid(accessToken)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        List<SettingsKeypass> updatedList = updater.saveOrUpdateList(gameSaveId, keypassList);
        CollectionModel<SettingsKeypassResponse> response = assembler.toModel(updatedList);
        return ResponseEntity.ok(response);
    }

}
