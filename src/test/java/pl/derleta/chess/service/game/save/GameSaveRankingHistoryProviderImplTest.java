package pl.derleta.chess.service.game.save;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.derleta.chess.domain.entity.game.save.GameSaveRankingHistoryEntity;
import pl.derleta.chess.domain.model.game.save.GameSaveRankingHistory;
import pl.derleta.chess.exceptions.InvalidQueryParameterException;
import pl.derleta.chess.mapper.game.save.GameSaveRankingHistoryMapper;
import pl.derleta.chess.repository.game.save.GameSaveRankingHistoryRepository;

import java.sql.Date;
import java.util.List;
import java.util.UUID;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static pl.derleta.chess.exceptions.InvalidQueryParameterException.NULL_GAME_SAVE_ID;
import static pl.derleta.chess.exceptions.InvalidQueryParameterException.NULL_PLAYER_ID;


@ExtendWith(MockitoExtension.class)
class GameSaveRankingHistoryProviderImplTest {

    @Mock
    private GameSaveRankingHistoryRepository repository;

    @Mock
    private GameSaveRankingHistoryMapper mapper;

    @InjectMocks
    private GameSaveRankingHistoryProviderImpl provider;

    private final UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
    private final Long playerId = 1001L;

    private List<GameSaveRankingHistoryEntity> lastYearEntries;
    private List<GameSaveRankingHistoryEntity> lastTenYearsEntries;

    @BeforeEach
    void setUp() {
        lastYearEntries = IntStream.range(0, 12)
                .boxed()
                .flatMap(month -> IntStream.range(0, 3)
                        .mapToObj(i -> {
                            GameSaveRankingHistoryEntity entity = new GameSaveRankingHistoryEntity();
                            entity.setDate(Date.valueOf(java.time.LocalDate.now()
                                    .minusYears(1)
                                    .withMonth(month + 1)
                                    .withDayOfMonth(1 + i * 9)));
                            return entity;
                        }))
                .toList();

        lastTenYearsEntries = IntStream.range(0, 10)
                .boxed()
                .flatMap(yearOffset -> IntStream.range(1, 13)
                        .mapToObj(month -> {
                            GameSaveRankingHistoryEntity entity = new GameSaveRankingHistoryEntity();
                            entity.setDate(Date.valueOf(java.time.LocalDate.now()
                                    .withMonth(month)
                                    .withDayOfMonth(1)
                                    .minusYears(10 - yearOffset)));
                            return entity;
                        }))
                .toList();
    }

    @Test
    void findByGameSaveIdAndSeasonIdFromLastYear_whenValidEntries_returns12Results() {
        // arrange
        when(repository.findByGameSaveIdAndPlayerIdAndDateGreaterThan(any(), any(), any()))
                .thenReturn(lastYearEntries);

        // act
        List<GameSaveRankingHistory> results = provider.findByGameSaveIdAndSeasonIdFromLastYear(gameSaveId, playerId);

        // assert
        assertThat(lastYearEntries).size().isEqualTo(36);
        assertThat(results).hasSize(12);
    }

    @Test
    void findByGameSaveIdAndSeasonIdFromLastTenYears_whenValidEntries_returns10Results() {
        // arrange
        when(repository.findByGameSaveIdAndPlayerIdAndDateGreaterThan(any(), any(), any()))
                .thenReturn(lastTenYearsEntries);

        // act
        List<GameSaveRankingHistory> results = provider.findByGameSaveIdAndSeasonIdFromLastTenYears(gameSaveId, playerId);

        // assert
        assertThat(lastTenYearsEntries).size().isEqualTo(120);
        assertThat(results).hasSize(10);
    }

    @Test
    void findByGameSaveIdAndSeasonIdFromLastYear_whenNoEntries_returnsEmptyList() {
        // arrange
        when(repository.findByGameSaveIdAndPlayerIdAndDateGreaterThan(any(), any(), any()))
                .thenReturn(List.of());

        // act
        List<GameSaveRankingHistory> results = provider.findByGameSaveIdAndSeasonIdFromLastYear(gameSaveId, playerId);

        // assert
        assertThat(results).isEmpty();
    }

    @Test
    void findByGameSaveIdAndSeasonIdFromLastYear_whenRepositoryReturnsNull_returnsEmptyList() {
        // arrange
        when(repository.findByGameSaveIdAndPlayerIdAndDateGreaterThan(any(), any(), any()))
                .thenReturn(null);

        // act
        List<GameSaveRankingHistory> results = provider.findByGameSaveIdAndSeasonIdFromLastYear(gameSaveId, playerId);

        // assert
        assertThat(results).isEmpty();
    }

