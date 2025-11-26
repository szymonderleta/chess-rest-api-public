package pl.derleta.chess.step.service.provider.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.derleta.chess.domain.model.game.save.*;
import pl.derleta.chess.domain.model.reference.Ranking;
import pl.derleta.chess.domain.model.season.SeasonGroupPlayer;
import pl.derleta.chess.service.game.save.GameSaveMedalProvider;
import pl.derleta.chess.service.game.save.GameSaveRankingSeasonProvider;
import pl.derleta.chess.service.game.save.GameSaveSeasonProvider;
import pl.derleta.chess.service.season.SeasonGroupPlayerProvider;
import pl.derleta.chess.step.base.domain.StepDataResult;
import pl.derleta.chess.step.base.domain.model.MonthSeasonGroupPlayerModel;
import pl.derleta.chess.util.tournament.TournamentUtils;

import java.lang.reflect.Method;
import java.sql.Date;
import java.time.LocalDate;
import java.time.Month;
import java.util.List;
import java.util.UUID;

import static java.time.Month.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static pl.derleta.chess.util.tournament.TournamentUtils.SWISS_CONTINENTAL_ID;
import static pl.derleta.chess.util.tournament.TournamentUtils.SWISS_NATIONAL_ID;


@ExtendWith(MockitoExtension.class)
class MonthSeasonGroupPlayerProcessProviderTest {

    @Mock
    private GameSaveSeasonProvider gameSaveSeasonProvider;
    @Mock
    private SeasonGroupPlayerProvider seasonGroupPlayerProvider;
    @Mock
    private GameSaveRankingSeasonProvider gameSaveRankingSeasonProvider;
    @Mock
    private GameSaveMedalProvider gameSaveMedalProvider;

    @InjectMocks
    private MonthSeasonGroupPlayerProcessProvider provider;

    private UUID gameSaveId;
    private UUID seasonId;

    @BeforeEach
    void setUp() {
        gameSaveId = UUID.randomUUID();
        seasonId = UUID.randomUUID();
    }

    // Helper to build a GameSaveSeason with the given month
    private GameSaveSeason seasonWithMonth(Month month) {
        // Arrange only the necessary fields for the test
        var step = new GameSaveStep(
                UUID.randomUUID(),
                null,
                gameSaveId,
                seasonId,
                null,
                null,
                null,
                0,
                0,
                Date.valueOf(LocalDate.of(2025, month.getValue(), 1)),
                false,
                null,
                null
        );
        var gameSave = new GameSave(
                gameSaveId,
                "Test Save",
                null,
                null,
                null,
                null,
                2025,
                month.getValue(),
                step,
                0f,
                null,
                null
        );
        var ranking = new Ranking(123, "R");
        return new GameSaveSeason(
                seasonId,
                gameSave,
                "S",
                null,
                2025,
                ranking,
                null,
                null
        );
    }

    @Test
    @DisplayName("getDataForProcessor_MarchSwissNational_Phase1Used")
    void getDataForProcessor_MarchSwissNational_Phase1Used() {
        // Arrange
        var currentSeason = seasonWithMonth(MARCH);
        when(gameSaveSeasonProvider.findLastByGameSaveId(gameSaveId)).thenReturn(currentSeason);
        var players = List.of(SeasonGroupPlayer.BYE_PLAYER);
        when(seasonGroupPlayerProvider.findAllByParamsWithPhaseIds(eq(gameSaveId), eq(seasonId), eq(SWISS_NATIONAL_ID), eq(List.of(1)))).thenReturn(players);

        // Act
        StepDataResult<? extends pl.derleta.chess.domain.model.ModelData> result = provider.getDataForProcessor(gameSaveId);

        // Assert
        MonthSeasonGroupPlayerModel model = (MonthSeasonGroupPlayerModel) result.getSingle();
        assertEquals(MARCH, model.month());
        assertEquals(currentSeason, model.season());
        assertEquals(players, model.swissGroupPlayers());
        assertTrue(model.rankingSeasons().isEmpty());
        assertTrue(model.leagueGroupPlayers().isEmpty());
        assertTrue(model.medals().isEmpty());
    }

