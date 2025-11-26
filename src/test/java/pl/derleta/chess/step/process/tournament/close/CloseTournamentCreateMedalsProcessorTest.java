package pl.derleta.chess.step.process.tournament.close;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.derleta.chess.domain.entity.game.save.GameSaveMedalEntity;
import pl.derleta.chess.domain.model.game.save.GameSaveMedal;
import pl.derleta.chess.domain.model.season.SeasonGroupPlayer;
import pl.derleta.chess.mapper.game.save.GameSaveMedalMapper;
import pl.derleta.chess.step.base.process.StepProcessor;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.service.provider.season.TournamentMedalCandidatesProcessProvider;
import pl.derleta.chess.step.service.updater.game.GameSaveMedalProcessUpdater;
import pl.derleta.chess.util.tournament.MedalUtils;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class CloseTournamentCreateMedalsProcessorTest {

    @Mock
    @SuppressWarnings("unused")
    private GameSaveMedalProcessUpdater updater;

    @Mock
    private GameSaveMedalMapper mapper;

    @InjectMocks
    private CloseTournamentCreateMedalsProcessor processor;

    @SuppressWarnings("unchecked")
    private static <T> Class<? extends T> asClass(Class<?> c) {
        return (Class<? extends T>) c;
    }

    @Test
    void processList_missingCandidatesKey_throwsIllegalArgumentException() {
        // Arrange
        Map<Class<? extends DataProvider>, Object> dataMap = Map.of();
        Map<Class<? extends StepProcessor>, Object> resultMap = Map.of();

        // Act & Assert
        assertThatThrownBy(() -> processor.processList(dataMap, resultMap))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("List<SeasonGroupPlayer>");
        verifyNoInteractions(mapper);
    }

    @Test
    void processList_validCandidates_mapsToEntities() {
        // Arrange
        SeasonGroupPlayer c1 = mock(SeasonGroupPlayer.class);
        SeasonGroupPlayer c2 = mock(SeasonGroupPlayer.class);
        List<SeasonGroupPlayer> candidates = List.of(c1, c2);

        Map<Class<? extends DataProvider>, Object> dataMap = Map.of();

        Map<Class<? extends StepProcessor>, Object> resultMap = new java.util.HashMap<>();
        resultMap.put(asClass(TournamentMedalCandidatesProcessProvider.class), candidates);

        GameSaveMedal m1 = mock(GameSaveMedal.class);
        GameSaveMedal m2 = mock(GameSaveMedal.class);
        GameSaveMedalEntity e1 = mock(GameSaveMedalEntity.class);
        GameSaveMedalEntity e2 = mock(GameSaveMedalEntity.class);

        try (MockedStatic<MedalUtils> medalUtils = mockStatic(MedalUtils.class)) {
            medalUtils.when(() -> MedalUtils.findMedalists(candidates))
                    .thenReturn(List.of(m1, m2));
            when(mapper.toEntity(m1)).thenReturn(e1);
            when(mapper.toEntity(m2)).thenReturn(e2);

            // Act
            List<GameSaveMedalEntity> result = processor.processList(dataMap, resultMap);

            // Assert
            assertThat(result).containsExactly(e1, e2);
            medalUtils.verify(() -> MedalUtils.findMedalists(candidates));
            verify(mapper).toEntity(m1);
            verify(mapper).toEntity(m2);
        }
    }

    @Test
    void processList_medalUtilsReturnsEmpty_returnsEmptyList() {
        // Arrange
        SeasonGroupPlayer c1 = mock(SeasonGroupPlayer.class);
        List<SeasonGroupPlayer> candidates = List.of(c1); // must be non-empty for getTypedList

        Map<Class<? extends DataProvider>, Object> dataMap = Map.of();

        Map<Class<? extends StepProcessor>, Object> resultMap = new java.util.HashMap<>();
        resultMap.put(asClass(TournamentMedalCandidatesProcessProvider.class), candidates);

        try (MockedStatic<MedalUtils> medalUtils = mockStatic(MedalUtils.class)) {
            medalUtils.when(() -> MedalUtils.findMedalists(candidates))
                    .thenReturn(List.of());

            // Act
            List<GameSaveMedalEntity> result = processor.processList(dataMap, resultMap);

            // Assert
            assertThat(result).isEmpty();
            medalUtils.verify(() -> MedalUtils.findMedalists(candidates));
            verifyNoInteractions(mapper);
        }
    }

    @Test
    void processList_medalUtilsThrows_propagatesException() {
        // Arrange
        SeasonGroupPlayer c1 = mock(SeasonGroupPlayer.class);
        List<SeasonGroupPlayer> candidates = List.of(c1);

        Map<Class<? extends DataProvider>, Object> dataMap = Map.of();

        Map<Class<? extends StepProcessor>, Object> resultMap = new java.util.HashMap<>();
        resultMap.put(asClass(TournamentMedalCandidatesProcessProvider.class), candidates);

        RuntimeException ex = new RuntimeException("medal fail");

        try (MockedStatic<MedalUtils> medalUtils = mockStatic(MedalUtils.class)) {
            medalUtils.when(() -> MedalUtils.findMedalists(candidates))
                    .thenThrow(ex);

            // Act & Assert
            assertThatThrownBy(() -> processor.processList(dataMap, resultMap))
                    .isSameAs(ex);
            medalUtils.verify(() -> MedalUtils.findMedalists(candidates));
            verifyNoInteractions(mapper);
        }
    }

    @Test
    void processList_mapperThrows_propagatesException() {
        // Arrange
        SeasonGroupPlayer c1 = mock(SeasonGroupPlayer.class);
        List<SeasonGroupPlayer> candidates = List.of(c1);

        Map<Class<? extends DataProvider>, Object> dataMap = Map.of();

        Map<Class<? extends StepProcessor>, Object> resultMap = new java.util.HashMap<>();
        resultMap.put(asClass(TournamentMedalCandidatesProcessProvider.class), candidates);

        GameSaveMedal m1 = mock(GameSaveMedal.class);
        RuntimeException ex = new RuntimeException("map fail");

        try (MockedStatic<MedalUtils> medalUtils = mockStatic(MedalUtils.class)) {
            medalUtils.when(() -> MedalUtils.findMedalists(candidates))
                    .thenReturn(List.of(m1));
            when(mapper.toEntity(m1)).thenThrow(ex);

            // Act & Assert
            assertThatThrownBy(() -> processor.processList(dataMap, resultMap))
                    .isSameAs(ex);
            medalUtils.verify(() -> MedalUtils.findMedalists(candidates));
            verify(mapper).toEntity(m1);
        }
    }

    @Test
    void processList_emptyCandidatesList_throwsIllegalArgumentException() {
        // Arrange
        List<SeasonGroupPlayer> candidates = List.of();

        Map<Class<? extends DataProvider>, Object> dataMap = Map.of();

        Map<Class<? extends StepProcessor>, Object> resultMap = new java.util.HashMap<>();
        resultMap.put(asClass(TournamentMedalCandidatesProcessProvider.class), candidates);

        // Act & Assert
        assertThatThrownBy(() -> processor.processList(dataMap, resultMap))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("List<SeasonGroupPlayer>");
        verifyNoInteractions(mapper);
    }
}
