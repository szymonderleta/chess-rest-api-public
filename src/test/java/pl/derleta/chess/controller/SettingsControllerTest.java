package pl.derleta.chess.controller;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import pl.derleta.chess.controller.assembler.SettingsAssembler;
import pl.derleta.chess.domain.model.settings.Settings;
import pl.derleta.chess.domain.request.settings.SettingsRequest;
import pl.derleta.chess.domain.response.ErrorResponse;
import pl.derleta.chess.domain.response.settings.SettingsResponse;
import pl.derleta.chess.domain.types.ResponseErrorType;
import pl.derleta.chess.service.settings.SettingsProvider;
import pl.derleta.chess.service.settings.SettingsUpdater;
import pl.derleta.chess.service.token.TokenProvider;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SettingsControllerTest {

    @Mock
    TokenProvider tokenProvider;
    @Mock
    SettingsProvider provider;
    @Mock
    SettingsUpdater updater;
    @Mock
    SettingsAssembler assembler;

    @InjectMocks
    SettingsController controller;

    @Test
    void findByGameSaveId_invalidToken_returnsForbidden() {
        when(tokenProvider.isValid("invalid")).thenReturn(false);

        ResponseEntity<?> response = controller.findByGameSaveId("invalid", UUID.randomUUID());

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        verifyNoInteractions(provider, assembler);
    }

    @Test
    void findByGameSaveId_nullGameSaveId_returnsNotFoundWithError() {
        when(tokenProvider.isValid("valid")).thenReturn(true);

        ResponseEntity<?> response = controller.findByGameSaveId("valid", null);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).isInstanceOf(ErrorResponse.class);
        ErrorResponse error = (ErrorResponse) response.getBody();
        Assertions.assertNotNull(error);
        assertThat(error.error()).isEqualTo(ResponseErrorType.SETTING_KEYPASS_LIST_DOESNT_EXIST.getErrorCode());
    }

    @Test
    void findByGameSaveId_validTokenAndGameSaveId_returnsOkWithResponse() {
        String token = "valid";
        UUID gameSaveId = UUID.randomUUID();
        Settings settings = mock(Settings.class);
        SettingsResponse responseObj = mock(SettingsResponse.class);

        when(tokenProvider.isValid(token)).thenReturn(true);
        when(provider.findByGameSaveId(gameSaveId)).thenReturn(settings);
        when(assembler.toModel(settings)).thenReturn(responseObj);

        ResponseEntity<?> response = controller.findByGameSaveId(token, gameSaveId);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo(responseObj);
        verify(provider).findByGameSaveId(gameSaveId);
        verify(assembler).toModel(settings);
    }

    @Test
    void update_invalidToken_returnsForbidden() {
        when(tokenProvider.isValid("invalid")).thenReturn(false);

        ResponseEntity<?> response = controller.update("invalid", mock(SettingsRequest.class));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        verifyNoInteractions(updater, assembler);
    }

    @Test
    void update_validToken_returnsOkWithResponse() {
        String token = "valid";
        SettingsRequest request = mock(SettingsRequest.class);
        Settings settings = mock(Settings.class);
        SettingsResponse responseObj = mock(SettingsResponse.class);

        when(tokenProvider.isValid(token)).thenReturn(true);
        when(updater.update(request)).thenReturn(settings);
        when(assembler.toModel(settings)).thenReturn(responseObj);

        ResponseEntity<?> response = controller.update(token, request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo(responseObj);
        verify(updater).update(request);
        verify(assembler).toModel(settings);
    }

}