    @Test
    @DisplayName("getDataForProcessor_JuneSwissNational_Phase2Used")
    void getDataForProcessor_JuneSwissNational_Phase2Used() {
        // Arrange
        var currentSeason = seasonWithMonth(JUNE);
        when(gameSaveSeasonProvider.findLastByGameSaveId(gameSaveId)).thenReturn(currentSeason);
        when(seasonGroupPlayerProvider.findAllByParamsWithPhaseIds(eq(gameSaveId), eq(seasonId), eq(SWISS_NATIONAL_ID), eq(List.of(2)))).thenReturn(List.of());

        // Act
        provider.getDataForProcessor(gameSaveId);

        // Assert
        verify(seasonGroupPlayerProvider).findAllByParamsWithPhaseIds(eq(gameSaveId), eq(seasonId), eq(SWISS_NATIONAL_ID), eq(List.of(2)));
    }

    @Test
    @DisplayName("getDataForProcessor_AugustSwissNationalAndRanking_ReturnsBoth")
    void getDataForProcessor_AugustSwissNationalAndRanking_ReturnsBoth() {
        // Arrange
        var currentSeason = seasonWithMonth(AUGUST);
        when(gameSaveSeasonProvider.findLastByGameSaveId(gameSaveId)).thenReturn(currentSeason);
        var swissPlayers = List.of(SeasonGroupPlayer.BYE_PLAYER);
        when(seasonGroupPlayerProvider.findAllByParamsWithPhaseIds(eq(gameSaveId), eq(seasonId), eq(SWISS_NATIONAL_ID), eq(List.of(3)))).thenReturn(swissPlayers);
        var ranking = List.of(new GameSaveRankingSeason(UUID.randomUUID(), gameSaveId, currentSeason.ranking().id(), null, 1, 0, 100, 0, 0, 1f, 1, 0, 0, null, null));
        when(gameSaveRankingSeasonProvider.findBestNationalityPlayers(eq(gameSaveId), eq(currentSeason.ranking().id()), eq(TournamentUtils.CUP_OF_NATIONS_PLAYERS))).thenReturn(ranking);

        // Act
        var result = provider.getDataForProcessor(gameSaveId);

        // Assert
        var model = (MonthSeasonGroupPlayerModel) result.getSingle();
        assertEquals(AUGUST, model.month());
        assertEquals(swissPlayers, model.swissGroupPlayers());
        assertEquals(ranking, model.rankingSeasons());
        assertTrue(model.leagueGroupPlayers().isEmpty());
        assertTrue(model.medals().isEmpty());
    }

    @Test
    @DisplayName("getDataForProcessor_JulySwissContinental_Phase1Used")
    void getDataForProcessor_JulySwissContinental_Phase1Used() {
        // Arrange
        var currentSeason = seasonWithMonth(JULY);
        when(gameSaveSeasonProvider.findLastByGameSaveId(gameSaveId)).thenReturn(currentSeason);
        when(seasonGroupPlayerProvider.findAllByParamsWithPhaseIds(eq(gameSaveId), eq(seasonId), eq(SWISS_CONTINENTAL_ID), eq(List.of(1)))).thenReturn(List.of());

        // Act
        provider.getDataForProcessor(gameSaveId);

        // Assert
        verify(seasonGroupPlayerProvider).findAllByParamsWithPhaseIds(eq(gameSaveId), eq(seasonId), eq(SWISS_CONTINENTAL_ID), eq(List.of(1)));
    }

    @Test
    @DisplayName("getDataForProcessor_OctoberLeaguePlayers_ReturnsLeaguePlayers")
    void getDataForProcessor_OctoberLeaguePlayers_ReturnsLeaguePlayers() {
        // Arrange
        var currentSeason = seasonWithMonth(OCTOBER);
        when(gameSaveSeasonProvider.findLastByGameSaveId(gameSaveId)).thenReturn(currentSeason);
        var leaguePlayers = List.of(SeasonGroupPlayer.BYE_PLAYER);
        when(seasonGroupPlayerProvider.findAllByParamsWithPhaseIds(eq(gameSaveId), eq(seasonId), eq(SWISS_CONTINENTAL_ID), eq(List.of(2)))).thenReturn(List.of());
        when(seasonGroupPlayerProvider.findAllByGameSaveIdAndSeasonIdAndTournamentId(eq(gameSaveId), eq(seasonId), eq(TournamentUtils.LEAGUE_ID))).thenReturn(leaguePlayers);

        // Act
        var result = provider.getDataForProcessor(gameSaveId);

        // Assert
        var model = (MonthSeasonGroupPlayerModel) result.getSingle();
        assertEquals(OCTOBER, model.month());
        assertEquals(leaguePlayers, model.leagueGroupPlayers());
        assertTrue(model.rankingSeasons().isEmpty());
        assertTrue(model.medals().isEmpty());
    }

