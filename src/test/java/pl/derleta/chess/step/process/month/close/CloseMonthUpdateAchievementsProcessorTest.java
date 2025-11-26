package pl.derleta.chess.step.process.month.close;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.derleta.chess.domain.entity.game.save.GameSaveAchievementCounterEntity;
import pl.derleta.chess.domain.entity.game.save.GameSaveAchievementEntity;
import pl.derleta.chess.domain.entity.game.save.id.GameSaveAchievementCounterId;
import pl.derleta.chess.domain.model.game.Game;
import pl.derleta.chess.domain.model.game.save.*;
import pl.derleta.chess.mapper.game.save.GameSaveAchievementCounterMapper;
import pl.derleta.chess.mapper.game.save.GameSaveAchievementMapper;
import pl.derleta.chess.step.base.process.StepProcessor;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.service.provider.game.GameSaveAchievementProcessProvider;
import pl.derleta.chess.step.service.provider.game.GameSaveProcessProvider;
import pl.derleta.chess.step.service.provider.game.MonthlyPlayerGamesProcessProvider;
import pl.derleta.chess.step.service.updater.game.GameSaveAchievementProcessUpdater;
import pl.derleta.chess.util.GameSaveAchievementUtil;

import java.sql.Timestamp;
import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class CloseMonthUpdateAchievementsProcessorTest {

    @Mock
    @SuppressWarnings("unused")
    private GameSaveAchievementProcessUpdater updater;

    @Mock
    private GameSaveAchievementMapper mapper;

    @Mock
    private GameSaveAchievementCounterMapper counterMapper;

    @InjectMocks
    private CloseMonthUpdateAchievementsProcessor processor;

    @Test
    void processList_validInputs_mapsUpdatedAchievements() {
        // Arrange
        UUID gsId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();
        GameSave gameSave = new GameSave(gsId, "GS", playerId, 123L, null, new java.sql.Date(System.currentTimeMillis()), 2025, 10, null, 0.0f, new Timestamp(System.currentTimeMillis()), new Timestamp(System.currentTimeMillis()));

        List<GameSaveAchievement> achievements = List.of(mock(GameSaveAchievement.class));
        List<Game> games = List.of(mock(Game.class));

        GameSaveRankingSeason seasonRanking = mock(GameSaveRankingSeason.class);
        List<GameSaveRankingSeason> ranking = List.of(seasonRanking);
        GameSaveRankingHistory history = mock(GameSaveRankingHistory.class);

        GameSaveAchievementCounterEntity c1 = new GameSaveAchievementCounterEntity();
        GameSaveAchievementCounterId id1 = new GameSaveAchievementCounterId();
        id1.setAchievementId(87);
        id1.setGameSaveId(gsId);
        c1.setId(id1);
        c1.setValue(1.0);
        c1.setCreatedAt(new Timestamp(System.currentTimeMillis()));
        c1.setUpdatedAt(new Timestamp(System.currentTimeMillis()));

        GameSaveAchievementCounter counterModel = new GameSaveAchievementCounter(87, gsId, 1.0, c1.getCreatedAt(), c1.getUpdatedAt());
        when(counterMapper.toModel(c1)).thenReturn(counterModel);

        Map<Class<? extends DataProvider>, Object> dataMap = Map.of(
                GameSaveProcessProvider.class, gameSave,
                GameSaveAchievementProcessProvider.class, achievements,
                MonthlyPlayerGamesProcessProvider.class, games
        );
        Map<Class<? extends StepProcessor>, Object> resultMap = Map.of(
                CloseMonthUpdateRankingSeasonProcessor.class, ranking,
                CloseMonthUpdateRankingHistoryProcessor.class, history,
                CloseMonthUpdateAchievementCountersProcessor.class, List.of(c1)
        );

        GameSaveAchievement updated = mock(GameSaveAchievement.class);
        GameSaveAchievementEntity mappedEntity = mock(GameSaveAchievementEntity.class);

        try (MockedStatic<GameSaveAchievementUtil> util = mockStatic(GameSaveAchievementUtil.class)) {
            util.when(() -> GameSaveAchievementUtil.updateMonthAchievements(eq(achievements), any()))
                    .thenReturn(List.of(updated));
            when(mapper.toEntity(updated)).thenReturn(mappedEntity);

            // Act
            List<GameSaveAchievementEntity> result = processor.processList(dataMap, resultMap);

            // Assert
            assertThat(result).hasSize(1);
            assertThat(result.getFirst()).isSameAs(mappedEntity);
            verify(mapper, times(1)).toEntity(updated);
            util.verify(() -> GameSaveAchievementUtil.updateMonthAchievements(eq(achievements), any()));
        }
    }

    @Test
    void processList_missingGameSave_throwsIllegalArgumentException() {
        // Arrange
        Map<Class<? extends DataProvider>, Object> dataMap = Map.of(
                GameSaveAchievementProcessProvider.class, List.of(),
                MonthlyPlayerGamesProcessProvider.class, List.of()
        );
        Map<Class<? extends StepProcessor>, Object> resultMap = Map.of(
                CloseMonthUpdateRankingSeasonProcessor.class, List.of(),
                CloseMonthUpdateAchievementCountersProcessor.class, List.of()
        );

        // Act & Assert
        assertThatThrownBy(() -> processor.processList(dataMap, resultMap))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("GameSave");
    }

    @Test
    void processList_missingRanking_throwsIllegalArgumentException() {
        // Arrange
        UUID gsId = UUID.randomUUID();
        GameSave gameSave = new GameSave(gsId, "GS", UUID.randomUUID(), 123L, null, new java.sql.Date(System.currentTimeMillis()), 2025, 10, null, 0.0f, new Timestamp(System.currentTimeMillis()), new Timestamp(System.currentTimeMillis()));
        Map<Class<? extends DataProvider>, Object> dataMap = Map.of(
                GameSaveProcessProvider.class, gameSave,
                GameSaveAchievementProcessProvider.class, List.of(),
                MonthlyPlayerGamesProcessProvider.class, List.of()
        );
        Map<Class<? extends StepProcessor>, Object> resultMap = Map.of(
                CloseMonthUpdateAchievementCountersProcessor.class, List.of()
        );

        // Act & Assert
        assertThatThrownBy(() -> processor.processList(dataMap, resultMap))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("List<GameSaveAchievement>");
    }

    @Test
    void processList_buildsModel_passedToUtil() {
        // Arrange
        UUID gsId = UUID.randomUUID();
        UUID gameSavePlayerId = UUID.randomUUID();
        Timestamp now = new Timestamp(System.currentTimeMillis());
        GameSave gameSave = new GameSave(gsId, "GS", gameSavePlayerId, 456L, null, new java.sql.Date(System.currentTimeMillis()), 2025, 10, null, 0.0f, now, now);

        GameSaveRankingSeason seasonRanking = new GameSaveRankingSeason(UUID.randomUUID(), gsId, 1, mock(GameSavePlayer.class), 1, 0, 100, 0, 0, 0.0f, 0, 0, 0, now, now);
        List<GameSaveRankingSeason> ranking = List.of(seasonRanking);
        GameSaveRankingHistory history = new GameSaveRankingHistory(UUID.randomUUID(), gsId, 456L, new java.sql.Date(System.currentTimeMillis()), 10, 100, 0.5f, 10, 5, 5, now, now);
        List<Game> games = List.of(mock(Game.class), mock(Game.class));

        GameSaveAchievementCounterEntity c1 = new GameSaveAchievementCounterEntity();
        GameSaveAchievementCounterId id1 = new GameSaveAchievementCounterId();
        id1.setAchievementId(87);
        id1.setGameSaveId(gsId);
        c1.setId(id1);
        c1.setValue(3.0);
        c1.setCreatedAt(now);
        c1.setUpdatedAt(now);

        when(counterMapper.toModel(c1)).thenReturn(new GameSaveAchievementCounter(87, gsId, 3.0, now, now));

        List<GameSaveAchievement> achievements = List.of(mock(GameSaveAchievement.class));
        GameSaveAchievement updated = mock(GameSaveAchievement.class);
        GameSaveAchievementEntity mappedEntity = mock(GameSaveAchievementEntity.class);
        when(mapper.toEntity(updated)).thenReturn(mappedEntity);

        Map<Class<? extends DataProvider>, Object> dataMap = Map.of(
                GameSaveProcessProvider.class, gameSave,
                GameSaveAchievementProcessProvider.class, achievements,
                MonthlyPlayerGamesProcessProvider.class, games
        );
        Map<Class<? extends StepProcessor>, Object> resultMap = Map.of(
                CloseMonthUpdateRankingSeasonProcessor.class, ranking,
                CloseMonthUpdateRankingHistoryProcessor.class, history,
                CloseMonthUpdateAchievementCountersProcessor.class, List.of(c1)
        );

        final List<pl.derleta.chess.step.base.domain.model.MonthAchievementModel> captured = new ArrayList<>();

        try (MockedStatic<GameSaveAchievementUtil> util = mockStatic(GameSaveAchievementUtil.class)) {
            util.when(() -> GameSaveAchievementUtil.updateMonthAchievements(eq(achievements), any()))
                    .thenAnswer(inv -> {
                        pl.derleta.chess.step.base.domain.model.MonthAchievementModel m = inv.getArgument(1);
                        captured.add(m);
                        return List.of(updated);
                    });

            // Act
            List<GameSaveAchievementEntity> result = processor.processList(dataMap, resultMap);

            // Assert
            assertThat(result).hasSize(1);
            assertThat(captured).hasSize(1);
            var model = captured.getFirst();
            // Verify all parts of the model match what we provided
            assertThat(model.gameSave()).isEqualTo(gameSave);
            assertThat(model.rankingSeasons()).containsExactlyElementsOf(ranking);
            assertThat(model.lastHistoryRanking()).isEqualTo(history);
            assertThat(model.games()).containsExactlyElementsOf(games);
            // Counter-mapper must be used to transform entities into models
            assertThat(model.getCounterValue(87)).isEqualTo(3.0);
            verify(counterMapper, times(1)).toModel(c1);
        }
    }
}
