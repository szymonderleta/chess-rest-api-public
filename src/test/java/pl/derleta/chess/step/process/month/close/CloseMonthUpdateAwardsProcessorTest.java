package pl.derleta.chess.step.process.month.close;

import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import pl.derleta.chess.domain.entity.game.save.GameSaveAwardEntity;
import pl.derleta.chess.domain.entity.game.save.GameSaveRankingSeasonEntity;
import pl.derleta.chess.domain.model.game.Game;
import pl.derleta.chess.domain.model.game.save.GameSaveAward;
import pl.derleta.chess.domain.model.game.save.GameSaveMedal;
import pl.derleta.chess.domain.model.game.save.GameSaveRankingSeason;
import pl.derleta.chess.domain.model.game.save.GameSaveSeason;
import pl.derleta.chess.mapper.game.save.GameSaveAwardMapper;
import pl.derleta.chess.mapper.game.save.GameSaveRankingSeasonMapper;
import pl.derleta.chess.step.base.domain.model.MonthAwardModel;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.service.provider.game.*;
import pl.derleta.chess.step.service.provider.season.SeasonTournamentProcessProvider;
import pl.derleta.chess.step.service.updater.game.GameSaveAwardProcessUpdater;
import pl.derleta.chess.util.AwardUtils;

import java.sql.Timestamp;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;


class CloseMonthUpdateAwardsProcessorTest {

    @Test
    void processList_withValidData_returnsMappedEntities() {
        // Arrange
        GameSaveAwardProcessUpdater updater = mock(GameSaveAwardProcessUpdater.class);
        GameSaveAwardMapper awardMapper = mock(GameSaveAwardMapper.class);
        GameSaveRankingSeasonMapper rankingSeasonMapper = mock(GameSaveRankingSeasonMapper.class);
        CloseMonthUpdateAwardsProcessor processor = new CloseMonthUpdateAwardsProcessor(updater, awardMapper, rankingSeasonMapper);

        // Create minimal valid inputs for required maps
        GameSaveSeason season = new GameSaveSeason(UUID.randomUUID(), null, "S", null, 2025, null, new Timestamp(System.currentTimeMillis()), new Timestamp(System.currentTimeMillis()));
        List<GameSaveMedal> medals = List.of(mock(GameSaveMedal.class));
        List<Game> blackWins = List.of(mock(Game.class));
        List<Game> checkmateWins = List.of(mock(Game.class));
        List<Game> swissWins = List.of(mock(Game.class));
        List<GameSaveAward> currentAwards = List.of(mock(GameSaveAward.class));

        GameSaveRankingSeasonEntity rankingEntity = new GameSaveRankingSeasonEntity();
        rankingEntity.setId(UUID.randomUUID());
        rankingEntity.setGameSaveId(UUID.randomUUID());
        rankingEntity.setRankingId(1);
        rankingEntity.setWins(1);
        rankingEntity.setDraws(0);
        rankingEntity.setLoses(0);
        rankingEntity.setPoints(500);
        rankingEntity.setCreatedAt(new Timestamp(System.currentTimeMillis()));
        rankingEntity.setUpdatedAt(new Timestamp(System.currentTimeMillis()));
        List<GameSaveRankingSeasonEntity> rankingEntities = List.of(rankingEntity);

        // Build maps expected by processList
        Map<Class<? extends DataProvider>, Object> dataMap = new HashMap<>();
        dataMap.put(AwardTrophyScoresProcessProvider.class, medals);
        dataMap.put(AwardBlackWinsGamesProcessProvider.class, blackWins);
        dataMap.put(AwardCheckmateWinsGamesProcessProvider.class, checkmateWins);
        dataMap.put(AwardSwissWinsGamesProcessProvider.class, swissWins);
        dataMap.put(SeasonGameSaveAwardProcessProvider.class, currentAwards);
        // Note: GameSaveSeasonProcessProvider is not used by processList for season retrieval

        @SuppressWarnings("rawtypes")
        Map<Class, Object> resultMap = new HashMap<>();
        resultMap.put(SeasonTournamentProcessProvider.class, season);
        resultMap.put(CloseMonthUpdateRankingSeasonProcessor.class, rankingEntities);

        // Prepare mapper and static award utils behavior
        when(rankingSeasonMapper.toModel(any(GameSaveRankingSeasonEntity.class)))
                .thenReturn(new GameSaveRankingSeason(UUID.randomUUID(), UUID.randomUUID(), 1, null, 1, 0, 500, 0, 0, 1.0f, 1, 0, 0, new Timestamp(System.currentTimeMillis()), new Timestamp(System.currentTimeMillis())));

        GameSaveAward award1 = mock(GameSaveAward.class);
        GameSaveAward award2 = mock(GameSaveAward.class);
        GameSaveAwardEntity entity1 = new GameSaveAwardEntity();
        GameSaveAwardEntity entity2 = new GameSaveAwardEntity();

        when(awardMapper.toEntity(award1)).thenReturn(entity1);
        when(awardMapper.toEntity(award2)).thenReturn(entity2);

        List<GameSaveAward> computedAwards = List.of(award1, award2);

        try (MockedStatic<AwardUtils> awardUtils = mockStatic(AwardUtils.class)) {
            awardUtils.when(() -> AwardUtils.updateAwards(anyList(), any(MonthAwardModel.class)))
                    .thenReturn(computedAwards);

            // Act
            @SuppressWarnings({"rawtypes", "unchecked"})
            List<GameSaveAwardEntity> result = processor.processList(dataMap, (Map) resultMap);

            // Assert
            assertNotNull(result);
            assertEquals(2, result.size());
            assertSame(entity1, result.get(0));
            assertSame(entity2, result.get(1));
            verify(rankingSeasonMapper, times(1)).toModel(any(GameSaveRankingSeasonEntity.class));
            verify(awardMapper, times(1)).toEntity(award1);
            verify(awardMapper, times(1)).toEntity(award2);
        }
    }

