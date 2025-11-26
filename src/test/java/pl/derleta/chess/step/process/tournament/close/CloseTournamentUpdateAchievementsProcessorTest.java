package pl.derleta.chess.step.process.tournament.close;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.derleta.chess.domain.entity.game.save.GameSaveAchievementEntity;
import pl.derleta.chess.domain.model.game.save.GameSaveAchievement;
import pl.derleta.chess.domain.model.game.save.GameSaveMedal;
import pl.derleta.chess.domain.model.game.save.GameSavePlayer;
import pl.derleta.chess.domain.model.game.save.GameSaveTrophy;
import pl.derleta.chess.mapper.game.save.GameSaveAchievementMapper;
import pl.derleta.chess.step.base.domain.model.CountModelData;
import pl.derleta.chess.step.base.domain.model.TournamentAchievementModel;
import pl.derleta.chess.step.base.process.StepProcessor;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.service.provider.game.*;
import pl.derleta.chess.util.GameSaveAchievementUtil;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class CloseTournamentUpdateAchievementsProcessorTest {

    @Mock
    private GameSaveAchievementMapper mapper;

    @InjectMocks
    private CloseTournamentUpdateAchievementsProcessor processor;

    @SuppressWarnings("unchecked")
    private static <T> Class<? extends T> asClass(Class<?> c) {
        return (Class<? extends T>) c;
    }

    @Test
    void processItem_missingRequiredKeys_throwsIllegalArgumentException() {
        // Arrange
        Map<Class<? extends DataProvider>, Object> dataMap = Map.of();
        Map<Class<? extends StepProcessor>, Object> resultMap = Map.of();

        // Act & Assert
        assertThatThrownBy(() -> processor.processList(dataMap, resultMap))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("List<GameSaveAchievement>");
        verifyNoInteractions(mapper);
    }

    @Test
    void processItem_validInputs_updatesTrophyAndMapsToEntity() {
        // Arrange
        int tournamentWins = 10;
        CountModelData countModelData = new CountModelData(tournamentWins);
        GameSaveAchievementEntity achievementEntity = mock(GameSaveAchievementEntity.class);
        List<GameSaveAchievementEntity> achievementsEntities = List.of(achievementEntity);

        List<GameSaveAchievement> achievements = List.of(mock(GameSaveAchievement.class));
        GameSavePlayer gameSavePlayerMock = mock(GameSavePlayer.class);
        List<GameSaveTrophy> trophies = List.of(mock(GameSaveTrophy.class));
        List<GameSaveMedal> previousMedals = List.of(mock(GameSaveMedal.class));
        List<GameSaveMedal> medals = List.of(mock(GameSaveMedal.class));

        TournamentAchievementModel model = new TournamentAchievementModel(gameSavePlayerMock, trophies, previousMedals);

        Map<Class<? extends DataProvider>, Object> dataMap = new java.util.HashMap<>();
        dataMap.put(asClass(GameSavePreviousMedalsProcessProvider.class), previousMedals);
        dataMap.put(asClass(GameSaveGoldTrophyProcessProvider.class), trophies);
        dataMap.put(asClass(GameSavePlayerProcessProvider.class), gameSavePlayerMock);
        dataMap.put(asClass(GameSaveAchievementProcessProvider.class), achievements);
        dataMap.put(asClass(TournamentWinGamesCounterProcessProvider.class), countModelData);

        Map<Class<? extends StepProcessor>, Object> resultMap = new java.util.HashMap<>();
        resultMap.put(asClass(CloseTournamentCreateMedalsProcessor.class), medals);

        try (MockedStatic<GameSaveAchievementUtil> gameSaveAchievementUtilMockedStatic = mockStatic(GameSaveAchievementUtil.class)) {
            GameSaveAchievement updated = mock(GameSaveAchievement.class);
            List<GameSaveAchievement> updatedList = List.of(updated);

            gameSaveAchievementUtilMockedStatic.when(() -> GameSaveAchievementUtil.updateTournamentAchievements(achievements, medals, model, tournamentWins))
                    .thenReturn(updatedList);
            when(mapper.toEntity(updated)).thenReturn(achievementEntity);

            // Act
            List<GameSaveAchievementEntity> result = processor.processList(dataMap, resultMap);

            // Assert
            assertThat(result).isEqualTo(achievementsEntities);
            // or, if you want to check elements:
            assertThat(result).containsExactly(achievementEntity);
            gameSaveAchievementUtilMockedStatic.verify(() -> GameSaveAchievementUtil.updateTournamentAchievements(achievements, medals, model, tournamentWins));
            verify(mapper).toEntity(updated);
        }
    }

    @Test
    void processItem_trophyUtilsThrows_propagates() {
        // Arrange
        int tournamentWins = 10;
        CountModelData countModelData = new CountModelData(tournamentWins);
        List<GameSaveAchievement> achievements = List.of(mock(GameSaveAchievement.class));
        GameSavePlayer gameSavePlayerMock = mock(GameSavePlayer.class);
        List<GameSaveTrophy> trophies = List.of(mock(GameSaveTrophy.class));
        List<GameSaveMedal> previousMedals = List.of(mock(GameSaveMedal.class));
        List<GameSaveMedal> medals = List.of(mock(GameSaveMedal.class));

        TournamentAchievementModel model = new TournamentAchievementModel(gameSavePlayerMock, trophies, previousMedals);

        Map<Class<? extends DataProvider>, Object> dataMap = new java.util.HashMap<>();
        dataMap.put(asClass(GameSavePreviousMedalsProcessProvider.class), previousMedals);
        dataMap.put(asClass(GameSaveGoldTrophyProcessProvider.class), trophies);
        dataMap.put(asClass(GameSavePlayerProcessProvider.class), gameSavePlayerMock);
        dataMap.put(asClass(GameSaveAchievementProcessProvider.class), achievements);
        dataMap.put(asClass(TournamentWinGamesCounterProcessProvider.class), countModelData);

        Map<Class<? extends StepProcessor>, Object> resultMap = new java.util.HashMap<>();
        resultMap.put(asClass(CloseTournamentCreateMedalsProcessor.class), medals);

        RuntimeException ex = new RuntimeException("update fail");
        try (MockedStatic<GameSaveAchievementUtil> gameSaveAchievementUtilMockedStatic = mockStatic(GameSaveAchievementUtil.class)) {
            gameSaveAchievementUtilMockedStatic.when(() -> GameSaveAchievementUtil.updateTournamentAchievements(achievements, medals, model, tournamentWins))
                    .thenThrow(ex);

            // Act & Assert
            assertThatThrownBy(() -> processor.processList(dataMap, resultMap))
                    .isSameAs(ex);
            gameSaveAchievementUtilMockedStatic.verify(() -> GameSaveAchievementUtil.updateTournamentAchievements(achievements, medals, model, tournamentWins));
            verifyNoInteractions(mapper);
        }
    }

    @Test
    void processItem_mapperThrows_propagates() {
        // Arrange
        int tournamentWins = 10;
        CountModelData countModelData = new CountModelData(tournamentWins);

        List<GameSaveAchievement> achievements = List.of(mock(GameSaveAchievement.class));
        GameSavePlayer gameSavePlayerMock = mock(GameSavePlayer.class);
        List<GameSaveTrophy> trophies = List.of(mock(GameSaveTrophy.class));
        List<GameSaveMedal> previousMedals = List.of(mock(GameSaveMedal.class));
        List<GameSaveMedal> medals = List.of(mock(GameSaveMedal.class));

        TournamentAchievementModel model = new TournamentAchievementModel(gameSavePlayerMock, trophies, previousMedals);

        Map<Class<? extends DataProvider>, Object> dataMap = new java.util.HashMap<>();
        dataMap.put(asClass(GameSavePreviousMedalsProcessProvider.class), previousMedals);
        dataMap.put(asClass(GameSaveGoldTrophyProcessProvider.class), trophies);
        dataMap.put(asClass(GameSavePlayerProcessProvider.class), gameSavePlayerMock);
        dataMap.put(asClass(GameSaveAchievementProcessProvider.class), achievements);
        dataMap.put(asClass(TournamentWinGamesCounterProcessProvider.class), countModelData);

        Map<Class<? extends StepProcessor>, Object> resultMap = new java.util.HashMap<>();
        resultMap.put(asClass(CloseTournamentCreateMedalsProcessor.class), medals);

        RuntimeException ex = new RuntimeException("map fail");
        try (MockedStatic<GameSaveAchievementUtil> gameSaveAchievementUtilMockedStatic = mockStatic(GameSaveAchievementUtil.class)) {
            GameSaveAchievement updated = mock(GameSaveAchievement.class);
            List<GameSaveAchievement> updatedList = List.of(updated);

            gameSaveAchievementUtilMockedStatic.when(() -> GameSaveAchievementUtil.updateTournamentAchievements(achievements, medals, model, tournamentWins))
                    .thenReturn(updatedList);
            when(mapper.toEntity(updated)).thenThrow(ex);

            // Act & Assert
            assertThatThrownBy(() -> processor.processList(dataMap, resultMap))
                    .isSameAs(ex);
            gameSaveAchievementUtilMockedStatic.verify(() -> GameSaveAchievementUtil.updateTournamentAchievements(achievements, medals, model, tournamentWins));
            verify(mapper).toEntity(updated);
        }
    }
}
