
package pl.derleta.chess.step.process.month.close;

import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import pl.derleta.chess.domain.entity.game.save.GameSaveRankingGlobalEntity;
import pl.derleta.chess.domain.model.game.Game;
import pl.derleta.chess.domain.model.game.save.GameSaveRankingGlobal;
import pl.derleta.chess.domain.model.temp.TempTournamentPhase;
import pl.derleta.chess.mapper.game.save.GameSaveRankingGlobalMapper;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.service.provider.game.GameSaveRankingGlobalProcessProvider;
import pl.derleta.chess.step.service.provider.game.MonthlyGamesProcessProvider;
import pl.derleta.chess.step.service.provider.template.TempTournamentPhaseProcessProvider;
import pl.derleta.chess.step.service.updater.game.GameSaveRankingGlobalProcessUpdater;
import pl.derleta.chess.util.ranking.RankingUtils;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.when;


class CloseMonthUpdateRankingGlobalProcessorTest {

    // Helper to create the processor with mocked dependencies
    private CloseMonthUpdateRankingGlobalProcessor createProcessor(GameSaveRankingGlobalMapper mapper) {
        var updater = Mockito.mock(GameSaveRankingGlobalProcessUpdater.class);
        return new CloseMonthUpdateRankingGlobalProcessor(updater, mapper);
    }

    @Test
    void processList_missingGames_throwsException() {
        // Arrange
        var mapper = Mockito.mock(GameSaveRankingGlobalMapper.class);
        var processor = createProcessor(mapper);
        Map<Class<? extends DataProvider>, Object> dataMap = Map.of(); // no MonthlyGamesProcessProvider entry

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> processor.processList(dataMap, Map.of()));
    }

    @Test
    void processList_gamesEmpty_throwsException() {
        // Arrange
        var mapper = Mockito.mock(GameSaveRankingGlobalMapper.class);
        var processor = createProcessor(mapper);
        Map<Class<? extends DataProvider>, Object> dataMap = Map.of(
                MonthlyGamesProcessProvider.class, List.of() // empty games list -> getTypedList rejects
        );

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> processor.processList(dataMap, Map.of()));
    }

    @Test
    void processList_rankingMissing_throwsException() {
        // Arrange
        var mapper = Mockito.mock(GameSaveRankingGlobalMapper.class);
        var processor = createProcessor(mapper);
        var game = Mockito.mock(Game.class);
        List<Game> games = List.of(game);
        // ranking entry missing -> getTypedList will throw
        Map<Class<? extends DataProvider>, Object> dataMap = Map.of(
                MonthlyGamesProcessProvider.class, games
        );

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> processor.processList(dataMap, Map.of()));
    }

    @Test
    void processList_withRankingAndGames_returnsMappedEntities() {
        // Arrange
        var mapper = Mockito.mock(GameSaveRankingGlobalMapper.class);
        var processor = createProcessor(mapper);

        var tempPhase = Mockito.mock(TempTournamentPhase.class);
        List<TempTournamentPhase> templateData = List.of(tempPhase);
        // create games and existing ranking
        var game = Mockito.mock(Game.class);
        List<Game> games = List.of(game);

        var existing1 = Mockito.mock(GameSaveRankingGlobal.class);
        List<GameSaveRankingGlobal> existingRanking = List.of(existing1);

        // RankingUtils returns a new ranking list based on existingRanking and games
        var updated = Mockito.mock(GameSaveRankingGlobal.class);
        List<GameSaveRankingGlobal> updatedRanking = List.of(updated);

        // mapping to entities
        var mappedEntity = Mockito.mock(GameSaveRankingGlobalEntity.class);
        when(mapper.toEntity(updated)).thenReturn(mappedEntity);

        Map<Class<? extends DataProvider>, Object> dataMap = Map.of(
                MonthlyGamesProcessProvider.class, games,
                GameSaveRankingGlobalProcessProvider.class, existingRanking,
                TempTournamentPhaseProcessProvider.class, templateData
        );

        // Act
        try (MockedStatic<RankingUtils> mocked = Mockito.mockStatic(RankingUtils.class)) {
            mocked.when(() -> RankingUtils.updateGlobalRanking(existingRanking, games, templateData)).thenReturn(updatedRanking);

            var result = processor.processList(dataMap, Map.of());

            // Assert
            assertNotNull(result);
            assertEquals(1, result.size());
            assertEquals(mappedEntity, result.getFirst());
            mocked.verify(() -> RankingUtils.updateGlobalRanking(existingRanking, games, templateData), times(1));
        }
    }
}