    @Test
    void processList_withEmptyAwardsList_returnsEmptyEntities() {
        // Arrange
        GameSaveAwardProcessUpdater updater = mock(GameSaveAwardProcessUpdater.class);
        GameSaveAwardMapper awardMapper = mock(GameSaveAwardMapper.class);
        GameSaveRankingSeasonMapper rankingSeasonMapper = mock(GameSaveRankingSeasonMapper.class);
        CloseMonthUpdateAwardsProcessor processor = new CloseMonthUpdateAwardsProcessor(updater, awardMapper, rankingSeasonMapper);

        GameSaveSeason season = new GameSaveSeason(UUID.randomUUID(), null, "S", null, 2025, null, new Timestamp(System.currentTimeMillis()), new Timestamp(System.currentTimeMillis()));
        Map<Class<? extends DataProvider>, Object> dataMap = new HashMap<>();
        dataMap.put(AwardTrophyScoresProcessProvider.class, List.of(mock(GameSaveMedal.class)));
        dataMap.put(AwardBlackWinsGamesProcessProvider.class, List.of(mock(Game.class)));
        dataMap.put(AwardCheckmateWinsGamesProcessProvider.class, List.of(mock(Game.class)));
        dataMap.put(AwardSwissWinsGamesProcessProvider.class, List.of(mock(Game.class)));
        dataMap.put(SeasonGameSaveAwardProcessProvider.class, List.of(mock(GameSaveAward.class))); // provide one to satisfy typed list guard

        @SuppressWarnings("rawtypes")
        Map<Class, Object> resultMap = new HashMap<>();
        resultMap.put(SeasonTournamentProcessProvider.class, season);
        resultMap.put(CloseMonthUpdateRankingSeasonProcessor.class, List.of(createRankingSeasonEntity()));

        when(rankingSeasonMapper.toModel(any(GameSaveRankingSeasonEntity.class)))
                .thenReturn(new GameSaveRankingSeason(UUID.randomUUID(), UUID.randomUUID(), 1, null, 1, 0, 500, 0, 0, 1.0f, 1, 0, 0, new Timestamp(System.currentTimeMillis()), new Timestamp(System.currentTimeMillis())));

        try (MockedStatic<AwardUtils> awardUtils = mockStatic(AwardUtils.class)) {
            awardUtils.when(() -> AwardUtils.updateAwards(anyList(), any(MonthAwardModel.class)))
                    .thenReturn(Collections.emptyList());

            // Act
            @SuppressWarnings({"rawtypes", "unchecked"})
            List<GameSaveAwardEntity> result = processor.processList(dataMap, (Map) resultMap);

            // Assert
            assertNotNull(result);
            assertTrue(result.isEmpty());
            verifyNoInteractions(awardMapper); // nothing to map to entity
        }
    }

