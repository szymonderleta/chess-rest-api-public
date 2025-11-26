package pl.derleta.chess.step.process.tournament.close;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.derleta.chess.domain.entity.game.save.GameSaveTrophyEntity;
import pl.derleta.chess.domain.model.game.save.GameSaveTrophy;
import pl.derleta.chess.domain.model.season.SeasonGroupPlayer;
import pl.derleta.chess.mapper.game.save.GameSaveTrophyMapper;
import pl.derleta.chess.step.base.process.StepProcessor;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.service.updater.game.GameProcessUpdater;
import pl.derleta.chess.step.service.updater.game.GameSaveTrophyProcessUpdater;
import pl.derleta.chess.step.service.updater.season.SeasonTournamentPhaseProcessUpdater;
import pl.derleta.chess.util.tournament.TrophyUtils;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class CloseTournamentUpsetTrophyProcessorTest {

    @Mock
    @SuppressWarnings("unused")
    private GameSaveTrophyProcessUpdater updater;

    @Mock
    private GameSaveTrophyMapper mapper;

    @InjectMocks
    private CloseTournamentUpsetTrophyProcessor processor;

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
        assertThatThrownBy(() -> processor.processItem(dataMap, resultMap))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("SeasonGroupPlayer");
        verifyNoInteractions(mapper);
    }

    @Test
    void processItem_validInputs_updatesTrophyAndMapsToEntity() {
        // Arrange
        SeasonGroupPlayer playerScore = mock(SeasonGroupPlayer.class);
        GameSaveTrophy currentTrophy = mock(GameSaveTrophy.class);
        GameSaveTrophy updated = mock(GameSaveTrophy.class);
        GameSaveTrophyEntity entity = mock(GameSaveTrophyEntity.class);

        Map<Class<? extends DataProvider>, Object> dataMap = new java.util.HashMap<>();
        dataMap.put(asClass(SeasonTournamentPhaseProcessUpdater.class), playerScore);

        Map<Class<? extends StepProcessor>, Object> resultMap = new java.util.HashMap<>();
        resultMap.put(asClass(GameProcessUpdater.class), currentTrophy);

        try (MockedStatic<TrophyUtils> trophyUtils = mockStatic(TrophyUtils.class)) {
            trophyUtils.when(() -> TrophyUtils.updateGameSaveTrophy(playerScore, currentTrophy))
                    .thenReturn(updated);
            when(mapper.toEntity(updated)).thenReturn(entity);

            // Act
            GameSaveTrophyEntity result = processor.processItem(dataMap, resultMap);

            // Assert
            assertThat(result).isSameAs(entity);
            trophyUtils.verify(() -> TrophyUtils.updateGameSaveTrophy(playerScore, currentTrophy));
            verify(mapper).toEntity(updated);
        }
    }

    @Test
    void processItem_trophyUtilsThrows_propagates() {
        // Arrange
        SeasonGroupPlayer playerScore = mock(SeasonGroupPlayer.class);
        GameSaveTrophy currentTrophy = mock(GameSaveTrophy.class);

        Map<Class<? extends DataProvider>, Object> dataMap = new java.util.HashMap<>();
        dataMap.put(asClass(SeasonTournamentPhaseProcessUpdater.class), playerScore);

        Map<Class<? extends StepProcessor>, Object> resultMap = new java.util.HashMap<>();
        resultMap.put(asClass(GameProcessUpdater.class), currentTrophy);

        RuntimeException ex = new RuntimeException("update fail");
        try (MockedStatic<TrophyUtils> trophyUtils = mockStatic(TrophyUtils.class)) {
            trophyUtils.when(() -> TrophyUtils.updateGameSaveTrophy(playerScore, currentTrophy))
                    .thenThrow(ex);

            // Act & Assert
            assertThatThrownBy(() -> processor.processItem(dataMap, resultMap))
                    .isSameAs(ex);
            trophyUtils.verify(() -> TrophyUtils.updateGameSaveTrophy(playerScore, currentTrophy));
            verifyNoInteractions(mapper);
        }
    }

    @Test
    void processItem_mapperThrows_propagates() {
        // Arrange
        SeasonGroupPlayer playerScore = mock(SeasonGroupPlayer.class);
        GameSaveTrophy currentTrophy = mock(GameSaveTrophy.class);
        GameSaveTrophy updated = mock(GameSaveTrophy.class);

        Map<Class<? extends DataProvider>, Object> dataMap = new java.util.HashMap<>();
        dataMap.put(asClass(SeasonTournamentPhaseProcessUpdater.class), playerScore);

        Map<Class<? extends StepProcessor>, Object> resultMap = new java.util.HashMap<>();
        resultMap.put(asClass(GameProcessUpdater.class), currentTrophy);

        RuntimeException ex = new RuntimeException("map fail");
        try (MockedStatic<TrophyUtils> trophyUtils = mockStatic(TrophyUtils.class)) {
            trophyUtils.when(() -> TrophyUtils.updateGameSaveTrophy(playerScore, currentTrophy))
                    .thenReturn(updated);
            when(mapper.toEntity(updated)).thenThrow(ex);

            // Act & Assert
            assertThatThrownBy(() -> processor.processItem(dataMap, resultMap))
                    .isSameAs(ex);
            trophyUtils.verify(() -> TrophyUtils.updateGameSaveTrophy(playerScore, currentTrophy));
            verify(mapper).toEntity(updated);
        }
    }

}