    @Test
    @DisplayName("getDataForProcessor_DecemberMedals_ReturnsMedals")
    void getDataForProcessor_DecemberMedals_ReturnsMedals() {
        // Arrange
        var currentSeason = seasonWithMonth(DECEMBER);
        when(gameSaveSeasonProvider.findLastByGameSaveId(gameSaveId)).thenReturn(currentSeason);
        when(seasonGroupPlayerProvider.findAllByParamsWithPhaseIds(eq(gameSaveId), eq(seasonId), eq(SWISS_CONTINENTAL_ID), eq(List.of(3)))).thenReturn(List.of());
        var medals = List.of(new GameSaveMedal(UUID.randomUUID(), gameSaveId, seasonId, null, null, null, 1, null, null));
        when(gameSaveMedalProvider.findByGameSaveIdAndSeasonIdAndTournamentIds(eq(gameSaveId), eq(seasonId), eq(TournamentUtils.TOURNAMENTS_PROMOTED_TO_MASTERS))).thenReturn(medals);

        // Act
        var result = provider.getDataForProcessor(gameSaveId);

        // Assert
        var model = (MonthSeasonGroupPlayerModel) result.getSingle();
        assertEquals(DECEMBER, model.month());
        assertEquals(medals, model.medals());
        assertTrue(model.rankingSeasons().isEmpty());
        assertTrue(model.leagueGroupPlayers().isEmpty());
    }

    @Test
    @DisplayName("getDataForProcessor_AprilNoSwissAndNoExtras_ReturnsEmptyLists")
    void getDataForProcessor_AprilNoSwissAndNoExtras_ReturnsEmptyLists() {
        // Arrange
        var currentSeason = seasonWithMonth(APRIL);
        when(gameSaveSeasonProvider.findLastByGameSaveId(gameSaveId)).thenReturn(currentSeason);

        // Act
        var result = provider.getDataForProcessor(gameSaveId);

        // Assert
        var model = (MonthSeasonGroupPlayerModel) result.getSingle();
        assertEquals(APRIL, model.month());
        assertTrue(model.swissGroupPlayers().isEmpty());
        assertTrue(model.rankingSeasons().isEmpty());
        assertTrue(model.leagueGroupPlayers().isEmpty());
        assertTrue(model.medals().isEmpty());
        verify(seasonGroupPlayerProvider, never()).findAllByParamsWithPhaseIds(any(), any(), anyInt(), anyList());
        verify(seasonGroupPlayerProvider, never()).findAllByGameSaveIdAndSeasonIdAndTournamentId(any(), any(), anyInt());
        verify(gameSaveRankingSeasonProvider, never()).findBestNationalityPlayers(any(), anyInt(), anyInt());
        verify(gameSaveMedalProvider, never()).findByGameSaveIdAndSeasonIdAndTournamentIds(any(), any(), anyList());
    }

    @Test
    @DisplayName("getPhaseId_InvalidMonth_ThrowsIllegalArgumentException")
    void getPhaseId_InvalidMonth_ThrowsIllegalArgumentException() throws Exception {
        // Arrange
        Method m = MonthSeasonGroupPlayerProcessProvider.class.getDeclaredMethod("getPhaseId", Month.class);
        m.setAccessible(true);

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            try {
                m.invoke(provider, Month.JANUARY);
            } catch (java.lang.reflect.InvocationTargetException ite) {
                // Re-throw the underlying exception to assert against the original type
                throw ite.getCause();
            }
        });
    }

}