    @Test
    @SuppressWarnings({"unchecked", "rawtypes"})
    void processList_withInvalidMap_throwsIllegalArgumentException() {
        // Arrange
        GameSaveAwardProcessUpdater updater = mock(GameSaveAwardProcessUpdater.class);
        CloseMonthUpdateAwardsProcessor processor = new CloseMonthUpdateAwardsProcessor(updater, mock(GameSaveAwardMapper.class), mock(GameSaveRankingSeasonMapper.class));

        GameSaveSeason season = new GameSaveSeason(UUID.randomUUID(), null, "S", null, 2025, null, new Timestamp(System.currentTimeMillis()), new Timestamp(System.currentTimeMillis()));
        Map<Class<? extends DataProvider>, Object> dataMap = new HashMap<>();
        // Provide an empty list for a required key to trigger AStepProcessor.getTypedList guard
        dataMap.put(AwardTrophyScoresProcessProvider.class, List.of());

        Map<Class, Object> resultMap = new HashMap<>();
        resultMap.put(SeasonTournamentProcessProvider.class, season);
        resultMap.put(CloseMonthUpdateRankingSeasonProcessor.class, List.of(createRankingSeasonEntity()));

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> processor.processList(dataMap, (Map) resultMap));
    }

    @Test
    void processList_withRankingSeasonMapping_mapperInvokedForEachEntity() {
        // Arrange
        GameSaveAwardProcessUpdater updater = mock(GameSaveAwardProcessUpdater.class);
        GameSaveAwardMapper awardMapper = mock(GameSaveAwardMapper.class);
        GameSaveRankingSeasonMapper rankingSeasonMapper = mock(GameSaveRankingSeasonMapper.class);
        CloseMonthUpdateAwardsProcessor processor = new CloseMonthUpdateAwardsProcessor(updater, awardMapper, rankingSeasonMapper);

        GameSaveSeason season = new GameSaveSeason(UUID.randomUUID(), null, "S", null, 2025, null, new Timestamp(System.currentTimeMillis()), new Timestamp(System.currentTimeMillis()));

        Map<Class<? extends DataProvider>, Object> dataMap = new HashMap<>();
        dataMap.put(AwardTrophyScoresProcessProvider.class, List.of(mock(GameSaveMedal.class)));
        dataMap.put(AwardBlackWinsGamesProcessProvider.class, List.of(mock(Game.class)));
        dataMap.put(AwardCheckmateWinsGamesProcessProvider.class, List.of(mock(Game.class)));
        dataMap.put(AwardSwissWinsGamesProcessProvider.class, List.of(mock(Game.class)));
        dataMap.put(SeasonGameSaveAwardProcessProvider.class, List.of(mock(GameSaveAward.class)));

        List<GameSaveRankingSeasonEntity> rankingEntities = List.of(createRankingSeasonEntity(), createRankingSeasonEntity());

        @SuppressWarnings("rawtypes")
        Map<Class, Object> resultMap = new HashMap<>();
        resultMap.put(SeasonTournamentProcessProvider.class, season);
        resultMap.put(CloseMonthUpdateRankingSeasonProcessor.class, rankingEntities);

        when(rankingSeasonMapper.toModel(any(GameSaveRankingSeasonEntity.class)))
                .thenReturn(new GameSaveRankingSeason(UUID.randomUUID(), UUID.randomUUID(), 1, null, 1, 0, 500, 0, 0, 1.0f, 1, 0, 0, new Timestamp(System.currentTimeMillis()), new Timestamp(System.currentTimeMillis())));

        try (MockedStatic<AwardUtils> awardUtils = mockStatic(AwardUtils.class)) {
            awardUtils.when(() -> AwardUtils.updateAwards(anyList(), any(MonthAwardModel.class)))
                    .thenReturn(List.of());

            // Act
            @SuppressWarnings({"rawtypes", "unchecked"})
            List<GameSaveAwardEntity> result = processor.processList(dataMap, (Map) resultMap);

            // Assert
            assertNotNull(result);
            assertTrue(result.isEmpty());
            verify(rankingSeasonMapper, times(rankingEntities.size())).toModel(any(GameSaveRankingSeasonEntity.class));
        }
    }

    // Helpers
    private static GameSaveRankingSeasonEntity createRankingSeasonEntity() {
        GameSaveRankingSeasonEntity e = new GameSaveRankingSeasonEntity();
        e.setId(UUID.randomUUID());
        e.setGameSaveId(UUID.randomUUID());
        e.setRankingId(1);
        e.setWins(0);
        e.setDraws(0);
        e.setLoses(0);
        e.setPoints(500);
        e.setCreatedAt(new Timestamp(System.currentTimeMillis()));
        e.setUpdatedAt(new Timestamp(System.currentTimeMillis()));
        return e;
    }
}
