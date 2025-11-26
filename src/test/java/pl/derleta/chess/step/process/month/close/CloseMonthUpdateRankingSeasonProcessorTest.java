package pl.derleta.chess.step.process.month.close;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.derleta.chess.domain.entity.game.save.GameSaveRankingSeasonEntity;
import pl.derleta.chess.domain.model.game.Game;
import pl.derleta.chess.domain.model.game.save.GameSaveRankingSeason;
import pl.derleta.chess.domain.model.temp.TempTournamentPhase;
import pl.derleta.chess.mapper.game.save.GameSaveRankingSeasonMapper;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.service.provider.game.GameSaveRankingSeasonProcessProvider;
import pl.derleta.chess.step.service.provider.game.MonthlyGamesProcessProvider;
import pl.derleta.chess.step.service.provider.template.TempTournamentPhaseProcessProvider;
import pl.derleta.chess.step.service.updater.game.GameSaveRankingSeasonProcessUpdater;
import pl.derleta.chess.util.ranking.RankingUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class CloseMonthUpdateRankingSeasonProcessorTest {

    // Helper to create the processor with mocked dependencies
    private CloseMonthUpdateRankingSeasonProcessor createProcessor(GameSaveRankingSeasonMapper mapper) {
        var updater = Mockito.mock(GameSaveRankingSeasonProcessUpdater.class);
        return new CloseMonthUpdateRankingSeasonProcessor(updater, mapper);
    }

    @Test
    void processList_gamesMissing_throwsIllegalArgumentException() {
        // Arrange
        var mapper = Mockito.mock(GameSaveRankingSeasonMapper.class);
        var processor = createProcessor(mapper);
        // empty map -> MonthlyGamesProcessProvider key missing -> getTypedList throws
        Map<Class<? extends DataProvider>, Object> dataMap = Map.of();

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> processor.processList(dataMap, Map.of()));
        verifyNoInteractions(mapper);
    }

    @Test
    void processList_gamesEmpty_throwsIllegalArgumentException() {
        // Arrange
        var mapper = Mockito.mock(GameSaveRankingSeasonMapper.class);
        var processor = createProcessor(mapper);
        // an empty list here is rejected by getTypedList -> expect IllegalArgumentException
        Map<Class<? extends DataProvider>, Object> dataMap = Map.of(
                MonthlyGamesProcessProvider.class, List.of()
        );

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> processor.processList(dataMap, Map.of()));
    }

    @Test
    void processList_rankingMissing_throwsIllegalArgumentException() {
        // Arrange
        var mapper = Mockito.mock(GameSaveRankingSeasonMapper.class);
        var processor = createProcessor(mapper);

        var game = Mockito.mock(Game.class);
        List<Game> games = List.of(game);

        // create a map that contains the game list but omits ranking -> getTypedList throws for ranking
        Map<Class<? extends DataProvider>, Object> dataMap = new HashMap<>();
        dataMap.put(MonthlyGamesProcessProvider.class, games);
        // do not put GameSaveRankingSeasonProcessProvider key

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> processor.processList(dataMap, Map.of()));
    }

    @Test
    void processList_withRankingAndGames_returnsMappedEntities() {
        // Arrange
        var mapper = Mockito.mock(GameSaveRankingSeasonMapper.class);
        var processor = createProcessor(mapper);

        var game = Mockito.mock(Game.class);
        List<Game> games = List.of(game);
        var existing = Mockito.mock(GameSaveRankingSeason.class);
        List<GameSaveRankingSeason> ranking = List.of(existing);
        var tempPhase = Mockito.mock(TempTournamentPhase.class);
        List<TempTournamentPhase> templateData = List.of(tempPhase);

        Map<Class<? extends DataProvider>, Object> dataMap = Map.of(
                MonthlyGamesProcessProvider.class, games,
                GameSaveRankingSeasonProcessProvider.class, ranking,
                TempTournamentPhaseProcessProvider.class, templateData
        );

        var updatedModel = Mockito.mock(GameSaveRankingSeason.class);
        List<GameSaveRankingSeason> updated = List.of(updatedModel);

        var mappedEntity = Mockito.mock(GameSaveRankingSeasonEntity.class);
        when(mapper.toEntity(updatedModel)).thenReturn(mappedEntity);

        // Act
        try (MockedStatic<RankingUtils> mocked = Mockito.mockStatic(RankingUtils.class)) {
            mocked.when(() -> RankingUtils.updateSeasonRanking(ranking, games, templateData)).thenReturn(updated);

            var result = processor.processList(dataMap, Map.of());

            // Assert
            assertNotNull(result);
            assertEquals(1, result.size());
            assertEquals(mappedEntity, result.getFirst());
            mocked.verify(() -> RankingUtils.updateSeasonRanking(ranking, games, templateData), times(1));
            verify(mapper, times(1)).toEntity(updatedModel);
        }
    }

    @Test
    void processList_updateReturnsEmpty_returnsEmptyList() {
        // Arrange
        var mapper = Mockito.mock(GameSaveRankingSeasonMapper.class);
        var processor = createProcessor(mapper);

        var game = Mockito.mock(Game.class);
        List<Game> games = List.of(game);
        var existing = Mockito.mock(GameSaveRankingSeason.class);
        List<GameSaveRankingSeason> ranking = List.of(existing);
        var tempPhase = Mockito.mock(TempTournamentPhase.class);
        List<TempTournamentPhase> templateData = List.of(tempPhase);

        Map<Class<? extends DataProvider>, Object> dataMap = Map.of(
                MonthlyGamesProcessProvider.class, games,
                GameSaveRankingSeasonProcessProvider.class, ranking,
                TempTournamentPhaseProcessProvider.class, templateData
        );

        // Act
        try (MockedStatic<RankingUtils> mocked = Mockito.mockStatic(RankingUtils.class)) {
            mocked.when(() -> RankingUtils.updateSeasonRanking(ranking, games, templateData)).thenReturn(List.of());

            var result = processor.processList(dataMap, Map.of());

            // Assert
            assertNotNull(result);
            assertTrue(result.isEmpty());
            mocked.verify(() -> RankingUtils.updateSeasonRanking(ranking, games, templateData), times(1));
            verifyNoInteractions(mapper);
        }
    }
}
