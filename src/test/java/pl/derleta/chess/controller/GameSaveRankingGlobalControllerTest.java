package pl.derleta.chess.controller;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.hateoas.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import pl.derleta.chess.controller.assembler.GameSaveRankingGlobalAssembler;
import pl.derleta.chess.domain.model.game.save.GameSaveRankingGlobal;
import pl.derleta.chess.domain.response.ErrorResponse;
import pl.derleta.chess.domain.response.game.save.GameSaveRankingGlobalResponse;
import pl.derleta.chess.domain.types.ResponseErrorType;
import pl.derleta.chess.exceptions.InvalidPaginationParametersException;
import pl.derleta.chess.service.game.save.GameSaveRankingGlobalProvider;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GameSaveRankingGlobalControllerTest {

    @Mock
    private GameSaveRankingGlobalProvider provider;

    @Mock
    private GameSaveRankingGlobalAssembler assembler;

    @InjectMocks
    private GameSaveRankingGlobalController controller;

    @Test
    void findByGameSaveIdAndPlayerIdFromLastYear_whenEmptyPage_returnsOkWithEmptyContent() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        int pageSize = 10;
        int pageNumber = 0;

        Page<GameSaveRankingGlobal> emptyPage = new PageImpl<>(
                List.of(),
                PageRequest.of(pageNumber, pageSize),
                0L
        );

        when(provider.findPageByGameSaveId(gameSaveId, pageNumber, pageSize))
                .thenReturn(emptyPage);

        // Act
        ResponseEntity<?> response = controller.findByGameSaveIdAndPlayerIdFromLastYear(
                gameSaveId, pageSize, pageNumber);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isInstanceOf(PagedModel.class);

        PagedModel<?> pagedModel = (PagedModel<?>) response.getBody();
        Assertions.assertNotNull(pagedModel);
        assertThat(pagedModel.getContent()).isEmpty();
        Assertions.assertNotNull(pagedModel.getMetadata());
        assertThat(pagedModel.getMetadata().getSize()).isEqualTo(pageSize);
        assertThat(pagedModel.getMetadata().getNumber()).isEqualTo(pageNumber);
        assertThat(pagedModel.getMetadata().getTotalElements()).isZero();

        verify(provider).findPageByGameSaveId(gameSaveId, pageNumber, pageSize);
        verifyNoInteractions(assembler);
    }

    @Test
    void findByGameSaveIdAndPlayerIdFromLastYear_whenValidRequest_returnsOkResponse() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        int pageSize = 10;
        int pageNumber = 0;

        GameSaveRankingGlobal model = mock(GameSaveRankingGlobal.class);
        GameSaveRankingGlobalResponse responseModel = mock(GameSaveRankingGlobalResponse.class);

        Page<GameSaveRankingGlobal> page = new PageImpl<>(
                List.of(model),
                PageRequest.of(pageNumber, pageSize),
                1
        );

        when(provider.findPageByGameSaveId(gameSaveId, pageNumber, pageSize)).thenReturn(page);
        when(assembler.toModel(model)).thenReturn(responseModel);

        // Act
        ResponseEntity<?> response = controller.findByGameSaveIdAndPlayerIdFromLastYear(
                gameSaveId, pageSize, pageNumber);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isInstanceOf(PagedModel.class);

        PagedModel<?> pagedModel = (PagedModel<?>) response.getBody();
        assertThat(pagedModel).isNotNull();
        assertThat(pagedModel.getContent()).hasSize(1);
        assertThat(pagedModel.getMetadata()).isNotNull();
        assertThat(pagedModel.getMetadata().getSize()).isEqualTo(pageSize);
        assertThat(pagedModel.getMetadata().getNumber()).isEqualTo(pageNumber);
        assertThat(pagedModel.getMetadata().getTotalElements()).isEqualTo(1L);

        verify(provider).findPageByGameSaveId(gameSaveId, pageNumber, pageSize);
        verify(assembler).toModel(model);
    }

    @Test
    void findByGameSaveIdAndPlayerIdFromLastYear_whenInvalidPaginationParameters_returnsBadRequest() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        int pageSize = 10;
        int pageNumber = 0;

        when(provider.findPageByGameSaveId(gameSaveId, pageNumber, pageSize))
                .thenThrow(new InvalidPaginationParametersException("Test error"));

        // Act
        ResponseEntity<?> response = controller.findByGameSaveIdAndPlayerIdFromLastYear(gameSaveId, pageSize, pageNumber);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isInstanceOf(ErrorResponse.class);

        ErrorResponse errorResponse = (ErrorResponse) response.getBody();
        Assertions.assertNotNull(errorResponse);
        assertThat(errorResponse.error()).isEqualTo(ResponseErrorType.GAME_SAVE_RANKING_GLOBAL_DOESNT_EXIST.getErrorCode());
        assertThat(errorResponse.message()).isEqualTo(ResponseErrorType.GAME_SAVE_RANKING_GLOBAL_DOESNT_EXIST.getInfo());

        verify(provider).findPageByGameSaveId(gameSaveId, pageNumber, pageSize);
        verifyNoInteractions(assembler);
    }

}