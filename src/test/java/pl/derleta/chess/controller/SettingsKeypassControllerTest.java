package pl.derleta.chess.controller;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.hateoas.CollectionModel;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import pl.derleta.chess.controller.assembler.SettingsKeypassAssembler;
import pl.derleta.chess.domain.model.settings.SettingsKeypass;
import pl.derleta.chess.domain.request.settings.SettingsKeypassRequest;
import pl.derleta.chess.domain.response.ErrorResponse;
import pl.derleta.chess.domain.response.settings.SettingsKeypassResponse;
import pl.derleta.chess.domain.types.ResponseErrorType;
import pl.derleta.chess.service.settings.SettingsKeypassProvider;
import pl.derleta.chess.service.settings.SettingsKeypassUpdater;
import pl.derleta.chess.service.token.TokenProvider;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SettingsKeypassControllerTest {

    @Mock
    private TokenProvider tokenProvider;

    @Mock
    private SettingsKeypassAssembler assembler;

    @Mock
    private SettingsKeypassProvider provider;

    @Mock
    private SettingsKeypassUpdater updater;

    @InjectMocks
    private SettingsKeypassController controller;

    @Test
    void getList_invalidToken_shouldReturnForbidden() {
        // Arrange
        String token = "invalid";
        UUID gameSaveId = UUID.randomUUID();
        when(tokenProvider.isValid(token)).thenReturn(false);

        // Act
        ResponseEntity<?> response = controller.getList(token, gameSaveId);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatusCode.valueOf(403));
        verifyNoInteractions(provider, assembler);
    }

    @Test
    void getList_nullGameSaveId_shouldReturnNotFound() {
        // Arrange
        String token = "valid";
        when(tokenProvider.isValid(token)).thenReturn(true);

        // Act
        ResponseEntity<?> response = controller.getList(token, null);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatusCode.valueOf(404));
        assertThat(response.getBody()).isInstanceOf(ErrorResponse.class);
        ErrorResponse error = (ErrorResponse) response.getBody();
        Assertions.assertNotNull(error);
        assertThat(error.error()).isEqualTo(ResponseErrorType.SETTING_KEYPASS_LIST_DOESNT_EXIST.getErrorCode());
    }

    @Test
    void getList_validTokenAndGameSaveId_shouldReturnOkWithResponse() {
        // Arrange
        String token = "valid";
        UUID gameSaveId = UUID.randomUUID();
        List<SettingsKeypass> domainList = List.of(mock(SettingsKeypass.class));
        CollectionModel<SettingsKeypassResponse> collectionModel = CollectionModel.empty();
        when(tokenProvider.isValid(token)).thenReturn(true);
        when(provider.findByGameSaveId(gameSaveId)).thenReturn(domainList);
        when(assembler.toModel(domainList)).thenReturn(collectionModel);

        // Act
        ResponseEntity<?> response = controller.getList(token, gameSaveId);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatusCode.valueOf(200));
        assertThat(response.getBody()).isEqualTo(collectionModel);
        verify(provider).findByGameSaveId(gameSaveId);
        verify(assembler).toModel(domainList);
    }

    @Test
    void saveOrUpdateList_invalidToken_shouldReturnForbidden() {
        // Arrange
        String token = "invalid";
        UUID gameSaveId = UUID.randomUUID();
        List<SettingsKeypassRequest> requestList = List.of();
        when(tokenProvider.isValid(token)).thenReturn(false);

        // Act
        ResponseEntity<?> response = controller.saveOrUpdateList(token, gameSaveId, requestList);

        // Assert
        assertThat(response.getStatusCode().value()).isEqualTo(403);
        verifyNoInteractions(updater, assembler);
    }

    @Test
    void saveOrUpdateList_validToken_shouldReturnOkWithResponse() {
        // Arrange
        String token = "valid";
        UUID gameSaveId = UUID.randomUUID();
        List<SettingsKeypassRequest> requestList = List.of(mock(SettingsKeypassRequest.class));
        List<SettingsKeypass> updatedList = List.of(mock(SettingsKeypass.class));
        CollectionModel<SettingsKeypassResponse> collectionModel = CollectionModel.empty();

        when(tokenProvider.isValid(token)).thenReturn(true);
        when(updater.saveOrUpdateList(gameSaveId, requestList)).thenReturn(updatedList);
        when(assembler.toModel(updatedList)).thenReturn(collectionModel);

        // Act
        ResponseEntity<?> response = controller.saveOrUpdateList(token, gameSaveId, requestList);

        // Assert
        assertThat(response.getStatusCode().value()).isEqualTo(200);
        assertThat(response.getBody()).isEqualTo(collectionModel);
        verify(updater).saveOrUpdateList(gameSaveId, requestList);
        verify(assembler).toModel(updatedList);
    }

}
