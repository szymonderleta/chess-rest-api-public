package pl.derleta.chess.step.process.tournament.close;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.derleta.chess.domain.entity.game.save.GameSaveChessTitleEntity;
import pl.derleta.chess.domain.model.game.save.GameSaveChessTitle;
import pl.derleta.chess.domain.model.season.SeasonGroupPlayer;
import pl.derleta.chess.domain.model.temp.TempTournamentPhase;
import pl.derleta.chess.mapper.game.save.GameSaveChessTitleMapper;
import pl.derleta.chess.step.base.process.StepProcessor;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.service.provider.game.ChessTitleCandidatesFromTournamentProcessProvider;
import pl.derleta.chess.step.service.provider.template.TempTournamentPhaseProcessProvider;
import pl.derleta.chess.step.service.updater.game.GameSaveChessTitleProcessUpdater;
import pl.derleta.chess.util.ChessTitlesUtil;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class CloseTournamentCreateChessTitlesProcessorTest {

    @Mock
    @SuppressWarnings("unused")
    private GameSaveChessTitleProcessUpdater updater;

    @Mock
    private GameSaveChessTitleMapper mapper;

    @InjectMocks
    private CloseTournamentCreateChessTitlesProcessor processor;

    @Mock
    private SeasonGroupPlayer candidate1, candidate2;

    @Mock
    private GameSaveChessTitleEntity entity1;

    @Test
    void processList_withValidTitlesAndCandidates_mapsToEntities() {
        // Arrange
        GameSaveChessTitle gameSaveChessTitle1 = mock(GameSaveChessTitle.class);
        List<SeasonGroupPlayer> candidates = List.of(candidate1, candidate2);
        List<TempTournamentPhase> tempPhases = List.of(mock(TempTournamentPhase.class));
        Map<Class<? extends DataProvider>, Object> dataMap = Map.of(
                ChessTitleCandidatesFromTournamentProcessProvider.class, candidates,
                TempTournamentPhaseProcessProvider.class, tempPhases
        );
        Map<Class<? extends StepProcessor>, Object> resultMap = Map.of();

        // Mock util and mapper
        try (var mocked = mockStatic(ChessTitlesUtil.class)) {
            mocked.when(() -> ChessTitlesUtil.getNewTournamentChessTitles(candidates, tempPhases))
                    .thenReturn(List.of(gameSaveChessTitle1));
            when(mapper.toEntity(gameSaveChessTitle1)).thenReturn(entity1);

            // Act
            List<GameSaveChessTitleEntity> result = processor.processList(dataMap, resultMap);

            // Assert
            assertThat(result).containsExactly(entity1);
            verify(mapper).toEntity(gameSaveChessTitle1);
        }
    }

    @Test
    void processList_withEmptyCandidates_throwsIllegalArgumentException() {
        // Arrange
        List<SeasonGroupPlayer> candidates = List.of();
        List<TempTournamentPhase> tempPhases = List.of(mock(TempTournamentPhase.class));

        Map<Class<? extends DataProvider>, Object> dataMap = Map.of(
                ChessTitleCandidatesFromTournamentProcessProvider.class, candidates,
                TempTournamentPhaseProcessProvider.class, tempPhases
        );
        Map<Class<? extends StepProcessor>, Object> resultMap = Map.of();

        try (var mocked = mockStatic(ChessTitlesUtil.class)) {
            mocked.when(() -> ChessTitlesUtil.getNewTournamentChessTitles(candidates, tempPhases)).thenReturn(List.of());

            // Act & Assert
            assertThatThrownBy(() -> processor.processList(dataMap, resultMap))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("List<SeasonGroupPlayer>");
        }
    }

    @Test
    void processList_withMissingCandidatesKey_throwsIllegalArgumentException() {
        // Arrange
        List<TempTournamentPhase> tempPhases = List.of(mock(TempTournamentPhase.class));
        Map<Class<? extends DataProvider>, Object> dataMap = Map.of(TempTournamentPhaseProcessProvider.class, tempPhases);
        Map<Class<? extends StepProcessor>, Object> resultMap = Map.of();

        // Act & Assert
        assertThatThrownBy(() -> processor.processList(dataMap, resultMap))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("List<SeasonGroupPlayer>");
    }

    @Test
    void processList_withMissingTempPhaseKey_throwsIllegalArgumentException() {
        // Arrange
        List<SeasonGroupPlayer> candidates = List.of(candidate1);
        Map<Class<? extends DataProvider>, Object> dataMap = Map.of(ChessTitleCandidatesFromTournamentProcessProvider.class, candidates);
        Map<Class<? extends StepProcessor>, Object> resultMap = Map.of();

        // Act & Assert
        assertThatThrownBy(() -> processor.processList(dataMap, resultMap))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("List<TempTournamentPhase>");
    }

}
