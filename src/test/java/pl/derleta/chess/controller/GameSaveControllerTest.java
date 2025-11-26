package pl.derleta.chess.controller;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import pl.derleta.chess.controller.assembler.GameSaveAssembler;
import pl.derleta.chess.domain.model.game.save.GameSave;
import pl.derleta.chess.domain.request.game.save.GameSaveCreateDataRequest;
import pl.derleta.chess.domain.request.game.save.GameSaveRequest;
import pl.derleta.chess.domain.request.game.save.UserDataRequest;
import pl.derleta.chess.domain.response.ErrorResponse;
import pl.derleta.chess.domain.response.Response;
import pl.derleta.chess.domain.response.game.save.GameSaveResponse;
import pl.derleta.chess.domain.types.ResponseErrorType;
import pl.derleta.chess.service.game.save.GameSaveProvider;
import pl.derleta.chess.service.game.save.GameSaveUpdater;
import pl.derleta.chess.service.token.TokenProvider;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GameSaveControllerTest {

    @Mock
    private TokenProvider tokenProvider;

    @Mock
    private GameSaveProvider provider;

    @Mock
    private GameSaveUpdater updater;

    @Mock
    private GameSaveAssembler assembler;

    @InjectMocks
    private GameSaveController controller;

    private static final String VALID_TOKEN = "valid_token";
    private static final String INVALID_TOKEN = "invalid_token";
    private static final long USER_ID = 123L;

    @Test
    void getLatest_invalidToken_returnsForbidden() {
        // Arrange
        when(tokenProvider.isValid(INVALID_TOKEN)).thenReturn(false);

        // Act
        ResponseEntity<Response> response = controller.getLatest(INVALID_TOKEN);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        assertThat(response.getBody()).isNull();
        verify(tokenProvider, never()).getUserId(any());
        verify(provider, never()).getLatest(anyLong());
        verify(assembler, never()).toModel(any());
    }

    @Test
    void getLatest_validToken_returnsGameSave() {
        // Arrange
        GameSave gameSave = new GameSave(UUID.randomUUID(), "Test Save", UUID.randomUUID(), USER_ID, null, null, 2025, 1, null, 0.20f, null, null);
        GameSaveResponse gameSaveResponse = new GameSaveResponse();

        when(tokenProvider.isValid(VALID_TOKEN)).thenReturn(true);
        when(tokenProvider.getUserId(VALID_TOKEN)).thenReturn(USER_ID);
        when(provider.getLatest(USER_ID)).thenReturn(gameSave);
        when(assembler.toModel(gameSave)).thenReturn(gameSaveResponse);

        // Act
        ResponseEntity<Response> response = controller.getLatest(VALID_TOKEN);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo(gameSaveResponse);
        verify(tokenProvider).getUserId(VALID_TOKEN);
        verify(provider).getLatest(USER_ID);
        verify(assembler).toModel(gameSave);
    }

    @Test
    void getLatest_whenNoGameSaveExists_returnsNotFoundWithErrorResponse() {
        // Arrange
        when(tokenProvider.isValid(VALID_TOKEN)).thenReturn(true);
        when(tokenProvider.getUserId(VALID_TOKEN)).thenReturn(USER_ID);
        when(provider.getLatest(USER_ID)).thenReturn(null);

        // Act
        ResponseEntity<Response> response = controller.getLatest(VALID_TOKEN);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody())
                .isInstanceOf(ErrorResponse.class)
                .satisfies(errorResponse -> {
                    ErrorResponse error = (ErrorResponse) errorResponse;
                    assertThat(error.message()).isEqualTo(ResponseErrorType.GAME_SAVE_DOESNT_EXIST.getInfo());
                    assertThat(error.error()).isEqualTo(ResponseErrorType.GAME_SAVE_DOESNT_EXIST.getErrorCode());
                    assertThat(error.timestamp()).isNotNull();
                });

        // Verify
        verify(tokenProvider).isValid(VALID_TOKEN);
        verify(tokenProvider).getUserId(VALID_TOKEN);
        verify(provider).getLatest(USER_ID);
        verifyNoInteractions(assembler);
    }

    @Test
    void create_invalidToken_returnsForbidden() {
        // Arrange
        when(tokenProvider.isValid(INVALID_TOKEN)).thenReturn(false);

        // Act
        ResponseEntity<Response> response = controller.create(INVALID_TOKEN, GameSaveCreateDataRequest.builder().build());

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        assertThat(response.getBody()).isNull();
        verify(tokenProvider).isValid(INVALID_TOKEN);
        verifyNoMoreInteractions(tokenProvider, updater, assembler);
    }

    @Test
    void create_nullUserDataRequest_returnsNotFoundWithError() {
        // Arrange
        when(tokenProvider.isValid(VALID_TOKEN)).thenReturn(true);

        // Act
        ResponseEntity<Response> response = controller.create(VALID_TOKEN, null);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).isInstanceOf(ErrorResponse.class);
        ErrorResponse error = (ErrorResponse) response.getBody();
        Assertions.assertNotNull(error);
        assertThat(error.message()).isEqualTo(ResponseErrorType.GAME_SAVE_CREATING_ERROR.getInfo());
        assertThat(error.error()).isEqualTo(ResponseErrorType.GAME_SAVE_CREATING_ERROR.getErrorCode());
        verify(tokenProvider).isValid(VALID_TOKEN);
        verify(tokenProvider, never()).getUserId(any());
        verifyNoInteractions(updater, assembler);
    }

    @Test
    void create_userIdMismatch_returnsNotFoundWithError() {
        // Arrange
        GameSaveCreateDataRequest request = mock(GameSaveCreateDataRequest.class);
        UserDataRequest userData = mock(UserDataRequest.class);
        when(request.getUserData()).thenAnswer(_ -> userData);
        when(userData.getId()).thenReturn(USER_ID + 1);
        when(tokenProvider.isValid(VALID_TOKEN)).thenReturn(true);
        when(tokenProvider.getUserId(VALID_TOKEN)).thenReturn(USER_ID);

        // Act
        ResponseEntity<Response> response = controller.create(VALID_TOKEN, request);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).isInstanceOf(ErrorResponse.class);
        verify(tokenProvider).isValid(VALID_TOKEN);
        verify(tokenProvider).getUserId(VALID_TOKEN);
        verify(request, atLeastOnce()).getUserData();
        verify(userData, atLeastOnce()).getId();
        verifyNoInteractions(updater, assembler);
    }

    @Test
    void create_validRequest_returnsOkWithResponse() {
        // Arrange
        GameSaveCreateDataRequest request = mock(GameSaveCreateDataRequest.class);
        UserDataRequest userData = mock(UserDataRequest.class);
        when(request.getUserData()).thenAnswer(_ -> userData);
        when(userData.getId()).thenReturn(USER_ID);

        GameSave gameSave = mock(GameSave.class);
        GameSaveResponse gameSaveResponse = mock(GameSaveResponse.class);

        when(tokenProvider.isValid(VALID_TOKEN)).thenReturn(true);
        when(tokenProvider.getUserId(VALID_TOKEN)).thenReturn(USER_ID);
        when(updater.create(request)).thenReturn(gameSave);
        when(assembler.toModel(gameSave)).thenReturn(gameSaveResponse);

        // Act
        ResponseEntity<Response> response = controller.create(VALID_TOKEN, request);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo(gameSaveResponse);
        verify(tokenProvider).isValid(VALID_TOKEN);
        verify(tokenProvider).getUserId(VALID_TOKEN);
        verify(request, atLeastOnce()).getUserData();
        verify(userData, atLeastOnce()).getId();
        verify(updater).create(request);
        verify(assembler).toModel(gameSave);
    }

    @Test
    void findById_invalidToken_returnsForbidden() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        when(tokenProvider.isValid("invalid_token")).thenReturn(false);

        // Act
        ResponseEntity<Response> response = controller.findById("invalid_token", gameSaveId);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        assertThat(response.getBody()).isNull();
        verify(tokenProvider).isValid("invalid_token");
        verifyNoInteractions(provider, assembler);
    }

    @Test
    void findById_gameSaveNotFound_returnsNotFoundWithError() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        when(tokenProvider.isValid("valid_token")).thenReturn(true);
        when(provider.getById(gameSaveId)).thenReturn(null);

        // Act
        ResponseEntity<Response> response = controller.findById("valid_token", gameSaveId);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).isInstanceOf(ErrorResponse.class);
        ErrorResponse error = (ErrorResponse) response.getBody();
        Assertions.assertNotNull(error);
        assertThat(error.message()).isEqualTo(ResponseErrorType.GAME_SAVE_DOESNT_EXIST.getInfo());
        assertThat(error.error()).isEqualTo(ResponseErrorType.GAME_SAVE_DOESNT_EXIST.getErrorCode());
        verify(tokenProvider).isValid("valid_token");
        verify(provider).getById(gameSaveId);
        verifyNoInteractions(assembler);
    }

    @Test
    void findById_gameSaveFound_returnsOkWithResponse() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        GameSave gameSave = mock(GameSave.class);
        GameSaveResponse gameSaveResponse = mock(GameSaveResponse.class);

        when(tokenProvider.isValid("valid_token")).thenReturn(true);
        when(provider.getById(gameSaveId)).thenReturn(gameSave);
        when(assembler.toModel(gameSave)).thenReturn(gameSaveResponse);

        // Act
        ResponseEntity<Response> response = controller.findById("valid_token", gameSaveId);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo(gameSaveResponse);
        verify(tokenProvider).isValid("valid_token");
        verify(provider).getById(gameSaveId);
        verify(assembler).toModel(gameSave);
    }


    @Test
    void getList_invalidToken_returnsForbidden() {
        // Arrange
        when(tokenProvider.isValid(INVALID_TOKEN)).thenReturn(false);

        // Act
        ResponseEntity<?> response = controller.getList(INVALID_TOKEN);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        assertThat(response.getBody()).isNull();
        verify(tokenProvider).isValid(INVALID_TOKEN);
        verifyNoMoreInteractions(tokenProvider, provider, assembler);
    }

    @Test
    void getList_noGameSaves_returnsNotFoundWithError() {
        // Arrange
        when(tokenProvider.isValid(VALID_TOKEN)).thenReturn(true);
        when(tokenProvider.getUserId(VALID_TOKEN)).thenReturn(USER_ID);
        when(provider.findAllByUserId(USER_ID)).thenReturn(null);

        // Act
        ResponseEntity<?> response = controller.getList(VALID_TOKEN);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).isInstanceOf(ErrorResponse.class);
        ErrorResponse error = (ErrorResponse) response.getBody();
        Assertions.assertNotNull(error);
        assertThat(error.message()).isEqualTo(ResponseErrorType.GAME_SAVE_DOESNT_EXIST.getInfo());
        assertThat(error.error()).isEqualTo(ResponseErrorType.GAME_SAVE_DOESNT_EXIST.getErrorCode());
        verify(tokenProvider).isValid(VALID_TOKEN);
        verify(tokenProvider).getUserId(VALID_TOKEN);
        verify(provider).findAllByUserId(USER_ID);
        verifyNoInteractions(assembler);
    }

    @Test
    void getList_emptyGameSaves_returnsNotFoundWithError() {
        // Arrange
        when(tokenProvider.isValid(VALID_TOKEN)).thenReturn(true);
        when(tokenProvider.getUserId(VALID_TOKEN)).thenReturn(USER_ID);
        when(provider.findAllByUserId(USER_ID)).thenReturn(List.of());

        // Act
        ResponseEntity<?> response = controller.getList(VALID_TOKEN);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).isInstanceOf(ErrorResponse.class);
        verify(tokenProvider).isValid(VALID_TOKEN);
        verify(tokenProvider).getUserId(VALID_TOKEN);
        verify(provider).findAllByUserId(USER_ID);
        verifyNoInteractions(assembler);
    }

    @Test
    @SuppressWarnings("unchecked")
    void getList_gameSavesFound_returnsOkWithList() {
        // Arrange
        GameSave gameSave1 = mock(GameSave.class);
        GameSave gameSave2 = mock(GameSave.class);
        GameSaveResponse resp1 = mock(GameSaveResponse.class);
        GameSaveResponse resp2 = mock(GameSaveResponse.class);

        when(tokenProvider.isValid(VALID_TOKEN)).thenReturn(true);
        when(tokenProvider.getUserId(VALID_TOKEN)).thenReturn(USER_ID);
        when(provider.findAllByUserId(USER_ID)).thenReturn(List.of(gameSave1, gameSave2));
        when(assembler.toModel(gameSave1)).thenReturn(resp1);
        when(assembler.toModel(gameSave2)).thenReturn(resp2);

        // Act
        ResponseEntity<?> response = controller.getList(VALID_TOKEN);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isInstanceOf(List.class);
        List<GameSaveResponse> list = (List<GameSaveResponse>) response.getBody();
        assertThat(list).containsExactly(resp1, resp2);
        verify(tokenProvider).isValid(VALID_TOKEN);
        verify(tokenProvider).getUserId(VALID_TOKEN);
        verify(provider).findAllByUserId(USER_ID);
        verify(assembler).toModel(gameSave1);
        verify(assembler).toModel(gameSave2);
    }

    @Test
    void updateName_invalidToken_returnsForbidden() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        String name = "New name";
        when(tokenProvider.isValid("invalid_token")).thenReturn(false);

        // Act
        ResponseEntity<Response> response = controller.updateName("invalid_token", gameSaveId, name);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        assertThat(response.getBody()).isNull();
        verify(tokenProvider).isValid("invalid_token");
        verifyNoInteractions(updater, assembler);
    }

    @Test
    void updateName_gameSaveNotFound_returnsNotFoundWithError() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        String name = "New name";
        when(tokenProvider.isValid("valid_token")).thenReturn(true);
        when(updater.updateName(gameSaveId, name)).thenReturn(null);

        // Act
        ResponseEntity<Response> response = controller.updateName("valid_token", gameSaveId, name);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).isInstanceOf(ErrorResponse.class);
        ErrorResponse error = (ErrorResponse) response.getBody();
        Assertions.assertNotNull(error);
        assertThat(error.message()).isEqualTo(ResponseErrorType.GAME_SAVE_DOESNT_EXIST.getInfo());
        assertThat(error.error()).isEqualTo(ResponseErrorType.GAME_SAVE_DOESNT_EXIST.getErrorCode());
        verify(tokenProvider).isValid("valid_token");
        verify(updater).updateName(gameSaveId, name);
        verifyNoInteractions(assembler);
    }

    @Test
    void updateName_gameSaveFound_returnsOkWithResponse() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        String name = "New name";
        GameSave gameSave = mock(GameSave.class);
        GameSaveResponse responseModel = mock(GameSaveResponse.class);

        when(tokenProvider.isValid("valid_token")).thenReturn(true);
        when(updater.updateName(gameSaveId, name)).thenReturn(gameSave);
        when(assembler.toModel(gameSave)).thenReturn(responseModel);

        // Act
        ResponseEntity<Response> response = controller.updateName("valid_token", gameSaveId, name);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo(responseModel);
        verify(tokenProvider).isValid("valid_token");
        verify(updater).updateName(gameSaveId, name);
        verify(assembler).toModel(gameSave);
    }


    @Test
    void handleNextStep_invalidToken_returnsForbidden() {
        // Arrange
        GameSaveRequest request = mock(GameSaveRequest.class);
        when(tokenProvider.isValid(INVALID_TOKEN)).thenReturn(false);

        // Act
        ResponseEntity<Response> response = controller.handleNextStep(INVALID_TOKEN, request);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        assertThat(response.getBody()).isNull();
        verify(tokenProvider).isValid(INVALID_TOKEN);
        verifyNoInteractions(updater, assembler);
    }

    @Test
    void handleNextStep_validToken_returnsOkWithResponse() {
        // Arrange
        GameSaveRequest request = mock(GameSaveRequest.class);
        var gameSave = mock(GameSave.class);
        GameSaveResponse responseModel = mock(GameSaveResponse.class);

        when(tokenProvider.isValid(VALID_TOKEN)).thenReturn(true);
        when(updater.handleNextStep(request)).thenReturn(gameSave);
        when(assembler.toModel(gameSave)).thenReturn(responseModel);

        // Act
        ResponseEntity<Response> response = controller.handleNextStep(VALID_TOKEN, request);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo(responseModel);
        verify(tokenProvider).isValid(VALID_TOKEN);
        verify(updater).handleNextStep(request);
        verify(assembler).toModel(gameSave);
    }

    @Test
    void delete_invalidToken_returnsForbidden() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        when(tokenProvider.isValid(INVALID_TOKEN)).thenReturn(false);

        // Act
        ResponseEntity<Boolean> response = controller.delete(INVALID_TOKEN, gameSaveId);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        assertThat(response.getBody()).isNull();
        verify(tokenProvider).isValid(INVALID_TOKEN);
        verifyNoInteractions(updater);
    }

    @Test
    void delete_validToken_deletionTrue_returnsOkWithTrue() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        when(tokenProvider.isValid(VALID_TOKEN)).thenReturn(true);
        when(updater.delete(gameSaveId)).thenReturn(Boolean.TRUE);

        // Act
        ResponseEntity<Boolean> response = controller.delete(VALID_TOKEN, gameSaveId);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isTrue();
        verify(tokenProvider).isValid(VALID_TOKEN);
        verify(updater).delete(gameSaveId);
    }

    @Test
    void delete_validToken_deletionFalse_returnsOkWithFalse() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        when(tokenProvider.isValid(VALID_TOKEN)).thenReturn(true);
        when(updater.delete(gameSaveId)).thenReturn(Boolean.FALSE);

        // Act
        ResponseEntity<Boolean> response = controller.delete(VALID_TOKEN, gameSaveId);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isFalse();
        verify(tokenProvider).isValid(VALID_TOKEN);
        verify(updater).delete(gameSaveId);
    }

    @Test
    void delete_validToken_updaterThrows_exceptionPropagated() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        when(tokenProvider.isValid(VALID_TOKEN)).thenReturn(true);
        when(updater.delete(gameSaveId)).thenThrow(new RuntimeException("db error"));

        // Act / Assert
        assertThrows(RuntimeException.class, () -> controller.delete(VALID_TOKEN, gameSaveId));
        verify(tokenProvider).isValid(VALID_TOKEN);
        verify(updater).delete(gameSaveId);
    }

}
