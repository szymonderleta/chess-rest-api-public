package pl.derleta.chess.step.process.month.close;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.derleta.chess.domain.entity.game.save.GameSaveRankingGlobalEntity;
import pl.derleta.chess.domain.entity.game.save.GameSaveRankingHistoryEntity;
import pl.derleta.chess.domain.model.game.save.GameSave;
import pl.derleta.chess.domain.model.game.save.GameSaveRankingGlobal;
import pl.derleta.chess.domain.model.game.save.GameSaveRankingHistory;
import pl.derleta.chess.mapper.game.save.GameSaveRankingGlobalMapper;
import pl.derleta.chess.mapper.game.save.GameSaveRankingHistoryMapper;
import pl.derleta.chess.step.base.process.StepProcessor;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.service.updater.game.GameSaveRankingHistoryProcessUpdater;
import pl.derleta.chess.util.ranking.RankingUtils;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class CloseMonthUpdateRankingHistoryProcessorTest {

    // Helper to create the processor with mocked dependencies
    private CloseMonthUpdateRankingHistoryProcessor createProcessor(GameSaveRankingHistoryProcessUpdater updater,
                                                                    GameSaveRankingHistoryMapper mapper,
                                                                    GameSaveRankingGlobalMapper globalMapper) {
        return new CloseMonthUpdateRankingHistoryProcessor(updater, mapper, globalMapper);
    }

    @Test
    void processItem_valid_returnsMappedEntity() {
        // Arrange
        var updater = Mockito.mock(GameSaveRankingHistoryProcessUpdater.class);
        var mapper = Mockito.mock(GameSaveRankingHistoryMapper.class);
        var globalMapper = Mockito.mock(GameSaveRankingGlobalMapper.class);
        var processor = createProcessor(updater, mapper, globalMapper);

        var gameSave = Mockito.mock(GameSave.class);

        var dataMap = Map.<Class<? extends DataProvider>, Object>of(
                // provide the GameSave under the expected provider key
                pl.derleta.chess.step.service.provider.game.GameSaveProcessProvider.class, gameSave
        );

        var rankingEntities = List.of(Mockito.mock(GameSaveRankingGlobalEntity.class));
        var rankingGlobal = List.of(Mockito.mock(GameSaveRankingGlobal.class));
        var resultMap = Map.<Class<? extends StepProcessor>, Object>of(
                CloseMonthUpdateRankingGlobalProcessor.class, rankingEntities
        );

        var historyModel = Mockito.mock(GameSaveRankingHistory.class);
        var mappedEntity = Mockito.mock(GameSaveRankingHistoryEntity.class);

        try (MockedStatic<RankingUtils> mocked = Mockito.mockStatic(RankingUtils.class)) {
            // stub static utility to return a history model for the player
            mocked.when(() -> RankingUtils.getPlayerHistoryFromGlobal(rankingGlobal, gameSave)).thenReturn(historyModel);
            mocked.when(() -> globalMapper.toModel(rankingEntities.getFirst())).thenReturn(rankingGlobal.getFirst());

            when(mapper.toEntity(historyModel)).thenReturn(mappedEntity);

            // Act
            var result = processor.processItem(dataMap, resultMap);

            // Assert
            assertThat(result).isEqualTo(mappedEntity);
            mocked.verify(() -> RankingUtils.getPlayerHistoryFromGlobal(rankingGlobal, gameSave), times(1));
            verify(mapper, times(1)).toEntity(historyModel);
        }
    }

    @Test
    void processItem_rankingNotFound_returnsNull() {
        // Arrange
        var updater = Mockito.mock(GameSaveRankingHistoryProcessUpdater.class);
        var mapper = Mockito.mock(GameSaveRankingHistoryMapper.class);
        var globalMapper = Mockito.mock(GameSaveRankingGlobalMapper.class);
        var processor = createProcessor(updater, mapper, globalMapper);

        var gameSave = Mockito.mock(GameSave.class);

        var dataMap = Map.<Class<? extends DataProvider>, Object>of(
                pl.derleta.chess.step.service.provider.game.GameSaveProcessProvider.class, gameSave
        );

        var rankingEntities = List.of(Mockito.mock(GameSaveRankingGlobalEntity.class));
        var rankingGlobal = List.of(Mockito.mock(GameSaveRankingGlobal.class));

        var resultMap = Map.<Class<? extends StepProcessor>, Object>of(
                CloseMonthUpdateRankingGlobalProcessor.class, rankingEntities
        );

        try (MockedStatic<RankingUtils> mocked = Mockito.mockStatic(RankingUtils.class)) {
            // RankingUtils returns null -> no history for player
            mocked.when(() -> RankingUtils.getPlayerHistoryFromGlobal(rankingGlobal, gameSave)).thenReturn(null);
            mocked.when(() -> globalMapper.toModel(rankingEntities.getFirst())).thenReturn(rankingGlobal.getFirst());

            // Act
            var result = processor.processItem(dataMap, resultMap);

            // Assert
            assertThat(result).isNull();
            mocked.verify(() -> RankingUtils.getPlayerHistoryFromGlobal(rankingGlobal, gameSave), times(1));
            verify(mapper, never()).toEntity(any());
        }
    }

    @Test
    void processItem_mapperReturnsNull_returnsNull() {
        // Arrange
        var updater = Mockito.mock(GameSaveRankingHistoryProcessUpdater.class);
        var mapper = Mockito.mock(GameSaveRankingHistoryMapper.class);
        var globalMapper = Mockito.mock(GameSaveRankingGlobalMapper.class);
        var processor = createProcessor(updater, mapper, globalMapper);

        var gameSave = Mockito.mock(GameSave.class);

        var dataMap = Map.<Class<? extends DataProvider>, Object>of(
                pl.derleta.chess.step.service.provider.game.GameSaveProcessProvider.class, gameSave
        );

        var rankingEntities = List.of(Mockito.mock(GameSaveRankingGlobalEntity.class));
        var rankingGlobal = List.of(Mockito.mock(GameSaveRankingGlobal.class));
        var resultMap = Map.<Class<? extends StepProcessor>, Object>of(
                CloseMonthUpdateRankingGlobalProcessor.class, rankingEntities
        );

        var historyModel = Mockito.mock(GameSaveRankingHistory.class);
        try (MockedStatic<RankingUtils> mocked = Mockito.mockStatic(RankingUtils.class)) {
            mocked.when(() -> RankingUtils.getPlayerHistoryFromGlobal(rankingGlobal, gameSave)).thenReturn(historyModel);
            mocked.when(() -> globalMapper.toModel(rankingEntities.getFirst())).thenReturn(rankingGlobal.getFirst());
            // mapper returns null
            when(mapper.toEntity(historyModel)).thenReturn(null);

            // Act
            var result = processor.processItem(dataMap, resultMap);

            // Assert
            assertThat(result).isNull();
            verify(mapper, times(1)).toEntity(historyModel);
        }
    }

    @Test
    void processItem_missingGameSave_throwsIllegalArgumentException() {
        // Arrange
        var updater = Mockito.mock(GameSaveRankingHistoryProcessUpdater.class);
        var mapper = Mockito.mock(GameSaveRankingHistoryMapper.class);
        var globalMapper = Mockito.mock(GameSaveRankingGlobalMapper.class);
        var processor = createProcessor(updater, mapper, globalMapper);

        var dataMap = Map.<Class<? extends DataProvider>, Object>of(); // missing GameSaveProcessProvider
        var resultMap = Map.<Class<? extends StepProcessor>, Object>of(
                CloseMonthUpdateRankingGlobalProcessor.class, List.of()
        );

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> processor.processItem(dataMap, resultMap));
    }

    @Test
    void processItem_missingRankingList_throwsIllegalArgumentException() {
        // Arrange
        var updater = Mockito.mock(GameSaveRankingHistoryProcessUpdater.class);
        var mapper = Mockito.mock(GameSaveRankingHistoryMapper.class);
        var globalMapper = Mockito.mock(GameSaveRankingGlobalMapper.class);
        var processor = createProcessor(updater, mapper, globalMapper);

        var gameSave = Mockito.mock(GameSave.class);

        var dataMap = Map.<Class<? extends DataProvider>, Object>of(
                pl.derleta.chess.step.service.provider.game.GameSaveProcessProvider.class, gameSave
        );

        var resultMap = Map.<Class<? extends StepProcessor>, Object>of(); // missing CloseMonthUpdateRankingGlobalProcessor entry

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> processor.processItem(dataMap, resultMap));
    }
}
