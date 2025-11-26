package pl.derleta.chess.controller;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.hateoas.CollectionModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import pl.derleta.chess.controller.assembler.GameSaveRankingHistoryAssembler;
import pl.derleta.chess.domain.model.game.save.GameSaveRankingHistory;
import pl.derleta.chess.domain.response.ErrorResponse;
import pl.derleta.chess.domain.response.game.save.GameSaveRankingHistoryResponse;
import pl.derleta.chess.domain.types.ResponseErrorType;
import pl.derleta.chess.factory.RankingTestFactory;
import pl.derleta.chess.service.game.save.GameSaveRankingHistoryProvider;
import pl.derleta.chess.service.token.TokenProvider;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GameSaveRankingHistoryControllerTest {

    @Mock
    private TokenProvider tokenProvider;

    @Mock
    private GameSaveRankingHistoryProvider provider;

    @Mock
    private GameSaveRankingHistoryAssembler assembler;

    @InjectMocks
    private GameSaveRankingHistoryController controller;

    private GameSaveRankingHistoryResponse createGameSaveRankingHistoryResponse(GameSaveRankingHistory domainObject) {
        return GameSaveRankingHistoryResponse.builder()
                .id(domainObject.id())
                .gameSaveId(domainObject.gameSaveId())
                .playerId(domainObject.playerId())
                .date(domainObject.date())
                .position(domainObject.position())
                .points(domainObject.points())
                .winRatio(domainObject.winRatio())
                .wins(domainObject.wins())
                .draws(domainObject.draws())
                .loses(domainObject.loses())
                .createdAt(domainObject.createdAt())
                .updatedAt(domainObject.updatedAt())
                .build();
    }

    @Nested
    @DisplayName("findByGameSaveIdAndPlayerIdFromLastYear")
    class FindByGameSaveIdAndPlayerIdFromLastYear {

        @Test
        void validToken_returnsList() {
            // Arrange
            String accessToken = "valid-token";
            UUID gameSaveId = UUID.randomUUID();

            GameSaveRankingHistory domainObject = RankingTestFactory.createGameSaveRankingHistory();
            GameSaveRankingHistoryResponse response = createGameSaveRankingHistoryResponse(domainObject);

            when(tokenProvider.isValid(accessToken)).thenReturn(true);
            when(provider.findByGameSaveIdAndSeasonIdFromLastYear(eq(gameSaveId), anyLong())).thenReturn(List.of(domainObject));
            when(assembler.toModel(domainObject)).thenReturn(response);

            // Act
            ResponseEntity<?> result = controller.findByGameSaveIdAndPlayerIdFromLastYear(accessToken, gameSaveId);

            // Assert
            assertThat(result.getStatusCode()).isEqualTo(HttpStatus.OK);
            assertThat(result.getBody()).isInstanceOf(CollectionModel.class);

            @SuppressWarnings("unchecked")
            CollectionModel<GameSaveRankingHistoryResponse> collectionModel =
                    (CollectionModel<GameSaveRankingHistoryResponse>) result.getBody();

            assertNotNull(collectionModel);
            assertThat(collectionModel.getContent())
                    .hasSize(1)
                    .first()
                    .isEqualTo(response);

            verify(tokenProvider).isValid(accessToken);
            verify(provider).findByGameSaveIdAndSeasonIdFromLastYear(eq(gameSaveId), any());
            verify(assembler).toModel(domainObject);
        }

        @Test
        void invalidToken_returnsForbidden() {
            // Arrange
            String accessToken = "invalid-token";
            UUID gameSaveId = UUID.randomUUID();

            when(tokenProvider.isValid(accessToken)).thenReturn(false);

            // Act
            ResponseEntity<?> result = controller.findByGameSaveIdAndPlayerIdFromLastYear(accessToken, gameSaveId);

            // Assert
            assertThat(result.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
            assertThat(result.getBody()).isNull();

            verify(tokenProvider).isValid(accessToken);
            verifyNoInteractions(provider, assembler);
        }

        @Test
        void nullParameters_returnsNotFound() {
            // Arrange
            String accessToken = "valid-token";
            when(tokenProvider.isValid(accessToken)).thenReturn(true);

            // Act
            ResponseEntity<?> result = controller.findByGameSaveIdAndPlayerIdFromLastYear(accessToken, null);

            // Assert
            assertThat(result.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
            assertThat(result.getBody()).isInstanceOf(ErrorResponse.class);

            ErrorResponse errorResponse = (ErrorResponse) result.getBody();
            assertNotNull(errorResponse);
            assertThat(errorResponse.error())
                    .isEqualTo(ResponseErrorType.GAME_SAVE_RANKING_HISTORY_DOESNT_EXIST.getErrorCode());
            assertThat(errorResponse.message())
                    .isEqualTo(ResponseErrorType.GAME_SAVE_RANKING_HISTORY_DOESNT_EXIST.getInfo());

            verify(tokenProvider).isValid(accessToken);
            verifyNoInteractions(provider, assembler);
        }

        @Test
        void emptyResults_returnsEmptyCollection() {
            // Arrange
            String accessToken = "valid-token";
            UUID gameSaveId = UUID.randomUUID();

            when(tokenProvider.isValid(accessToken)).thenReturn(true);
            when(provider.findByGameSaveIdAndSeasonIdFromLastYear(eq(gameSaveId), anyLong())).thenReturn(List.of());

            // Act
            ResponseEntity<?> result = controller.findByGameSaveIdAndPlayerIdFromLastYear(accessToken, gameSaveId);

            // Assert
            assertThat(result.getStatusCode()).isEqualTo(HttpStatus.OK);
            assertThat(result.getBody()).isInstanceOf(CollectionModel.class);

            @SuppressWarnings("unchecked")
            CollectionModel<GameSaveRankingHistoryResponse> collectionModel =
                    (CollectionModel<GameSaveRankingHistoryResponse>) result.getBody();

            assertNotNull(collectionModel);
            assertThat(collectionModel.getContent()).isEmpty();

            verify(tokenProvider).isValid(accessToken);
            verify(provider).findByGameSaveIdAndSeasonIdFromLastYear(eq(gameSaveId), anyLong());
            verifyNoInteractions(assembler);
        }
    }

    @Nested
    @DisplayName("findByGameSaveIdAndPlayerIdFromLastTenYears")
    class FindByGameSaveIdAndPlayerIdFromLastTenYears {

        @Test
        void validToken_returnsList() {
            // Arrange
            String accessToken = "valid-token";
            UUID gameSaveId = UUID.randomUUID();

            GameSaveRankingHistory domainObject = RankingTestFactory.createGameSaveRankingHistory();
            GameSaveRankingHistoryResponse response = createGameSaveRankingHistoryResponse(domainObject);

            when(tokenProvider.isValid(accessToken)).thenReturn(true);
            when(provider.findByGameSaveIdAndSeasonIdFromLastTenYears(eq(gameSaveId), anyLong())).thenReturn(List.of(domainObject));
            when(assembler.toModel(domainObject)).thenReturn(response);

            // Act
            ResponseEntity<?> result = controller.findByGameSaveIdAndPlayerIdFromLastTenYears(accessToken, gameSaveId);

            // Assert
            assertThat(result.getStatusCode()).isEqualTo(HttpStatus.OK);
            assertThat(result.getBody()).isInstanceOf(CollectionModel.class);

            @SuppressWarnings("unchecked")
            CollectionModel<GameSaveRankingHistoryResponse> collectionModel =
                    (CollectionModel<GameSaveRankingHistoryResponse>) result.getBody();

            assertNotNull(collectionModel);
            assertThat(collectionModel.getContent())
                    .hasSize(1)
                    .first()
                    .isEqualTo(response);

            verify(tokenProvider).isValid(accessToken);
            verify(provider).findByGameSaveIdAndSeasonIdFromLastTenYears(eq(gameSaveId), any());
            verify(assembler).toModel(domainObject);
        }

        @Test
        void invalidToken_returnsForbidden() {
            // Arrange
            String accessToken = "invalid-token";
            UUID gameSaveId = UUID.randomUUID();

            when(tokenProvider.isValid(accessToken)).thenReturn(false);

            // Act
            ResponseEntity<?> result = controller.findByGameSaveIdAndPlayerIdFromLastTenYears(accessToken, gameSaveId);

            // Assert
            assertThat(result.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
            assertThat(result.getBody()).isNull();

            verify(tokenProvider).isValid(accessToken);
            verifyNoInteractions(provider, assembler);
        }

        @Test
        void nullParameters_returnsNotFound() {
            // Arrange
            String accessToken = "valid-token";
            when(tokenProvider.isValid(accessToken)).thenReturn(true);

            // Act
            ResponseEntity<?> result = controller.findByGameSaveIdAndPlayerIdFromLastTenYears(accessToken, null);

            // Assert
            assertThat(result.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
            assertThat(result.getBody()).isInstanceOf(ErrorResponse.class);

            ErrorResponse errorResponse = (ErrorResponse) result.getBody();
            assertNotNull(errorResponse);
            assertThat(errorResponse.error())
                    .isEqualTo(ResponseErrorType.GAME_SAVE_RANKING_HISTORY_DOESNT_EXIST.getErrorCode());
            assertThat(errorResponse.message())
                    .isEqualTo(ResponseErrorType.GAME_SAVE_RANKING_HISTORY_DOESNT_EXIST.getInfo());

            verify(tokenProvider).isValid(accessToken);
            verifyNoInteractions(provider, assembler);
        }

        @Test
        void emptyResults_returnsEmptyCollection() {
            // Arrange
            String accessToken = "valid-token";
            UUID gameSaveId = UUID.randomUUID();

            when(tokenProvider.isValid(accessToken)).thenReturn(true);
            when(provider.findByGameSaveIdAndSeasonIdFromLastTenYears(eq(gameSaveId), anyLong())).thenReturn(List.of());

            // Act
            ResponseEntity<?> result = controller.findByGameSaveIdAndPlayerIdFromLastTenYears(accessToken, gameSaveId);

            // Assert
            assertThat(result.getStatusCode()).isEqualTo(HttpStatus.OK);
            assertThat(result.getBody()).isInstanceOf(CollectionModel.class);

            @SuppressWarnings("unchecked")
            CollectionModel<GameSaveRankingHistoryResponse> collectionModel =
                    (CollectionModel<GameSaveRankingHistoryResponse>) result.getBody();

            assertNotNull(collectionModel);
            assertThat(collectionModel.getContent()).isEmpty();

            verify(tokenProvider).isValid(accessToken);
            verify(provider).findByGameSaveIdAndSeasonIdFromLastTenYears(eq(gameSaveId), anyLong());
            verifyNoInteractions(assembler);
        }
    }
}