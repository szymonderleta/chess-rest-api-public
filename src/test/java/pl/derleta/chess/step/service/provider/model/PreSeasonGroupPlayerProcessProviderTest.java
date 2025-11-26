package pl.derleta.chess.step.service.provider.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.derleta.chess.domain.model.ModelData;
import pl.derleta.chess.domain.model.game.save.GameSaveSeason;
import pl.derleta.chess.service.game.save.GameSaveRankingGlobalProvider;
import pl.derleta.chess.service.game.save.GameSaveRankingSeasonProvider;
import pl.derleta.chess.service.game.save.GameSaveSeasonProvider;
import pl.derleta.chess.service.season.SeasonGroupPlayerProvider;
import pl.derleta.chess.service.temp.TempTournamentPhaseProvider;
import pl.derleta.chess.step.base.domain.StepDataResult;
import pl.derleta.chess.util.tournament.TournamentUtils;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class PreSeasonGroupPlayerProcessProviderTest {

    @Mock
    private GameSaveSeasonProvider gameSaveSeasonProvider;
    @Mock
    private SeasonGroupPlayerProvider seasonGroupPlayerProvider;
    @Mock
    private GameSaveRankingGlobalProvider gameSaveRankingGlobalProvider;
    @Mock
    private GameSaveRankingSeasonProvider gameSaveRankingSeasonProvider;
    @Mock
    private TempTournamentPhaseProvider tempTournamentPhaseProvider;

    @InjectMocks
    private PreSeasonGroupPlayerProcessProvider provider;

    @Test
    void getDataForProcessor_completedSeasonsZero_returnsMinimalModel() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        GameSaveSeason currentSeason = mock(GameSaveSeason.class);
        when(currentSeason.year()).thenReturn(2024);
        when(gameSaveSeasonProvider.findLastByGameSaveId(gameSaveId)).thenReturn(currentSeason);
        when(gameSaveSeasonProvider.countFinishedByGameSaveId(gameSaveId)).thenReturn(0);
        when(gameSaveRankingGlobalProvider.findAllByGameSaveId(gameSaveId)).thenReturn(List.of());
        when(tempTournamentPhaseProvider.getAll()).thenReturn(List.of());

        // Act
        StepDataResult<? extends ModelData> result = provider.getDataForProcessor(gameSaveId);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getSingle()).isNotNull();
    }

    @Test
    void getDataForProcessor_completedSeasonsOne_returnsLeagueAndRankingSeason() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        GameSaveSeason currentSeason = mock(GameSaveSeason.class);
        when(currentSeason.year()).thenReturn(2023);
        when(currentSeason.id()).thenReturn(UUID.randomUUID());
        when(gameSaveSeasonProvider.findLastByGameSaveId(gameSaveId)).thenReturn(currentSeason);
        when(gameSaveSeasonProvider.countFinishedByGameSaveId(gameSaveId)).thenReturn(1);
        when(gameSaveRankingGlobalProvider.findAllByGameSaveId(gameSaveId)).thenReturn(List.of());
        when(seasonGroupPlayerProvider.findAllByGameSaveIdAndSeasonIdAndTournamentId(any(), any(), anyInt())).thenReturn(List.of());
        when(gameSaveRankingSeasonProvider.findTopPlayers(any(), anyInt(), anyInt())).thenReturn(List.of());
        when(tempTournamentPhaseProvider.getAll()).thenReturn(List.of());

        // Act
        StepDataResult<? extends ModelData> result = provider.getDataForProcessor(gameSaveId);

        // Assert
        assertThat(result.getSingle()).isNotNull();
    }

    @Test
    void getDataForProcessor_completedSeasonsTwo_evenYear_returnsWorldAndContinentalCupPlayers() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        GameSaveSeason currentSeason = mock(GameSaveSeason.class);
        when(currentSeason.year()).thenReturn(2024);
        when(currentSeason.id()).thenReturn(UUID.randomUUID());
        when(gameSaveSeasonProvider.findLastByGameSaveId(gameSaveId)).thenReturn(currentSeason);
        when(gameSaveSeasonProvider.countFinishedByGameSaveId(gameSaveId)).thenReturn(2);
        when(gameSaveRankingGlobalProvider.findAllByGameSaveId(gameSaveId)).thenReturn(List.of());
        when(seasonGroupPlayerProvider.findAllByGameSaveIdAndSeasonIdAndTournamentId(any(), any(), anyInt())).thenReturn(List.of());
        when(gameSaveRankingSeasonProvider.findTopPlayers(any(), anyInt(), anyInt())).thenReturn(List.of());
        when(seasonGroupPlayerProvider.findAllByParamsWithPhaseIds(any(), any(), eq(TournamentUtils.WORLD_CUP_ID), any())).thenReturn(List.of());
        when(seasonGroupPlayerProvider.findAllByParamsWithPhaseIds(any(), any(), eq(TournamentUtils.CONTINENTAL_CUP_ID), any())).thenReturn(List.of());
        when(tempTournamentPhaseProvider.getAll()).thenReturn(List.of());

        // Act
        StepDataResult<? extends ModelData> result = provider.getDataForProcessor(gameSaveId);

        // Assert
        assertThat(result.getSingle()).isNotNull();
    }

}