    @Test
    void findByGameSaveIdAndSeasonIdFromLastYear_whenDuplicateDates_returnsUniqueResults() {
        // arrange
        GameSaveRankingHistoryEntity entity = new GameSaveRankingHistoryEntity();
        entity.setDate(Date.valueOf(java.time.LocalDate.now().minusYears(1).withMonth(1).withDayOfMonth(1)));
        List<GameSaveRankingHistoryEntity> duplicates = List.of(entity, entity);

        when(repository.findByGameSaveIdAndPlayerIdAndDateGreaterThan(any(), any(), any()))
                .thenReturn(duplicates);

        // act
        List<GameSaveRankingHistory> results = provider.findByGameSaveIdAndSeasonIdFromLastYear(gameSaveId, playerId);

        // assert
        assertThat(results).hasSize(1);
    }

    @Test
    void findByGameSaveIdAndSeasonIdFromLastYear_whenUnsortedEntries_returnsCorrectResults() {
        // arrange
        GameSaveRankingHistoryEntity jan = new GameSaveRankingHistoryEntity();
        jan.setDate(Date.valueOf(java.time.LocalDate.now().minusYears(1).withMonth(1).withDayOfMonth(2)));
        GameSaveRankingHistoryEntity feb = new GameSaveRankingHistoryEntity();
        feb.setDate(Date.valueOf(java.time.LocalDate.now().minusYears(1).withMonth(2).withDayOfMonth(1)));
        List<GameSaveRankingHistoryEntity> unsorted = List.of(feb, jan);

        when(repository.findByGameSaveIdAndPlayerIdAndDateGreaterThan(any(), any(), any()))
                .thenReturn(unsorted);

        // act
        List<GameSaveRankingHistory> results = provider.findByGameSaveIdAndSeasonIdFromLastYear(gameSaveId, playerId);

        // assert
        assertThat(results).hasSize(2);
    }

    @Test
    void findByGameSaveIdAndSeasonIdFromLastTenYears_whenSingleEntry_returnsSingleResult() {
        // arrange
        GameSaveRankingHistoryEntity entity = new GameSaveRankingHistoryEntity();
        entity.setDate(Date.valueOf(java.time.LocalDate.now().minusYears(2).withMonth(5).withDayOfMonth(1)));
        when(repository.findByGameSaveIdAndPlayerIdAndDateGreaterThan(any(), any(), any()))
                .thenReturn(List.of(entity));
        new GameSaveRankingHistory(
                null, null, null, null, null, null, null, null, null, null, null, null
        );

        // act
        List<GameSaveRankingHistory> results = provider.findByGameSaveIdAndSeasonIdFromLastTenYears(gameSaveId, playerId);

        // assert
        assertThat(results).hasSize(1);
    }

    @Test
    void findByGameSaveIdAndSeasonIdFromLastYear_gameSaveIdIsNull_shouldThrowException() {
        // Act & Assert
        InvalidQueryParameterException exception = assertThrows(InvalidQueryParameterException.class,
                () -> provider.findByGameSaveIdAndSeasonIdFromLastYear(null, playerId));

        assertThat(exception).hasMessage(NULL_GAME_SAVE_ID);
        verifyNoInteractions(repository, mapper);
    }

    @Test
    void findByGameSaveIdAndSeasonIdFromLastTenYears_gameSaveIdIsNull_shouldThrowException() {
        // Act & Assert
        InvalidQueryParameterException exception = assertThrows(InvalidQueryParameterException.class,
                () -> provider.findByGameSaveIdAndSeasonIdFromLastTenYears(null, playerId));

        assertThat(exception).hasMessage(NULL_GAME_SAVE_ID);
        verifyNoInteractions(repository, mapper);
    }

    @Test
    void findByGameSaveIdAndSeasonIdFromLastYear_seasonIdIsNull_shouldThrowException() {
        // Act & Assert
        InvalidQueryParameterException exception = assertThrows(InvalidQueryParameterException.class,
                () -> provider.findByGameSaveIdAndSeasonIdFromLastYear(gameSaveId, null));

        assertThat(exception).hasMessage(NULL_PLAYER_ID);
        verifyNoInteractions(repository, mapper);
    }


    @Test
    void findByGameSaveIdAndSeasonIdFromLastTenYears_seasonIdIsNull_shouldThrowException() {
        // Act & Assert
        InvalidQueryParameterException exception = assertThrows(InvalidQueryParameterException.class,
                () -> provider.findByGameSaveIdAndSeasonIdFromLastTenYears(gameSaveId, null));

        assertThat(exception).hasMessage(NULL_PLAYER_ID);
        verifyNoInteractions(repository, mapper);
    }

}
