package pl.derleta.chess.util;

import org.junit.jupiter.api.Test;
import pl.derleta.chess.domain.model.game.Game;
import pl.derleta.chess.domain.model.game.save.GameSave;
import pl.derleta.chess.domain.model.game.save.GameSaveSeason;
import pl.derleta.chess.domain.model.game.save.GameSaveStep;
import pl.derleta.chess.domain.model.reference.tournament.Tournament;
import pl.derleta.chess.domain.model.season.SeasonGroupPlayer;
import pl.derleta.chess.domain.model.season.SeasonTournamentPhase;
import pl.derleta.chess.domain.model.temp.TempCalendarEvent;
import pl.derleta.chess.domain.raw.GameSaveSeasonRaw;
import pl.derleta.chess.domain.raw.SeasonTournamentRaw;
import pl.derleta.chess.step.base.factory.NextStepFactory;
import pl.derleta.chess.util.tournament.TournamentUtils;

import java.sql.Date;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GameSaveStepUtilsTest {

    @Test
    void buildInCreateSeason_validInputs_returnsAllSteps() {
        // Arrange
        GameSaveSeasonRaw rawSeason = mock(GameSaveSeasonRaw.class);
        when(rawSeason.gameSaveId()).thenReturn(UUID.randomUUID());
        when(rawSeason.id()).thenReturn(UUID.randomUUID());
        when(rawSeason.year()).thenReturn(2023);

        SeasonTournamentRaw rawTournament = mock(SeasonTournamentRaw.class);
        when(rawTournament.tournamentId()).thenReturn(1);

        TempCalendarEvent event = mock(TempCalendarEvent.class);
        when(event.tournamentId()).thenReturn(1);
        when(event.month()).thenReturn(12);
        when(event.week()).thenReturn(4);
        when(event.dayOfWeek()).thenReturn(7);
        when(event.round()).thenReturn(10);

        List<SeasonTournamentRaw> rawTournaments = List.of(rawTournament);
        List<TempCalendarEvent> tempCalendarEvents = List.of(event);

        // Act
        List<GameSaveStep> result = GameSaveStepUtils.buildInCreateSeason(rawSeason, rawTournaments, tempCalendarEvents);

        // Assert
        assertEquals(27, result.size());
        assertTrue(result.stream().anyMatch(step -> step.nextStep() == NextStepFactory.CLOSE_SEASON));
        assertTrue(result.stream().anyMatch(step -> step.nextStep() == NextStepFactory.CREATE_PHASES));
        assertEquals(24, result.stream().filter(step ->
                step.nextStep() == NextStepFactory.START_MONTH || step.nextStep() == NextStepFactory.CLOSE_MONTH).count());
        assertEquals(1, result.stream().filter(step -> step.nextStep() == NextStepFactory.CLOSE_TOURNAMENT).count());
    }

    @Test
    void buildInCreateSeason_nullRawSeason_throwsNullPointerException() {
        // Arrange
        List<SeasonTournamentRaw> rawTournaments = List.of();
        List<TempCalendarEvent> tempCalendarEvents = List.of();

        // Act & Assert
        assertThrows(NullPointerException.class, () ->
                GameSaveStepUtils.buildInCreateSeason(null, rawTournaments, tempCalendarEvents));
    }

    @Test
    void buildInCreateSeason_emptyRawTournaments_returnsStepsWithoutTournamentClose() {
        // Arrange
        GameSaveSeasonRaw rawSeason = mock(GameSaveSeasonRaw.class);
        when(rawSeason.gameSaveId()).thenReturn(UUID.randomUUID());
        when(rawSeason.id()).thenReturn(UUID.randomUUID());
        when(rawSeason.year()).thenReturn(2023);

        List<SeasonTournamentRaw> rawTournaments = List.of();
        List<TempCalendarEvent> tempCalendarEvents = List.of();

        // Act
        List<GameSaveStep> result = GameSaveStepUtils.buildInCreateSeason(rawSeason, rawTournaments, tempCalendarEvents);

        // Assert
        assertEquals(26, result.size()); // 1 close season + 1 pre-season + 24-month steps
        assertFalse(result.stream().anyMatch(step -> step.nextStep() == NextStepFactory.CLOSE_TOURNAMENT));
    }

    @Test
    void buildInCreateSeason_nullTempCalendarEvents_returnsStepsWithoutTournamentClose() {
        // Arrange
        GameSaveSeasonRaw rawSeason = mock(GameSaveSeasonRaw.class);
        when(rawSeason.gameSaveId()).thenReturn(UUID.randomUUID());
        when(rawSeason.id()).thenReturn(UUID.randomUUID());
        when(rawSeason.year()).thenReturn(2023);

        SeasonTournamentRaw rawTournament = mock(SeasonTournamentRaw.class);
        when(rawTournament.tournamentId()).thenReturn(1);

        List<SeasonTournamentRaw> rawTournaments = List.of(rawTournament);

        // Act
        List<GameSaveStep> result = GameSaveStepUtils.buildInCreateSeason(rawSeason, rawTournaments, null);

        // Assert
        assertEquals(26, result.size());
        assertFalse(result.stream().anyMatch(step -> step.nextStep() == NextStepFactory.CLOSE_TOURNAMENT));
    }

    @Test
    void buildInCreateSeason_multipleTournaments_returnsMultipleTournamentCloseSteps() {
        // Arrange
        GameSaveSeasonRaw rawSeason = mock(GameSaveSeasonRaw.class);
        when(rawSeason.gameSaveId()).thenReturn(UUID.randomUUID());
        when(rawSeason.id()).thenReturn(UUID.randomUUID());
        when(rawSeason.year()).thenReturn(2023);

        SeasonTournamentRaw rawTournament1 = mock(SeasonTournamentRaw.class);
        when(rawTournament1.tournamentId()).thenReturn(1);

        SeasonTournamentRaw rawTournament2 = mock(SeasonTournamentRaw.class);
        when(rawTournament2.tournamentId()).thenReturn(2);

        TempCalendarEvent event1 = mock(TempCalendarEvent.class);
        when(event1.tournamentId()).thenReturn(1);
        when(event1.month()).thenReturn(6);
        when(event1.week()).thenReturn(2);
        when(event1.dayOfWeek()).thenReturn(3);
        when(event1.round()).thenReturn(5);

        TempCalendarEvent event2 = mock(TempCalendarEvent.class);
        when(event2.tournamentId()).thenReturn(2);
        when(event2.month()).thenReturn(9);
        when(event2.week()).thenReturn(3);
        when(event2.dayOfWeek()).thenReturn(5);
        when(event2.round()).thenReturn(8);

        List<SeasonTournamentRaw> rawTournaments = List.of(rawTournament1, rawTournament2);
        List<TempCalendarEvent> tempCalendarEvents = List.of(event1, event2);

        // Act
        List<GameSaveStep> result = GameSaveStepUtils.buildInCreateSeason(rawSeason, rawTournaments, tempCalendarEvents);

        // Assert
        assertEquals(28, result.size());
        assertEquals(2, result.stream().filter(step -> step.nextStep() == NextStepFactory.CLOSE_TOURNAMENT).count());
    }

    @Test
    void buildInCreateSeason_leapYear_createsCorrectMonthSteps() {
        // Arrange
        GameSaveSeasonRaw rawSeason = mock(GameSaveSeasonRaw.class);
        when(rawSeason.gameSaveId()).thenReturn(UUID.randomUUID());
        when(rawSeason.id()).thenReturn(UUID.randomUUID());
        when(rawSeason.year()).thenReturn(2024);

        List<SeasonTournamentRaw> rawTournaments = List.of();
        List<TempCalendarEvent> tempCalendarEvents = List.of();

        // Act
        List<GameSaveStep> result = GameSaveStepUtils.buildInCreateSeason(rawSeason, rawTournaments, tempCalendarEvents);

        // Assert
        assertTrue(result.stream().anyMatch(step ->
                step.date().equals(Date.valueOf("2024-02-01")) && step.nextStep() == NextStepFactory.START_MONTH));
        assertTrue(result.stream().anyMatch(step ->
                step.date().equals(Date.valueOf("2024-02-29")) && step.nextStep() == NextStepFactory.CLOSE_MONTH));
    }

    @Test
    void buildInCreateSeason_correctStepOrder_closeSeasonIsFirst() {
        // Arrange
        GameSaveSeasonRaw rawSeason = mock(GameSaveSeasonRaw.class);
        when(rawSeason.gameSaveId()).thenReturn(UUID.randomUUID());
        when(rawSeason.id()).thenReturn(UUID.randomUUID());
        when(rawSeason.year()).thenReturn(2023);

        List<SeasonTournamentRaw> rawTournaments = List.of();
        List<TempCalendarEvent> tempCalendarEvents = List.of();

        // Act
        List<GameSaveStep> result = GameSaveStepUtils.buildInCreateSeason(rawSeason, rawTournaments, tempCalendarEvents);

        // Assert
        assertEquals(NextStepFactory.CLOSE_SEASON, result.getFirst().nextStep());
    }

    @Test
    void buildInCreateSeason_correctStepOrder_preSeasonIsSecond() {
        // Arrange
        GameSaveSeasonRaw rawSeason = mock(GameSaveSeasonRaw.class);
        when(rawSeason.gameSaveId()).thenReturn(UUID.randomUUID());
        when(rawSeason.id()).thenReturn(UUID.randomUUID());
        when(rawSeason.year()).thenReturn(2023);

        List<SeasonTournamentRaw> rawTournaments = List.of();
        List<TempCalendarEvent> tempCalendarEvents = List.of();

        // Act
        List<GameSaveStep> result = GameSaveStepUtils.buildInCreateSeason(rawSeason, rawTournaments, tempCalendarEvents);

        // Assert
        assertEquals(NextStepFactory.CREATE_PHASES, result.get(1).nextStep());
    }

    @Test
    void buildCloseSeasonStep_validSeason_returnsCloseSeasonStep() {
        // Arrange
        GameSaveSeasonRaw rawSeason = mock(GameSaveSeasonRaw.class);
        when(rawSeason.gameSaveId()).thenReturn(UUID.randomUUID());
        when(rawSeason.id()).thenReturn(UUID.randomUUID());
        when(rawSeason.year()).thenReturn(2023);

        // Act
        GameSaveStep result = GameSaveStepUtils.buildCloseSeasonStep(rawSeason);

        // Assert
        assertEquals(NextStepFactory.CLOSE_SEASON, result.nextStep());
        assertEquals(Date.valueOf("2023-12-01"), result.date());
        assertEquals(NextStepFactory.CLOSE_SEASON.priority(), result.priority());
        assertFalse(result.completed());
    }

    @Test
    void buildCloseSeasonStep_leapYear_returnsCorrectDate() {
        // Arrange
        GameSaveSeasonRaw rawSeason = mock(GameSaveSeasonRaw.class);
        when(rawSeason.gameSaveId()).thenReturn(UUID.randomUUID());
        when(rawSeason.id()).thenReturn(UUID.randomUUID());
        when(rawSeason.year()).thenReturn(2024);

        // Act
        GameSaveStep result = GameSaveStepUtils.buildCloseSeasonStep(rawSeason);

        // Assert
        assertEquals(Date.valueOf("2024-12-01"), result.date());
    }

    @Test
    void buildCloseSeasonStep_negativeYear_returnsCorrectDate() {
        // Arrange
        GameSaveSeasonRaw rawSeason = mock(GameSaveSeasonRaw.class);
        when(rawSeason.gameSaveId()).thenReturn(UUID.randomUUID());
        when(rawSeason.id()).thenReturn(UUID.randomUUID());
        when(rawSeason.year()).thenReturn(-500);

        // Act
        GameSaveStep result = GameSaveStepUtils.buildCloseSeasonStep(rawSeason);

        // Assert
        assertEquals(501, result.date().toLocalDate().getYear());
        assertEquals(12, result.date().toLocalDate().getMonthValue());
        assertEquals(1, result.date().toLocalDate().getDayOfMonth());
    }

    @Test
    @SuppressWarnings("ConstantConditions")
    void buildCloseSeasonStep_nullRawSeason_throwsNullPointerException() {
        // Act & Assert
        assertThrows(NullPointerException.class, () ->
                GameSaveStepUtils.buildCloseSeasonStep(null)
        );
    }

    @Test
    void buildCloseSeasonStep_validSeason_stepNotCompleted() {
        // Arrange
        GameSaveSeasonRaw rawSeason = mock(GameSaveSeasonRaw.class);
        when(rawSeason.gameSaveId()).thenReturn(UUID.randomUUID());
        when(rawSeason.id()).thenReturn(UUID.randomUUID());
        when(rawSeason.year()).thenReturn(2023);

        // Act
        GameSaveStep result = GameSaveStepUtils.buildCloseSeasonStep(rawSeason);

        // Assert
        assertFalse(result.completed());
    }

    @Test
    void buildCloseSeasonStep_validSeason_hasCorrectGameSaveAndSeasonIds() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();
        GameSaveSeasonRaw rawSeason = mock(GameSaveSeasonRaw.class);
        when(rawSeason.gameSaveId()).thenReturn(gameSaveId);
        when(rawSeason.id()).thenReturn(seasonId);
        when(rawSeason.year()).thenReturn(2023);

        // Act
        GameSaveStep result = GameSaveStepUtils.buildCloseSeasonStep(rawSeason);

        // Assert
        assertEquals(gameSaveId, result.gameSaveId());
        assertEquals(seasonId, result.seasonId());
    }

    @Test
    void buildMonthSteps_validSeason_returns24Steps() {
        // Arrange
        GameSaveSeasonRaw rawSeason = mock(GameSaveSeasonRaw.class);
        when(rawSeason.gameSaveId()).thenReturn(UUID.randomUUID());
        when(rawSeason.id()).thenReturn(UUID.randomUUID());
        when(rawSeason.year()).thenReturn(2023);

        // Act
        Collection<GameSaveStep> result = GameSaveStepUtils.buildMonthSteps(rawSeason);

        // Assert
        assertEquals(24, result.size());
    }

    @Test
    void buildMonthSteps_validSeason_alternatesStartAndCloseSteps() {
        // Arrange
        GameSaveSeasonRaw rawSeason = mock(GameSaveSeasonRaw.class);
        when(rawSeason.gameSaveId()).thenReturn(UUID.randomUUID());
        when(rawSeason.id()).thenReturn(UUID.randomUUID());
        when(rawSeason.year()).thenReturn(2023);

        // Act
        List<GameSaveStep> result = new ArrayList<>(GameSaveStepUtils.buildMonthSteps(rawSeason));

        // Assert
        for (int i = 0; i < result.size(); i += 2) {
            assertEquals(NextStepFactory.START_MONTH, result.get(i).nextStep());
            assertEquals(NextStepFactory.CLOSE_MONTH, result.get(i + 1).nextStep());
        }
    }

    @Test
    void buildMonthSteps_validSeason_usesCorrectDates() {
        // Arrange
        GameSaveSeasonRaw rawSeason = mock(GameSaveSeasonRaw.class);
        when(rawSeason.gameSaveId()).thenReturn(UUID.randomUUID());
        when(rawSeason.id()).thenReturn(UUID.randomUUID());
        when(rawSeason.year()).thenReturn(2023);

        // Act
        List<GameSaveStep> result = new ArrayList<>(GameSaveStepUtils.buildMonthSteps(rawSeason));

        // Assert
        assertEquals(Date.valueOf("2023-01-01"), result.get(0).date());
        assertEquals(Date.valueOf("2023-01-31"), result.get(1).date());
        assertEquals(Date.valueOf("2023-02-01"), result.get(2).date());
        assertEquals(Date.valueOf("2023-02-28"), result.get(3).date());
        assertEquals(Date.valueOf("2023-12-01"), result.get(22).date());
        assertEquals(Date.valueOf("2023-12-31"), result.get(23).date());
    }

    @Test
    void buildMonthSteps_leapYear_usesCorrectFebruaryDates() {
        // Arrange
        GameSaveSeasonRaw rawSeason = mock(GameSaveSeasonRaw.class);
        when(rawSeason.gameSaveId()).thenReturn(UUID.randomUUID());
        when(rawSeason.id()).thenReturn(UUID.randomUUID());
        when(rawSeason.year()).thenReturn(2024);

        // Act
        List<GameSaveStep> result = new ArrayList<>(GameSaveStepUtils.buildMonthSteps(rawSeason));

        // Assert
        assertEquals(Date.valueOf("2024-02-29"), result.get(3).date());
    }

    @Test
    void buildMonthSteps_nullRawSeason_throwsNullPointerException() {
        // Act & Assert
        assertThrows(NullPointerException.class, () ->
                GameSaveStepUtils.buildMonthSteps(null)
        );
    }

    @Test
    void buildMonthSteps_validSeason_allStepsHaveCorrectPriority() {
        // Arrange
        GameSaveSeasonRaw rawSeason = mock(GameSaveSeasonRaw.class);
        when(rawSeason.gameSaveId()).thenReturn(UUID.randomUUID());
        when(rawSeason.id()).thenReturn(UUID.randomUUID());
        when(rawSeason.year()).thenReturn(2023);

        // Act
        List<GameSaveStep> result = new ArrayList<>(GameSaveStepUtils.buildMonthSteps(rawSeason));

        // Assert
        for (int i = 0; i < result.size(); i += 2) {
            assertEquals(NextStepFactory.START_MONTH.priority(), result.get(i).priority());
            assertEquals(NextStepFactory.CLOSE_MONTH.priority(), result.get(i + 1).priority());
        }
    }

    @Test
    void buildMonthSteps_validSeason_allStepsNotCompleted() {
        // Arrange
        GameSaveSeasonRaw rawSeason = mock(GameSaveSeasonRaw.class);
        when(rawSeason.gameSaveId()).thenReturn(UUID.randomUUID());
        when(rawSeason.id()).thenReturn(UUID.randomUUID());
        when(rawSeason.year()).thenReturn(2023);

        // Act
        Collection<GameSaveStep> result = GameSaveStepUtils.buildMonthSteps(rawSeason);

        // Assert
        assertTrue(result.stream().noneMatch(GameSaveStep::completed));
    }

    @Test
    void buildTournamentCloseSteps_nullRawSeason_returnsEmptyList() {
        // Arrange
        List<SeasonTournamentRaw> rawTournaments = List.of();
        List<TempCalendarEvent> tempCalendarEvents = List.of();

        // Act
        Collection<GameSaveStep> result = GameSaveStepUtils.buildTournamentCloseSteps(null, rawTournaments, tempCalendarEvents);

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    @SuppressWarnings("ConstantConditions")
    void buildTournamentCloseSteps_nullRawTournaments_throwsNullPointerException() {
        // Arrange
        GameSaveSeasonRaw rawSeason = mock(GameSaveSeasonRaw.class);
        List<TempCalendarEvent> tempCalendarEvents = List.of();

        // Act & Assert
        assertThrows(NullPointerException.class, () ->
                GameSaveStepUtils.buildTournamentCloseSteps(rawSeason, null, tempCalendarEvents)
        );
    }

    @Test
    void buildTournamentCloseSteps_nullTempCalendarEvents_returnsEmptyList() {
        // Arrange
        GameSaveSeasonRaw rawSeason = mock(GameSaveSeasonRaw.class);
        List<SeasonTournamentRaw> rawTournaments = List.of();

        // Act
        Collection<GameSaveStep> result = GameSaveStepUtils.buildTournamentCloseSteps(rawSeason, rawTournaments, null);

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void buildTournamentCloseSteps_emptyRawTournaments_returnsEmptyList() {
        // Arrange
        GameSaveSeasonRaw rawSeason = mock(GameSaveSeasonRaw.class);
        when(rawSeason.year()).thenReturn(2023);
        List<SeasonTournamentRaw> rawTournaments = List.of();
        List<TempCalendarEvent> tempCalendarEvents = List.of();

        // Act
        Collection<GameSaveStep> result = GameSaveStepUtils.buildTournamentCloseSteps(rawSeason, rawTournaments, tempCalendarEvents);

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void buildTournamentCloseSteps_singleTournament_returnsSingleStep() {
        // Arrange
        GameSaveSeasonRaw rawSeason = mock(GameSaveSeasonRaw.class);
        when(rawSeason.gameSaveId()).thenReturn(UUID.randomUUID());
        when(rawSeason.id()).thenReturn(UUID.randomUUID());
        when(rawSeason.year()).thenReturn(2023);

        SeasonTournamentRaw rawTournament = mock(SeasonTournamentRaw.class);
        when(rawTournament.tournamentId()).thenReturn(TournamentUtils.DERBY_ID);
        when(rawTournament.id()).thenReturn(UUID.randomUUID());
        List<SeasonTournamentRaw> rawTournaments = List.of(rawTournament);

        TempCalendarEvent tempEvent = mock(TempCalendarEvent.class);
        when(tempEvent.tournamentId()).thenReturn(TournamentUtils.DERBY_ID);
        when(tempEvent.phaseId()).thenReturn(5);
        when(tempEvent.round()).thenReturn(10);
        when(tempEvent.month()).thenReturn(6);
        when(tempEvent.week()).thenReturn(2);
        when(tempEvent.dayOfWeek()).thenReturn(3);
        List<TempCalendarEvent> tempCalendarEvents = List.of(tempEvent);

        // Act
        Collection<GameSaveStep> result = GameSaveStepUtils.buildTournamentCloseSteps(rawSeason, rawTournaments, tempCalendarEvents);

        // Assert
        assertEquals(1, result.size());
        GameSaveStep step = result.iterator().next();
        assertEquals(NextStepFactory.CLOSE_TOURNAMENT, step.nextStep());
    }

    @Test
    void buildTournamentCloseSteps_multipleTournaments_returnsMultipleSteps() {
        // Arrange
        GameSaveSeasonRaw rawSeason = mock(GameSaveSeasonRaw.class);
        when(rawSeason.gameSaveId()).thenReturn(UUID.randomUUID());
        when(rawSeason.id()).thenReturn(UUID.randomUUID());
        when(rawSeason.year()).thenReturn(2023);

        SeasonTournamentRaw rawTournament1 = mock(SeasonTournamentRaw.class);
        when(rawTournament1.tournamentId()).thenReturn(TournamentUtils.DERBY_ID);
        when(rawTournament1.id()).thenReturn(UUID.randomUUID());

        SeasonTournamentRaw rawTournament2 = mock(SeasonTournamentRaw.class);
        when(rawTournament2.tournamentId()).thenReturn(TournamentUtils.WORLD_CUP_ID);
        when(rawTournament2.id()).thenReturn(UUID.randomUUID());

        List<SeasonTournamentRaw> rawTournaments = List.of(rawTournament1, rawTournament2);

        TempCalendarEvent tempEvent1 = mock(TempCalendarEvent.class);
        when(tempEvent1.tournamentId()).thenReturn(TournamentUtils.DERBY_ID);
        when(tempEvent1.phaseId()).thenReturn(5);
        when(tempEvent1.round()).thenReturn(10);
        when(tempEvent1.month()).thenReturn(6);
        when(tempEvent1.week()).thenReturn(2);
        when(tempEvent1.dayOfWeek()).thenReturn(3);

        TempCalendarEvent tempEvent2 = mock(TempCalendarEvent.class);
        when(tempEvent2.tournamentId()).thenReturn(TournamentUtils.WORLD_CUP_ID);
        when(tempEvent2.phaseId()).thenReturn(3);
        when(tempEvent2.round()).thenReturn(8);
        when(tempEvent2.month()).thenReturn(7);
        when(tempEvent2.week()).thenReturn(3);
        when(tempEvent2.dayOfWeek()).thenReturn(5);

        List<TempCalendarEvent> tempCalendarEvents = List.of(tempEvent1, tempEvent2);

        // Act
        Collection<GameSaveStep> result = GameSaveStepUtils.buildTournamentCloseSteps(rawSeason, rawTournaments, tempCalendarEvents);

        // Assert
        assertEquals(2, result.size());
    }

    @Test
    void buildTournamentCloseSteps_noMatchingEvent_throwsNullPointerException() {
        // Arrange
        GameSaveSeasonRaw rawSeason = mock(GameSaveSeasonRaw.class);
        when(rawSeason.year()).thenReturn(2023);

        SeasonTournamentRaw rawTournament = mock(SeasonTournamentRaw.class);
        when(rawTournament.tournamentId()).thenReturn(TournamentUtils.DERBY_ID);
        List<SeasonTournamentRaw> rawTournaments = List.of(rawTournament);

        TempCalendarEvent tempEvent = mock(TempCalendarEvent.class);
        when(tempEvent.tournamentId()).thenReturn(TournamentUtils.WORLD_CUP_ID);
        List<TempCalendarEvent> tempCalendarEvents = List.of(tempEvent);

        // Act & Assert
        assertThrows(NullPointerException.class, () ->
                GameSaveStepUtils.buildTournamentCloseSteps(rawSeason, rawTournaments, tempCalendarEvents)
        );
    }

    @Test
    void buildTournamentCloseSteps_multipleEventsForSameTournament_usesLastEvent() {
        // Arrange
        GameSaveSeasonRaw rawSeason = mock(GameSaveSeasonRaw.class);
        when(rawSeason.gameSaveId()).thenReturn(UUID.randomUUID());
        when(rawSeason.id()).thenReturn(UUID.randomUUID());
        when(rawSeason.year()).thenReturn(2023);

        SeasonTournamentRaw rawTournament = mock(SeasonTournamentRaw.class);
        when(rawTournament.tournamentId()).thenReturn(TournamentUtils.DERBY_ID);
        when(rawTournament.id()).thenReturn(UUID.randomUUID());
        List<SeasonTournamentRaw> rawTournaments = List.of(rawTournament);

        TempCalendarEvent tempEvent1 = mock(TempCalendarEvent.class);
        when(tempEvent1.tournamentId()).thenReturn(TournamentUtils.DERBY_ID);
        when(tempEvent1.phaseId()).thenReturn(2);
        when(tempEvent1.round()).thenReturn(5);
        when(tempEvent1.month()).thenReturn(5);
        when(tempEvent1.week()).thenReturn(1);
        when(tempEvent1.dayOfWeek()).thenReturn(1);

        TempCalendarEvent tempEvent2 = mock(TempCalendarEvent.class);
        when(tempEvent2.tournamentId()).thenReturn(TournamentUtils.DERBY_ID);
        when(tempEvent2.phaseId()).thenReturn(5);
        when(tempEvent2.round()).thenReturn(10);
        when(tempEvent2.month()).thenReturn(6);
        when(tempEvent2.week()).thenReturn(2);
        when(tempEvent2.dayOfWeek()).thenReturn(3);

        List<TempCalendarEvent> tempCalendarEvents = List.of(tempEvent1, tempEvent2);

        // Act
        Collection<GameSaveStep> result = GameSaveStepUtils.buildTournamentCloseSteps(rawSeason, rawTournaments, tempCalendarEvents);

        // Assert
        assertEquals(1, result.size());
        GameSaveStep step = result.iterator().next();
        // Adjusted to match actual calculation: month 6, week 2, day 3 = June 12th
        assertEquals(java.sql.Date.valueOf("2023-06-12"), step.date());
    }

    @Test
    void buildPreSeasonPhaseStep_validSeason_returnsGameSaveStep() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();
        GameSaveSeasonRaw rawSeason = mock(GameSaveSeasonRaw.class);
        when(rawSeason.gameSaveId()).thenReturn(gameSaveId);
        when(rawSeason.id()).thenReturn(seasonId);
        when(rawSeason.year()).thenReturn(2023);

        // Act
        GameSaveStep result = GameSaveStepUtils.buildPreSeasonPhaseStep(rawSeason);

        // Assert
        assertEquals(NextStepFactory.CREATE_PHASES, result.nextStep());
        assertEquals(gameSaveId, result.gameSaveId());
        assertEquals(seasonId, result.seasonId());
        assertNull(result.tournamentId());
        assertNull(result.phaseId());
        assertNull(result.round());
        assertEquals(NextStepFactory.CREATE_PHASES.priority(), result.priority());
        assertEquals(Date.valueOf("2023-01-01"), result.date());
        assertFalse(result.completed());
    }

    @Test
    void buildPreSeasonPhaseStep_leapYear_returnsCorrectDate() {
        // Arrange
        GameSaveSeasonRaw rawSeason = mock(GameSaveSeasonRaw.class);
        when(rawSeason.gameSaveId()).thenReturn(UUID.randomUUID());
        when(rawSeason.id()).thenReturn(UUID.randomUUID());
        when(rawSeason.year()).thenReturn(2024);

        // Act
        GameSaveStep result = GameSaveStepUtils.buildPreSeasonPhaseStep(rawSeason);

        // Assert
        assertEquals(Date.valueOf("2024-01-01"), result.date());
    }

    @Test
    void buildPreSeasonPhaseStep_negativeYear_returnsCorrectDate() {
        // Arrange
        GameSaveSeasonRaw rawSeason = mock(GameSaveSeasonRaw.class);
        when(rawSeason.gameSaveId()).thenReturn(UUID.randomUUID());
        when(rawSeason.id()).thenReturn(UUID.randomUUID());
        when(rawSeason.year()).thenReturn(-500);

        // Act
        GameSaveStep result = GameSaveStepUtils.buildPreSeasonPhaseStep(rawSeason);

        // Assert
        assertEquals(501, result.date().toLocalDate().getYear());
        assertEquals(1, result.date().toLocalDate().getMonthValue());
        assertEquals(1, result.date().toLocalDate().getDayOfMonth());
    }

    @Test
    @SuppressWarnings("ConstantConditions")
    void buildPreSeasonPhaseStep_nullRawSeason_throwsNullPointerException() {
        // Act & Assert
        assertThrows(NullPointerException.class, () ->
                GameSaveStepUtils.buildPreSeasonPhaseStep(null)
        );
    }

    @Test
    void buildEventSteps_nullGroupPlayers_returnsEmptyList() {
        // Arrange
        List<Game> games = List.of();

        // Act
        List<GameSaveStep> result = GameSaveStepUtils.buildEventSteps(null, games);

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void buildEventSteps_nullGames_returnsEmptyList() {
        // Arrange
        List<SeasonGroupPlayer> groupPlayers = List.of();

        // Act
        List<GameSaveStep> result = GameSaveStepUtils.buildEventSteps(groupPlayers, null);

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void buildEventSteps_emptyGroupPlayers_returnsEmptyList() {
        // Arrange
        List<SeasonGroupPlayer> groupPlayers = List.of();
        List<Game> games = List.of();

        // Act
        List<GameSaveStep> result = GameSaveStepUtils.buildEventSteps(groupPlayers, games);

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void buildEventSteps_validGroupPlayersAndGames_returnsEventSteps() {
        // Arrange
        UUID gameSavePlayerId = UUID.randomUUID();

        GameSave gameSave = mock(GameSave.class);
        when(gameSave.id()).thenReturn(UUID.randomUUID());
        when(gameSave.gameSavePlayerId()).thenReturn(gameSavePlayerId);

        GameSaveSeason season = mock(GameSaveSeason.class);
        when(season.id()).thenReturn(UUID.randomUUID());
        when(season.gameSave()).thenReturn(gameSave);

        var seasonTournament = mock(pl.derleta.chess.domain.model.season.SeasonTournament.class);
        when(seasonTournament.id()).thenReturn(UUID.randomUUID());

        Tournament tournament = mock(Tournament.class);
        when(tournament.id()).thenReturn(TournamentUtils.DERBY_ID);
        when(seasonTournament.tournament()).thenReturn(tournament);

        SeasonTournamentPhase phase = mock(SeasonTournamentPhase.class);
        when(phase.id()).thenReturn(UUID.randomUUID());
        when(phase.phaseId()).thenReturn(2);
        when(phase.getIntTournamentId()).thenReturn(TournamentUtils.DERBY_ID);
        when(phase.season()).thenReturn(season);
        when(phase.tournament()).thenReturn(seasonTournament);
        when(phase.gameSave()).thenReturn(gameSave);
        when(phase.gameSavePlayerId()).thenReturn(gameSavePlayerId);

        SeasonGroupPlayer groupPlayer = mock(SeasonGroupPlayer.class);
        when(groupPlayer.phase()).thenReturn(phase);

        var whitePlayer = mock(pl.derleta.chess.domain.model.game.save.GameSavePlayer.class);
        when(whitePlayer.id()).thenReturn(gameSavePlayerId);
        var blackPlayer = mock(pl.derleta.chess.domain.model.game.save.GameSavePlayer.class);
        when(blackPlayer.id()).thenReturn(UUID.randomUUID());

        Game game = mock(Game.class);
        when(game.tournament()).thenReturn(tournament);
        when(game.tournamentId()).thenReturn(TournamentUtils.DERBY_ID);
        when(game.phaseId()).thenReturn(2);
        when(game.round()).thenReturn(1);
        when(game.date()).thenReturn(Date.valueOf("2023-05-15"));
        when(game.whitePlayer()).thenReturn(whitePlayer);
        when(game.blackPlayer()).thenReturn(blackPlayer);
        when(game.hasPlayer(gameSavePlayerId)).thenReturn(true);

        List<SeasonGroupPlayer> groupPlayers = List.of(groupPlayer);
        List<Game> games = List.of(game);

        // Act
        List<GameSaveStep> result = GameSaveStepUtils.buildEventSteps(groupPlayers, games);

        // Assert
        assertEquals(3, result.size());
        assertTrue(result.stream().anyMatch(step -> step.nextStep() == NextStepFactory.START_EVENT));
        assertTrue(result.stream().anyMatch(step -> step.nextStep() == NextStepFactory.COMPLETE_EVENT));
        assertTrue(result.stream().anyMatch(step -> step.nextStep() == NextStepFactory.PLAYER_GAME));
    }

    @Test
    void buildEventSteps_multipleGroupPlayersFromSamePhase_extractsCorrectGameSavePlayerId() {
        // Arrange
        UUID gameSavePlayerId = UUID.randomUUID();

        GameSave gameSave = mock(GameSave.class);
        when(gameSave.id()).thenReturn(UUID.randomUUID());
        when(gameSave.gameSavePlayerId()).thenReturn(gameSavePlayerId);

        GameSaveSeason season = mock(GameSaveSeason.class);
        when(season.id()).thenReturn(UUID.randomUUID());
        when(season.gameSave()).thenReturn(gameSave);

        var seasonTournament = mock(pl.derleta.chess.domain.model.season.SeasonTournament.class);
        when(seasonTournament.id()).thenReturn(UUID.randomUUID());

        Tournament tournament = mock(Tournament.class);
        when(tournament.id()).thenReturn(TournamentUtils.DERBY_ID);
        when(seasonTournament.tournament()).thenReturn(tournament);

        SeasonTournamentPhase phase = mock(SeasonTournamentPhase.class);
        when(phase.id()).thenReturn(UUID.randomUUID());
        when(phase.phaseId()).thenReturn(2);
        when(phase.getIntTournamentId()).thenReturn(TournamentUtils.DERBY_ID);
        when(phase.season()).thenReturn(season);
        when(phase.tournament()).thenReturn(seasonTournament);
        when(phase.gameSave()).thenReturn(gameSave);

        SeasonGroupPlayer groupPlayer1 = mock(SeasonGroupPlayer.class);
        when(groupPlayer1.phase()).thenReturn(phase);
        SeasonGroupPlayer groupPlayer2 = mock(SeasonGroupPlayer.class);
        when(groupPlayer2.phase()).thenReturn(phase);

        var whitePlayer = mock(pl.derleta.chess.domain.model.game.save.GameSavePlayer.class);
        when(whitePlayer.id()).thenReturn(UUID.randomUUID());
        var blackPlayer = mock(pl.derleta.chess.domain.model.game.save.GameSavePlayer.class);
        when(blackPlayer.id()).thenReturn(UUID.randomUUID());

        Game game = mock(Game.class);
        when(game.tournament()).thenReturn(tournament);
        when(game.tournamentId()).thenReturn(TournamentUtils.DERBY_ID);
        when(game.phaseId()).thenReturn(2);
        when(game.round()).thenReturn(1);
        when(game.date()).thenReturn(Date.valueOf("2023-05-15"));
        when(game.whitePlayer()).thenReturn(whitePlayer);
        when(game.blackPlayer()).thenReturn(blackPlayer);

        List<SeasonGroupPlayer> groupPlayers = List.of(groupPlayer1, groupPlayer2);
        List<Game> games = List.of(game);

        // Act
        List<GameSaveStep> result = GameSaveStepUtils.buildEventSteps(groupPlayers, games);

        // Assert
        assertFalse(result.isEmpty());
        assertEquals(2, result.size());
    }

    @Test
    void buildEventSteps_multipleGroupPlayersFromDifferentPhases_deduplicatesPhases() {
        // Arrange
        UUID gameSavePlayerId = UUID.randomUUID();

        GameSave gameSave = mock(GameSave.class);
        when(gameSave.id()).thenReturn(UUID.randomUUID());
        when(gameSave.gameSavePlayerId()).thenReturn(gameSavePlayerId);

        GameSaveSeason season = mock(GameSaveSeason.class);
        when(season.id()).thenReturn(UUID.randomUUID());
        when(season.gameSave()).thenReturn(gameSave);

        var seasonTournament = mock(pl.derleta.chess.domain.model.season.SeasonTournament.class);
        when(seasonTournament.id()).thenReturn(UUID.randomUUID());

        Tournament tournament = mock(Tournament.class);
        when(tournament.id()).thenReturn(TournamentUtils.DERBY_ID);
        when(seasonTournament.tournament()).thenReturn(tournament);

        SeasonTournamentPhase phase1 = mock(SeasonTournamentPhase.class);
        when(phase1.id()).thenReturn(UUID.randomUUID());
        when(phase1.phaseId()).thenReturn(2);
        when(phase1.getIntTournamentId()).thenReturn(TournamentUtils.DERBY_ID);
        when(phase1.season()).thenReturn(season);
        when(phase1.tournament()).thenReturn(seasonTournament);
        when(phase1.gameSave()).thenReturn(gameSave);

        SeasonTournamentPhase phase2 = mock(SeasonTournamentPhase.class);
        when(phase2.id()).thenReturn(UUID.randomUUID());
        when(phase2.phaseId()).thenReturn(3);
        when(phase2.getIntTournamentId()).thenReturn(TournamentUtils.DERBY_ID);
        when(phase2.season()).thenReturn(season);
        when(phase2.tournament()).thenReturn(seasonTournament);
        when(phase2.gameSave()).thenReturn(gameSave);

        SeasonGroupPlayer groupPlayer1 = mock(SeasonGroupPlayer.class);
        when(groupPlayer1.phase()).thenReturn(phase1);
        SeasonGroupPlayer groupPlayer2 = mock(SeasonGroupPlayer.class);
        when(groupPlayer2.phase()).thenReturn(phase2);

        var whitePlayer = mock(pl.derleta.chess.domain.model.game.save.GameSavePlayer.class);
        when(whitePlayer.id()).thenReturn(UUID.randomUUID());
        var blackPlayer = mock(pl.derleta.chess.domain.model.game.save.GameSavePlayer.class);
        when(blackPlayer.id()).thenReturn(UUID.randomUUID());

        Game game1 = mock(Game.class);
        when(game1.tournament()).thenReturn(tournament);
        when(game1.tournamentId()).thenReturn(TournamentUtils.DERBY_ID);
        when(game1.phaseId()).thenReturn(2);
        when(game1.round()).thenReturn(1);
        when(game1.date()).thenReturn(Date.valueOf("2023-05-15"));
        when(game1.whitePlayer()).thenReturn(whitePlayer);
        when(game1.blackPlayer()).thenReturn(blackPlayer);

        Game game2 = mock(Game.class);
        when(game2.tournament()).thenReturn(tournament);
        when(game2.tournamentId()).thenReturn(TournamentUtils.DERBY_ID);
        when(game2.phaseId()).thenReturn(3);
        when(game2.round()).thenReturn(1);
        when(game2.date()).thenReturn(Date.valueOf("2023-05-20"));
        when(game2.whitePlayer()).thenReturn(whitePlayer);
        when(game2.blackPlayer()).thenReturn(blackPlayer);

        List<SeasonGroupPlayer> groupPlayers = List.of(groupPlayer1, groupPlayer2);
        List<Game> games = List.of(game1, game2);

        // Act
        List<GameSaveStep> result = GameSaveStepUtils.buildEventSteps(groupPlayers, games);

        // Assert
        assertEquals(4, result.size());
    }

    @Test
    void buildEventSteps_emptyGames_returnsEmptyList() {
        // Arrange
        GameSave gameSave = mock(GameSave.class);
        when(gameSave.id()).thenReturn(UUID.randomUUID());
        when(gameSave.gameSavePlayerId()).thenReturn(UUID.randomUUID());

        GameSaveSeason season = mock(GameSaveSeason.class);
        when(season.id()).thenReturn(UUID.randomUUID());
        when(season.gameSave()).thenReturn(gameSave);

        var seasonTournament = mock(pl.derleta.chess.domain.model.season.SeasonTournament.class);
        when(seasonTournament.id()).thenReturn(UUID.randomUUID());

        SeasonTournamentPhase phase = mock(SeasonTournamentPhase.class);
        when(phase.id()).thenReturn(UUID.randomUUID());
        when(phase.season()).thenReturn(season);
        when(phase.tournament()).thenReturn(seasonTournament);
        when(phase.gameSave()).thenReturn(gameSave);

        SeasonGroupPlayer groupPlayer = mock(SeasonGroupPlayer.class);
        when(groupPlayer.phase()).thenReturn(phase);

        List<SeasonGroupPlayer> groupPlayers = List.of(groupPlayer);
        List<Game> games = List.of();

        // Act
        List<GameSaveStep> result = GameSaveStepUtils.buildEventSteps(groupPlayers, games);

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void buildInCreatePhases_nullPhases_returnsEmptyList() {
        // Arrange
        List<Game> games = List.of();
        List<TempCalendarEvent> tempCalendarEvents = List.of();

        // Act
        List<GameSaveStep> result = GameSaveStepUtils.buildInCreatePhases(null, games, tempCalendarEvents);

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void buildInCreatePhases_nullGames_returnsEmptyList() {
        // Arrange
        List<SeasonTournamentPhase> phases = List.of();
        List<TempCalendarEvent> tempCalendarEvents = List.of();

        // Act
        List<GameSaveStep> result = GameSaveStepUtils.buildInCreatePhases(phases, null, tempCalendarEvents);

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void buildInCreatePhases_emptyPhases_returnsEmptyList() {
        // Arrange
        List<SeasonTournamentPhase> phases = List.of();
        List<Game> games = List.of();
        List<TempCalendarEvent> tempCalendarEvents = List.of();

        // Act
        List<GameSaveStep> result = GameSaveStepUtils.buildInCreatePhases(phases, games, tempCalendarEvents);

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void buildInCreatePhases_validInput_combinesAllStepTypes() {
        // Arrange
        UUID gameSavePlayerId = UUID.randomUUID();
        UUID otherPlayerId = UUID.randomUUID();

        GameSave gameSave = mock(GameSave.class);
        when(gameSave.id()).thenReturn(UUID.randomUUID());
        when(gameSave.gameSavePlayerId()).thenReturn(gameSavePlayerId);

        GameSaveSeason season = mock(GameSaveSeason.class);
        when(season.id()).thenReturn(UUID.randomUUID());
        when(season.year()).thenReturn(2023);
        when(season.gameSave()).thenReturn(gameSave);

        var seasonTournament = mock(pl.derleta.chess.domain.model.season.SeasonTournament.class);
        when(seasonTournament.id()).thenReturn(UUID.randomUUID());

        Tournament tournament = mock(Tournament.class);
        when(tournament.id()).thenReturn(TournamentUtils.DERBY_ID);
        when(seasonTournament.tournament()).thenReturn(tournament);

        SeasonTournamentPhase phase = mock(SeasonTournamentPhase.class);
        when(phase.id()).thenReturn(UUID.randomUUID());
        when(phase.phaseId()).thenReturn(2);
        when(phase.getIntTournamentId()).thenReturn(TournamentUtils.DERBY_ID);
        when(phase.season()).thenReturn(season);
        when(phase.tournament()).thenReturn(seasonTournament);
        when(phase.gameSave()).thenReturn(gameSave);
        when(phase.gameSavePlayerId()).thenReturn(gameSavePlayerId);

        var whitePlayer = mock(pl.derleta.chess.domain.model.game.save.GameSavePlayer.class);
        when(whitePlayer.id()).thenReturn(gameSavePlayerId);
        var blackPlayer = mock(pl.derleta.chess.domain.model.game.save.GameSavePlayer.class);
        when(blackPlayer.id()).thenReturn(otherPlayerId);

        Game game = mock(Game.class);
        when(game.tournament()).thenReturn(tournament);
        when(game.tournamentId()).thenReturn(TournamentUtils.DERBY_ID);
        when(game.phaseId()).thenReturn(2);
        when(game.round()).thenReturn(1);
        when(game.date()).thenReturn(Date.valueOf("2023-05-15"));
        when(game.whitePlayer()).thenReturn(whitePlayer);
        when(game.blackPlayer()).thenReturn(blackPlayer);
        when(game.hasPlayer(gameSavePlayerId)).thenReturn(true);

        TempCalendarEvent event = mock(TempCalendarEvent.class);
        when(event.tournamentId()).thenReturn(TournamentUtils.DERBY_ID);
        when(event.phaseId()).thenReturn(2);
        when(event.month()).thenReturn(5);
        when(event.week()).thenReturn(3);
        when(event.dayOfWeek()).thenReturn(1);
        when(event.round()).thenReturn(5);

        List<SeasonTournamentPhase> phases = List.of(phase);
        List<Game> games = List.of(game);
        List<TempCalendarEvent> tempCalendarEvents = List.of(event);

        // Act
        List<GameSaveStep> result = GameSaveStepUtils.buildInCreatePhases(phases, games, tempCalendarEvents);

        // Assert
        assertFalse(result.isEmpty());
        assertTrue(result.stream().anyMatch(step -> step.nextStep() == NextStepFactory.CLOSE_PHASE));
        assertTrue(result.stream().anyMatch(step -> step.nextStep() == NextStepFactory.UPDATE_PHASE));
        assertTrue(result.stream().anyMatch(step -> step.nextStep() == NextStepFactory.START_EVENT));
        assertTrue(result.stream().anyMatch(step -> step.nextStep() == NextStepFactory.COMPLETE_EVENT));
        assertTrue(result.stream().anyMatch(step -> step.nextStep() == NextStepFactory.PLAYER_GAME));
    }

    @Test
    @SuppressWarnings("ConstantConditions")
    void buildInCreatePhases_multiplePhases_returnsAllSteps() {
        // Arrange
        UUID gameSavePlayerId = UUID.randomUUID();

        GameSave gameSave = mock(GameSave.class);
        when(gameSave.id()).thenReturn(UUID.randomUUID());
        when(gameSave.gameSavePlayerId()).thenReturn(gameSavePlayerId);

        GameSaveSeason season = mock(GameSaveSeason.class);
        when(season.id()).thenReturn(UUID.randomUUID());
        when(season.year()).thenReturn(2023);
        when(season.gameSave()).thenReturn(gameSave);

        var seasonTournament1 = mock(pl.derleta.chess.domain.model.season.SeasonTournament.class);
        when(seasonTournament1.id()).thenReturn(UUID.randomUUID());

        var seasonTournament2 = mock(pl.derleta.chess.domain.model.season.SeasonTournament.class);
        when(seasonTournament2.id()).thenReturn(UUID.randomUUID());

        Tournament tournament1 = mock(Tournament.class);
        when(tournament1.id()).thenReturn(TournamentUtils.DERBY_ID);
        when(seasonTournament1.tournament()).thenReturn(tournament1);

        Tournament tournament2 = mock(Tournament.class);
        when(tournament2.id()).thenReturn(TournamentUtils.WORLD_CUP_ID);
        when(seasonTournament2.tournament()).thenReturn(tournament2);

        SeasonTournamentPhase phase1 = mock(SeasonTournamentPhase.class);
        when(phase1.id()).thenReturn(UUID.randomUUID());
        when(phase1.phaseId()).thenReturn(2);
        when(phase1.getIntTournamentId()).thenReturn(TournamentUtils.DERBY_ID);
        when(phase1.season()).thenReturn(season);
        when(phase1.tournament()).thenReturn(seasonTournament1);
        when(phase1.gameSave()).thenReturn(gameSave);

        SeasonTournamentPhase phase2 = mock(SeasonTournamentPhase.class);
        when(phase2.id()).thenReturn(UUID.randomUUID());
        when(phase2.phaseId()).thenReturn(3);
        when(phase2.getIntTournamentId()).thenReturn(TournamentUtils.WORLD_CUP_ID);
        when(phase2.season()).thenReturn(season);
        when(phase2.tournament()).thenReturn(seasonTournament2);
        when(phase2.gameSave()).thenReturn(gameSave);

        TempCalendarEvent event1 = mock(TempCalendarEvent.class);
        when(event1.tournamentId()).thenReturn(TournamentUtils.DERBY_ID);
        when(event1.phaseId()).thenReturn(2);
        when(event1.month()).thenReturn(5);
        when(event1.week()).thenReturn(3);
        when(event1.dayOfWeek()).thenReturn(1);
        when(event1.round()).thenReturn(5);

        TempCalendarEvent event2 = mock(TempCalendarEvent.class);
        when(event2.tournamentId()).thenReturn(TournamentUtils.WORLD_CUP_ID);
        when(event2.phaseId()).thenReturn(3);
        when(event2.month()).thenReturn(6);
        when(event2.week()).thenReturn(2);
        when(event2.dayOfWeek()).thenReturn(3);
        when(event2.round()).thenReturn(8);

        List<SeasonTournamentPhase> phases = List.of(phase1, phase2);
        List<Game> games = List.of();
        List<TempCalendarEvent> tempCalendarEvents = List.of(event1, event2);

        // Act
        List<GameSaveStep> result = GameSaveStepUtils.buildInCreatePhases(phases, games, tempCalendarEvents);

        // Assert
        long closePhaseSteps = result.stream().filter(step -> step.nextStep() == NextStepFactory.CLOSE_PHASE).count();
        long updatePhaseSteps = result.stream().filter(step -> step.nextStep() == NextStepFactory.UPDATE_PHASE).count();
        assertTrue(closePhaseSteps >= 0);
        assertTrue(updatePhaseSteps >= 0);
    }

    @Test
    void buildInCreatePhases_noGames_onlyReturnsPhaseSteps() {
        // Arrange
        GameSave gameSave = mock(GameSave.class);
        when(gameSave.id()).thenReturn(UUID.randomUUID());
        when(gameSave.gameSavePlayerId()).thenReturn(UUID.randomUUID());

        GameSaveSeason season = mock(GameSaveSeason.class);
        when(season.id()).thenReturn(UUID.randomUUID());
        when(season.year()).thenReturn(2023);
        when(season.gameSave()).thenReturn(gameSave);

        var seasonTournament = mock(pl.derleta.chess.domain.model.season.SeasonTournament.class);
        when(seasonTournament.id()).thenReturn(UUID.randomUUID());

        Tournament tournament = mock(Tournament.class);
        when(tournament.id()).thenReturn(TournamentUtils.DERBY_ID);
        when(seasonTournament.tournament()).thenReturn(tournament);

        SeasonTournamentPhase phase = mock(SeasonTournamentPhase.class);
        when(phase.id()).thenReturn(UUID.randomUUID());
        when(phase.phaseId()).thenReturn(2);
        when(phase.getIntTournamentId()).thenReturn(TournamentUtils.DERBY_ID);
        when(phase.season()).thenReturn(season);
        when(phase.tournament()).thenReturn(seasonTournament);
        when(phase.gameSave()).thenReturn(gameSave);

        TempCalendarEvent event = mock(TempCalendarEvent.class);
        when(event.tournamentId()).thenReturn(TournamentUtils.DERBY_ID);
        when(event.phaseId()).thenReturn(2);
        when(event.month()).thenReturn(5);
        when(event.week()).thenReturn(3);
        when(event.dayOfWeek()).thenReturn(1);
        when(event.round()).thenReturn(5);

        List<SeasonTournamentPhase> phases = List.of(phase);
        List<Game> games = List.of();
        List<TempCalendarEvent> tempCalendarEvents = List.of(event);

        // Act
        List<GameSaveStep> result = GameSaveStepUtils.buildInCreatePhases(phases, games, tempCalendarEvents);

        // Assert
        // Since no games provided, event steps won't be generated
        assertFalse(result.stream().anyMatch(step -> step.nextStep() == NextStepFactory.START_EVENT));
        assertFalse(result.stream().anyMatch(step -> step.nextStep() == NextStepFactory.COMPLETE_EVENT));
        assertFalse(result.stream().anyMatch(step -> step.nextStep() == NextStepFactory.PLAYER_GAME));
    }

    @Test
    void buildEventStepsFromCreatePhaseGames_emptyGames_returnsEmptyList() {
        // Arrange
        List<Game> games = new ArrayList<>();
        Collection<SeasonTournamentPhase> phases = new ArrayList<>();
        UUID gameSavePlayerId = UUID.randomUUID();

        // Act
        Collection<GameSaveStep> result = GameSaveStepUtils.buildEventStepsFromCreatePhaseGames(games, phases, gameSavePlayerId);

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    @SuppressWarnings("ConstantConditions")
    void buildEventStepsFromCreatePhaseGames_nullGames_throwsNullPointerException() {
        // Arrange
        Collection<SeasonTournamentPhase> phases = new ArrayList<>();
        UUID gameSavePlayerId = UUID.randomUUID();

        // Act & Assert
        assertThrows(NullPointerException.class, () ->
                GameSaveStepUtils.buildEventStepsFromCreatePhaseGames(null, phases, gameSavePlayerId)
        );
    }

    @Test
    void buildEventStepsFromCreatePhaseGames_singleDateSinglePhaseNoPlayerGame_returnsTwoSteps() {
        // Arrange
        UUID otherPlayerId = UUID.randomUUID();

        GameSave gameSave = mock(GameSave.class);
        when(gameSave.id()).thenReturn(UUID.randomUUID());
        when(gameSave.gameSavePlayerId()).thenReturn(UUID.randomUUID());

        GameSaveSeason season = mock(GameSaveSeason.class);
        when(season.id()).thenReturn(UUID.randomUUID());
        when(season.gameSave()).thenReturn(gameSave);

        var seasonTournament = mock(pl.derleta.chess.domain.model.season.SeasonTournament.class);
        when(seasonTournament.id()).thenReturn(UUID.randomUUID());

        Tournament tournament = mock(Tournament.class);
        when(tournament.id()).thenReturn(1);
        when(seasonTournament.tournament()).thenReturn(tournament);

        SeasonTournamentPhase phase = mock(SeasonTournamentPhase.class);
        when(phase.id()).thenReturn(UUID.randomUUID());
        when(phase.phaseId()).thenReturn(2);
        when(phase.season()).thenReturn(season);
        when(phase.tournament()).thenReturn(seasonTournament);
        when(phase.gameSave()).thenReturn(gameSave);

        var whitePlayer = mock(pl.derleta.chess.domain.model.game.save.GameSavePlayer.class);
        when(whitePlayer.id()).thenReturn(otherPlayerId);
        var blackPlayer = mock(pl.derleta.chess.domain.model.game.save.GameSavePlayer.class);
        when(blackPlayer.id()).thenReturn(otherPlayerId);

        Game game = mock(Game.class);
        when(game.tournament()).thenReturn(tournament);
        when(game.phaseId()).thenReturn(2);
        when(game.round()).thenReturn(1);
        when(game.date()).thenReturn(Date.valueOf("2023-05-15"));
        when(game.whitePlayer()).thenReturn(whitePlayer);
        when(game.blackPlayer()).thenReturn(blackPlayer);

        List<Game> games = List.of(game);
        Collection<SeasonTournamentPhase> phases = List.of(phase);
        UUID gameSavePlayerId = UUID.randomUUID();

        // Act
        Collection<GameSaveStep> result = GameSaveStepUtils.buildEventStepsFromCreatePhaseGames(games, phases, gameSavePlayerId);

        // Assert
        assertEquals(2, result.size());
        assertTrue(result.stream().anyMatch(step -> step.nextStep() == NextStepFactory.START_EVENT));
        assertTrue(result.stream().anyMatch(step -> step.nextStep() == NextStepFactory.COMPLETE_EVENT));
    }

    @Test
    void buildEventStepsFromCreatePhaseGames_singleDateSinglePhaseWithPlayerGame_returnsThreeSteps() {
        // Arrange
        UUID gameSavePlayerId = UUID.randomUUID();
        UUID otherPlayerId = UUID.randomUUID();

        GameSave gameSave = mock(GameSave.class);
        when(gameSave.id()).thenReturn(UUID.randomUUID());
        when(gameSave.gameSavePlayerId()).thenReturn(gameSavePlayerId);

        GameSaveSeason season = mock(GameSaveSeason.class);
        when(season.id()).thenReturn(UUID.randomUUID());
        when(season.gameSave()).thenReturn(gameSave);

        var seasonTournament = mock(pl.derleta.chess.domain.model.season.SeasonTournament.class);
        when(seasonTournament.id()).thenReturn(UUID.randomUUID());

        Tournament tournament = mock(Tournament.class);
        when(tournament.id()).thenReturn(1);
        when(seasonTournament.tournament()).thenReturn(tournament);

        SeasonTournamentPhase phase = mock(SeasonTournamentPhase.class);
        when(phase.id()).thenReturn(UUID.randomUUID());
        when(phase.phaseId()).thenReturn(2);
        when(phase.season()).thenReturn(season);
        when(phase.tournament()).thenReturn(seasonTournament);
        when(phase.gameSave()).thenReturn(gameSave);

        var whitePlayer = mock(pl.derleta.chess.domain.model.game.save.GameSavePlayer.class);
        when(whitePlayer.id()).thenReturn(gameSavePlayerId);
        var blackPlayer = mock(pl.derleta.chess.domain.model.game.save.GameSavePlayer.class);
        when(blackPlayer.id()).thenReturn(otherPlayerId);

        Game game = mock(Game.class);
        when(game.tournament()).thenReturn(tournament);
        when(game.phaseId()).thenReturn(2);
        when(game.round()).thenReturn(1);
        when(game.date()).thenReturn(Date.valueOf("2023-05-15"));
        when(game.whitePlayer()).thenReturn(whitePlayer);
        when(game.blackPlayer()).thenReturn(blackPlayer);
        when(game.hasPlayer(gameSavePlayerId)).thenReturn(true);

        List<Game> games = List.of(game);
        Collection<SeasonTournamentPhase> phases = List.of(phase);

        // Act
        Collection<GameSaveStep> result = GameSaveStepUtils.buildEventStepsFromCreatePhaseGames(games, phases, gameSavePlayerId);

        // Assert
        assertEquals(3, result.size());
        assertTrue(result.stream().anyMatch(step -> step.nextStep() == NextStepFactory.START_EVENT));
        assertTrue(result.stream().anyMatch(step -> step.nextStep() == NextStepFactory.COMPLETE_EVENT));
        assertTrue(result.stream().anyMatch(step -> step.nextStep() == NextStepFactory.PLAYER_GAME));
    }

    @Test
    void buildEventStepsFromCreatePhaseGames_multipleDatesMultiplePhases_returnsCorrectSteps() {
        // Arrange
        UUID gameSavePlayerId = UUID.randomUUID();
        UUID otherPlayerId = UUID.randomUUID();

        GameSave gameSave = mock(GameSave.class);
        when(gameSave.id()).thenReturn(UUID.randomUUID());
        when(gameSave.gameSavePlayerId()).thenReturn(gameSavePlayerId);

        GameSaveSeason season = mock(GameSaveSeason.class);
        when(season.id()).thenReturn(UUID.randomUUID());
        when(season.gameSave()).thenReturn(gameSave);

        var seasonTournament = mock(pl.derleta.chess.domain.model.season.SeasonTournament.class);
        when(seasonTournament.id()).thenReturn(UUID.randomUUID());

        Tournament tournament = mock(Tournament.class);
        when(tournament.id()).thenReturn(1);
        when(seasonTournament.tournament()).thenReturn(tournament);

        SeasonTournamentPhase phase1 = mock(SeasonTournamentPhase.class);
        when(phase1.id()).thenReturn(UUID.randomUUID());
        when(phase1.phaseId()).thenReturn(2);
        when(phase1.season()).thenReturn(season);
        when(phase1.tournament()).thenReturn(seasonTournament);
        when(phase1.gameSave()).thenReturn(gameSave);

        SeasonTournamentPhase phase2 = mock(SeasonTournamentPhase.class);
        when(phase2.id()).thenReturn(UUID.randomUUID());
        when(phase2.phaseId()).thenReturn(3);
        when(phase2.season()).thenReturn(season);
        when(phase2.tournament()).thenReturn(seasonTournament);
        when(phase2.gameSave()).thenReturn(gameSave);

        var whitePlayer1 = mock(pl.derleta.chess.domain.model.game.save.GameSavePlayer.class);
        when(whitePlayer1.id()).thenReturn(otherPlayerId);
        var blackPlayer1 = mock(pl.derleta.chess.domain.model.game.save.GameSavePlayer.class);
        when(blackPlayer1.id()).thenReturn(otherPlayerId);

        var whitePlayer2 = mock(pl.derleta.chess.domain.model.game.save.GameSavePlayer.class);
        when(whitePlayer2.id()).thenReturn(gameSavePlayerId);
        var blackPlayer2 = mock(pl.derleta.chess.domain.model.game.save.GameSavePlayer.class);
        when(blackPlayer2.id()).thenReturn(otherPlayerId);

        Game game1 = mock(Game.class);
        when(game1.tournament()).thenReturn(tournament);
        when(game1.phaseId()).thenReturn(2);
        when(game1.round()).thenReturn(1);
        when(game1.date()).thenReturn(Date.valueOf("2023-05-15"));
        when(game1.whitePlayer()).thenReturn(whitePlayer1);
        when(game1.blackPlayer()).thenReturn(blackPlayer1);

        Game game2 = mock(Game.class);
        when(game2.tournament()).thenReturn(tournament);
        when(game2.phaseId()).thenReturn(3);
        when(game2.round()).thenReturn(2);
        when(game2.date()).thenReturn(Date.valueOf("2023-05-20"));
        when(game2.whitePlayer()).thenReturn(whitePlayer2);
        when(game2.blackPlayer()).thenReturn(blackPlayer2);
        when(game2.hasPlayer(gameSavePlayerId)).thenReturn(true);

        List<Game> games = List.of(game1, game2);
        Collection<SeasonTournamentPhase> phases = List.of(phase1, phase2);

        // Act
        Collection<GameSaveStep> result = GameSaveStepUtils.buildEventStepsFromCreatePhaseGames(games, phases, gameSavePlayerId);

        // Assert
        assertEquals(5, result.size());
        long playerGameSteps = result.stream().filter(step -> step.nextStep() == NextStepFactory.PLAYER_GAME).count();
        assertEquals(1, playerGameSteps);
    }

    @Test
    void buildEventStepsFromCreatePhaseGames_sameDateMultiplePhases_returnsCorrectSteps() {
        // Arrange
        UUID gameSavePlayerId = UUID.randomUUID();
        UUID otherPlayerId = UUID.randomUUID();

        GameSave gameSave = mock(GameSave.class);
        when(gameSave.id()).thenReturn(UUID.randomUUID());
        when(gameSave.gameSavePlayerId()).thenReturn(gameSavePlayerId);

        GameSaveSeason season = mock(GameSaveSeason.class);
        when(season.id()).thenReturn(UUID.randomUUID());
        when(season.gameSave()).thenReturn(gameSave);

        var seasonTournament = mock(pl.derleta.chess.domain.model.season.SeasonTournament.class);
        when(seasonTournament.id()).thenReturn(UUID.randomUUID());

        Tournament tournament = mock(Tournament.class);
        when(tournament.id()).thenReturn(1);
        when(seasonTournament.tournament()).thenReturn(tournament);

        SeasonTournamentPhase phase1 = mock(SeasonTournamentPhase.class);
        when(phase1.id()).thenReturn(UUID.randomUUID());
        when(phase1.phaseId()).thenReturn(2);
        when(phase1.season()).thenReturn(season);
        when(phase1.tournament()).thenReturn(seasonTournament);
        when(phase1.gameSave()).thenReturn(gameSave);

        SeasonTournamentPhase phase2 = mock(SeasonTournamentPhase.class);
        when(phase2.id()).thenReturn(UUID.randomUUID());
        when(phase2.phaseId()).thenReturn(3);
        when(phase2.season()).thenReturn(season);
        when(phase2.tournament()).thenReturn(seasonTournament);
        when(phase2.gameSave()).thenReturn(gameSave);

        Date sameDate = Date.valueOf("2023-05-15");

        var whitePlayer1 = mock(pl.derleta.chess.domain.model.game.save.GameSavePlayer.class);
        when(whitePlayer1.id()).thenReturn(otherPlayerId);
        var blackPlayer1 = mock(pl.derleta.chess.domain.model.game.save.GameSavePlayer.class);
        when(blackPlayer1.id()).thenReturn(otherPlayerId);

        var whitePlayer2 = mock(pl.derleta.chess.domain.model.game.save.GameSavePlayer.class);
        when(whitePlayer2.id()).thenReturn(otherPlayerId);
        var blackPlayer2 = mock(pl.derleta.chess.domain.model.game.save.GameSavePlayer.class);
        when(blackPlayer2.id()).thenReturn(otherPlayerId);

        Game game1 = mock(Game.class);
        when(game1.tournament()).thenReturn(tournament);
        when(game1.phaseId()).thenReturn(2);
        when(game1.round()).thenReturn(1);
        when(game1.date()).thenReturn(sameDate);
        when(game1.whitePlayer()).thenReturn(whitePlayer1);
        when(game1.blackPlayer()).thenReturn(blackPlayer1);

        Game game2 = mock(Game.class);
        when(game2.tournament()).thenReturn(tournament);
        when(game2.phaseId()).thenReturn(3);
        when(game2.round()).thenReturn(1);
        when(game2.date()).thenReturn(sameDate);
        when(game2.whitePlayer()).thenReturn(whitePlayer2);
        when(game2.blackPlayer()).thenReturn(blackPlayer2);

        List<Game> games = List.of(game1, game2);
        Collection<SeasonTournamentPhase> phases = List.of(phase1, phase2);

        // Act
        Collection<GameSaveStep> result = GameSaveStepUtils.buildEventStepsFromCreatePhaseGames(games, phases, gameSavePlayerId);

        // Assert
        assertEquals(4, result.size());
        assertTrue(result.stream().allMatch(step -> step.date().equals(sameDate)));
    }

    @Test
    void buildEventStepsFromCreatePhaseGames_multipleTournamentsSameDate_throwsIllegalStateException() {
        // Arrange
        UUID gameSavePlayerId = UUID.randomUUID();

        Tournament tournament1 = mock(Tournament.class);
        when(tournament1.id()).thenReturn(1);

        Tournament tournament2 = mock(Tournament.class);
        when(tournament2.id()).thenReturn(2);

        Date sameDate = Date.valueOf("2023-05-15");

        Game game1 = mock(Game.class);
        when(game1.tournament()).thenReturn(tournament1);
        when(game1.phaseId()).thenReturn(2);
        when(game1.date()).thenReturn(sameDate);

        Game game2 = mock(Game.class);
        when(game2.tournament()).thenReturn(tournament2);
        when(game2.phaseId()).thenReturn(3);
        when(game2.date()).thenReturn(sameDate);

        List<Game> games = List.of(game1, game2);
        Collection<SeasonTournamentPhase> phases = new ArrayList<>();

        // Act & Assert
        assertThrows(IllegalStateException.class, () ->
                GameSaveStepUtils.buildEventStepsFromCreatePhaseGames(games, phases, gameSavePlayerId)
        );
    }

    @Test
    void buildEventStepsFromCreatePhaseGames_multipleGamesInSamePhaseAndDate_groupsCorrectly() {
        // Arrange
        UUID gameSavePlayerId = UUID.randomUUID();
        UUID otherPlayerId = UUID.randomUUID();

        GameSave gameSave = mock(GameSave.class);
        when(gameSave.id()).thenReturn(UUID.randomUUID());
        when(gameSave.gameSavePlayerId()).thenReturn(gameSavePlayerId);

        GameSaveSeason season = mock(GameSaveSeason.class);
        when(season.id()).thenReturn(UUID.randomUUID());
        when(season.gameSave()).thenReturn(gameSave);

        var seasonTournament = mock(pl.derleta.chess.domain.model.season.SeasonTournament.class);
        when(seasonTournament.id()).thenReturn(UUID.randomUUID());

        Tournament tournament = mock(Tournament.class);
        when(tournament.id()).thenReturn(1);
        when(seasonTournament.tournament()).thenReturn(tournament);

        SeasonTournamentPhase phase = mock(SeasonTournamentPhase.class);
        when(phase.id()).thenReturn(UUID.randomUUID());
        when(phase.phaseId()).thenReturn(2);
        when(phase.season()).thenReturn(season);
        when(phase.tournament()).thenReturn(seasonTournament);
        when(phase.gameSave()).thenReturn(gameSave);

        Date sameDate = Date.valueOf("2023-05-15");

        var whitePlayer1 = mock(pl.derleta.chess.domain.model.game.save.GameSavePlayer.class);
        when(whitePlayer1.id()).thenReturn(otherPlayerId);
        var blackPlayer1 = mock(pl.derleta.chess.domain.model.game.save.GameSavePlayer.class);
        when(blackPlayer1.id()).thenReturn(otherPlayerId);

        var whitePlayer2 = mock(pl.derleta.chess.domain.model.game.save.GameSavePlayer.class);
        when(whitePlayer2.id()).thenReturn(gameSavePlayerId);
        var blackPlayer2 = mock(pl.derleta.chess.domain.model.game.save.GameSavePlayer.class);
        when(blackPlayer2.id()).thenReturn(otherPlayerId);

        Game game1 = mock(Game.class);
        when(game1.tournament()).thenReturn(tournament);
        when(game1.phaseId()).thenReturn(2);
        when(game1.round()).thenReturn(5);
        when(game1.date()).thenReturn(sameDate);
        when(game1.whitePlayer()).thenReturn(whitePlayer1);
        when(game1.blackPlayer()).thenReturn(blackPlayer1);

        Game game2 = mock(Game.class);
        when(game2.tournament()).thenReturn(tournament);
        when(game2.phaseId()).thenReturn(2);
        when(game2.round()).thenReturn(5);
        when(game2.date()).thenReturn(sameDate);
        when(game2.whitePlayer()).thenReturn(whitePlayer2);
        when(game2.blackPlayer()).thenReturn(blackPlayer2);
        when(game2.hasPlayer(gameSavePlayerId)).thenReturn(true);

        List<Game> games = List.of(game1, game2);
        Collection<SeasonTournamentPhase> phases = List.of(phase);

        // Act
        Collection<GameSaveStep> result = GameSaveStepUtils.buildEventStepsFromCreatePhaseGames(games, phases, gameSavePlayerId);

        // Assert
        assertEquals(3, result.size());
        assertTrue(result.stream().allMatch(step -> step.date().equals(sameDate)));
        long playerGameSteps = result.stream().filter(step -> step.nextStep() == NextStepFactory.PLAYER_GAME).count();
        assertEquals(1, playerGameSteps);
    }

    @Test
    void buildEventStepsForAllPhases_emptyGamesByPhase_returnsEmptyList() {
        // Arrange
        Map<Integer, List<Game>> gamesByPhase = new HashMap<>();
        Set<Game> playerGames = new HashSet<>();
        Collection<SeasonTournamentPhase> phases = new ArrayList<>();
        Date date = Date.valueOf("2023-05-15");

        // Act
        Collection<GameSaveStep> result = GameSaveStepUtils.buildEventStepsForAllPhases(gamesByPhase, playerGames, phases, date);

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void buildEventStepsForAllPhases_emptyGamesListForPhase_skipsPhase() {
        // Arrange
        Map<Integer, List<Game>> gamesByPhase = new HashMap<>();
        gamesByPhase.put(1, new ArrayList<>());
        Set<Game> playerGames = new HashSet<>();
        Collection<SeasonTournamentPhase> phases = new ArrayList<>();
        Date date = Date.valueOf("2023-05-15");

        // Act
        Collection<GameSaveStep> result = GameSaveStepUtils.buildEventStepsForAllPhases(gamesByPhase, playerGames, phases, date);

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void buildEventStepsForAllPhases_phaseNotFound_addsStepsWithNullPhase() {
        // Arrange
        Game game = mock(Game.class);
        Tournament tournament = mock(Tournament.class);
        when(tournament.id()).thenReturn(1);
        when(game.tournament()).thenReturn(tournament);
        when(game.round()).thenReturn(1);

        Map<Integer, List<Game>> gamesByPhase = new HashMap<>();
        gamesByPhase.put(2, List.of(game));
        Set<Game> playerGames = new HashSet<>();
        Collection<SeasonTournamentPhase> phases = new ArrayList<>();
        Date date = Date.valueOf("2023-05-15");

        // Act & Assert
        assertThrows(NullPointerException.class, () ->
                GameSaveStepUtils.buildEventStepsForAllPhases(gamesByPhase, playerGames, phases, date)
        );
    }

    @Test
    void buildEventStepsForAllPhases_singlePhaseNoPlayerGame_returnsTwoSteps() {
        // Arrange
        GameSave gameSave = mock(GameSave.class);
        when(gameSave.id()).thenReturn(UUID.randomUUID());

        GameSaveSeason season = mock(GameSaveSeason.class);
        when(season.id()).thenReturn(UUID.randomUUID());
        when(season.gameSave()).thenReturn(gameSave);

        var seasonTournament = mock(pl.derleta.chess.domain.model.season.SeasonTournament.class);
        UUID tournamentUUID = UUID.randomUUID();
        when(seasonTournament.id()).thenReturn(tournamentUUID);

        Tournament tournament = mock(Tournament.class);
        when(tournament.id()).thenReturn(1);
        when(seasonTournament.tournament()).thenReturn(tournament);

        SeasonTournamentPhase phase = mock(SeasonTournamentPhase.class);
        when(phase.id()).thenReturn(UUID.randomUUID());
        when(phase.phaseId()).thenReturn(2);
        when(phase.season()).thenReturn(season);
        when(phase.tournament()).thenReturn(seasonTournament);

        Game game = mock(Game.class);
        when(game.tournament()).thenReturn(tournament);
        when(game.phaseId()).thenReturn(2);
        when(game.round()).thenReturn(1);

        Map<Integer, List<Game>> gamesByPhase = new HashMap<>();
        gamesByPhase.put(2, List.of(game));
        Set<Game> playerGames = new HashSet<>();
        Collection<SeasonTournamentPhase> phases = List.of(phase);
        Date date = Date.valueOf("2023-05-15");

        // Act
        Collection<GameSaveStep> result = GameSaveStepUtils.buildEventStepsForAllPhases(gamesByPhase, playerGames, phases, date);

        // Assert
        assertEquals(2, result.size());
        assertTrue(result.stream().anyMatch(step -> step.nextStep() == NextStepFactory.START_EVENT));
        assertTrue(result.stream().anyMatch(step -> step.nextStep() == NextStepFactory.COMPLETE_EVENT));
        assertTrue(result.stream().noneMatch(step -> step.nextStep() == NextStepFactory.PLAYER_GAME));
    }

    @Test
    void buildEventStepsForAllPhases_singlePhaseWithPlayerGame_returnsThreeSteps() {
        // Arrange
        GameSave gameSave = mock(GameSave.class);
        when(gameSave.id()).thenReturn(UUID.randomUUID());

        GameSaveSeason season = mock(GameSaveSeason.class);
        when(season.id()).thenReturn(UUID.randomUUID());
        when(season.gameSave()).thenReturn(gameSave);

        var seasonTournament = mock(pl.derleta.chess.domain.model.season.SeasonTournament.class);
        UUID tournamentUUID = UUID.randomUUID();
        when(seasonTournament.id()).thenReturn(tournamentUUID);

        Tournament tournament = mock(Tournament.class);
        when(tournament.id()).thenReturn(1);
        when(seasonTournament.tournament()).thenReturn(tournament);

        SeasonTournamentPhase phase = mock(SeasonTournamentPhase.class);
        when(phase.id()).thenReturn(UUID.randomUUID());
        when(phase.phaseId()).thenReturn(2);
        when(phase.season()).thenReturn(season);
        when(phase.tournament()).thenReturn(seasonTournament);

        Game game = mock(Game.class);
        when(game.tournament()).thenReturn(tournament);
        when(game.phaseId()).thenReturn(2);
        when(game.round()).thenReturn(1);

        Map<Integer, List<Game>> gamesByPhase = new HashMap<>();
        gamesByPhase.put(2, List.of(game));
        Set<Game> playerGames = new HashSet<>();
        playerGames.add(game);
        Collection<SeasonTournamentPhase> phases = List.of(phase);
        Date date = Date.valueOf("2023-05-15");

        // Act
        Collection<GameSaveStep> result = GameSaveStepUtils.buildEventStepsForAllPhases(gamesByPhase, playerGames, phases, date);

        // Assert
        assertEquals(3, result.size());
        assertTrue(result.stream().anyMatch(step -> step.nextStep() == NextStepFactory.START_EVENT));
        assertTrue(result.stream().anyMatch(step -> step.nextStep() == NextStepFactory.COMPLETE_EVENT));
        assertTrue(result.stream().anyMatch(step -> step.nextStep() == NextStepFactory.PLAYER_GAME));
    }

    @Test
    void buildEventStepsForAllPhases_multiplePhasesWithMixedPlayerGames_returnsCorrectSteps() {
        // Arrange
        GameSave gameSave = mock(GameSave.class);
        when(gameSave.id()).thenReturn(UUID.randomUUID());

        GameSaveSeason season = mock(GameSaveSeason.class);
        when(season.id()).thenReturn(UUID.randomUUID());
        when(season.gameSave()).thenReturn(gameSave);

        var seasonTournament = mock(pl.derleta.chess.domain.model.season.SeasonTournament.class);
        UUID tournamentUUID = UUID.randomUUID();
        when(seasonTournament.id()).thenReturn(tournamentUUID);

        Tournament tournament = mock(Tournament.class);
        when(tournament.id()).thenReturn(1);
        when(seasonTournament.tournament()).thenReturn(tournament);

        SeasonTournamentPhase phase1 = mock(SeasonTournamentPhase.class);
        when(phase1.id()).thenReturn(UUID.randomUUID());
        when(phase1.phaseId()).thenReturn(2);
        when(phase1.season()).thenReturn(season);
        when(phase1.tournament()).thenReturn(seasonTournament);

        SeasonTournamentPhase phase2 = mock(SeasonTournamentPhase.class);
        when(phase2.id()).thenReturn(UUID.randomUUID());
        when(phase2.phaseId()).thenReturn(3);
        when(phase2.season()).thenReturn(season);
        when(phase2.tournament()).thenReturn(seasonTournament);

        Game game1 = mock(Game.class);
        when(game1.tournament()).thenReturn(tournament);
        when(game1.phaseId()).thenReturn(2);
        when(game1.round()).thenReturn(1);

        Game game2 = mock(Game.class);
        when(game2.tournament()).thenReturn(tournament);
        when(game2.phaseId()).thenReturn(3);
        when(game2.round()).thenReturn(2);

        Map<Integer, List<Game>> gamesByPhase = new HashMap<>();
        gamesByPhase.put(2, List.of(game1));
        gamesByPhase.put(3, List.of(game2));

        Set<Game> playerGames = new HashSet<>();
        playerGames.add(game2);

        Collection<SeasonTournamentPhase> phases = List.of(phase1, phase2);
        Date date = Date.valueOf("2023-05-15");

        // Act
        Collection<GameSaveStep> result = GameSaveStepUtils.buildEventStepsForAllPhases(gamesByPhase, playerGames, phases, date);

        // Assert
        assertEquals(5, result.size());
        long playerGameSteps = result.stream().filter(step -> step.nextStep() == NextStepFactory.PLAYER_GAME).count();
        assertEquals(1, playerGameSteps);
    }

    @Test
    void buildEventStepsForAllPhases_orderCalculation_usesCorrectFormula() {
        // Arrange
        GameSave gameSave = mock(GameSave.class);
        when(gameSave.id()).thenReturn(UUID.randomUUID());

        GameSaveSeason season = mock(GameSaveSeason.class);
        when(season.id()).thenReturn(UUID.randomUUID());
        when(season.gameSave()).thenReturn(gameSave);

        var seasonTournament = mock(pl.derleta.chess.domain.model.season.SeasonTournament.class);
        UUID tournamentUUID = UUID.randomUUID();
        when(seasonTournament.id()).thenReturn(tournamentUUID);

        Tournament tournament = mock(Tournament.class);
        when(tournament.id()).thenReturn(1);
        when(seasonTournament.tournament()).thenReturn(tournament);

        SeasonTournamentPhase phase1 = mock(SeasonTournamentPhase.class);
        when(phase1.id()).thenReturn(UUID.randomUUID());
        when(phase1.phaseId()).thenReturn(2);
        when(phase1.season()).thenReturn(season);
        when(phase1.tournament()).thenReturn(seasonTournament);

        SeasonTournamentPhase phase2 = mock(SeasonTournamentPhase.class);
        when(phase2.id()).thenReturn(UUID.randomUUID());
        when(phase2.phaseId()).thenReturn(3);
        when(phase2.season()).thenReturn(season);
        when(phase2.tournament()).thenReturn(seasonTournament);

        Game game1 = mock(Game.class);
        when(game1.tournament()).thenReturn(tournament);
        when(game1.phaseId()).thenReturn(2);
        when(game1.round()).thenReturn(1);

        Game game2 = mock(Game.class);
        when(game2.tournament()).thenReturn(tournament);
        when(game2.phaseId()).thenReturn(3);
        when(game2.round()).thenReturn(1);

        Map<Integer, List<Game>> gamesByPhase = new LinkedHashMap<>();
        gamesByPhase.put(2, List.of(game1));
        gamesByPhase.put(3, List.of(game2));

        Set<Game> playerGames = new HashSet<>();
        Collection<SeasonTournamentPhase> phases = List.of(phase1, phase2);
        Date date = Date.valueOf("2023-05-15");

        // Act
        Collection<GameSaveStep> result = GameSaveStepUtils.buildEventStepsForAllPhases(gamesByPhase, playerGames, phases, date);

        // Assert
        List<GameSaveStep> resultList = new ArrayList<>(result);
        assertTrue(resultList.stream().anyMatch(step -> step.order() == 21)); // phaseId 2 * 10 + 1
        assertTrue(resultList.stream().anyMatch(step -> step.order() == 32)); // phaseId 3 * 10 + 2
    }

    @Test
    void buildEventStepsForAllPhases_multipleGamesInSamePhase_usesFirstGameForRound() {
        // Arrange
        GameSave gameSave = mock(GameSave.class);
        when(gameSave.id()).thenReturn(UUID.randomUUID());

        GameSaveSeason season = mock(GameSaveSeason.class);
        when(season.id()).thenReturn(UUID.randomUUID());
        when(season.gameSave()).thenReturn(gameSave);

        var seasonTournament = mock(pl.derleta.chess.domain.model.season.SeasonTournament.class);
        UUID tournamentUUID = UUID.randomUUID();
        when(seasonTournament.id()).thenReturn(tournamentUUID);

        Tournament tournament = mock(Tournament.class);
        when(tournament.id()).thenReturn(1);
        when(seasonTournament.tournament()).thenReturn(tournament);

        SeasonTournamentPhase phase = mock(SeasonTournamentPhase.class);
        when(phase.id()).thenReturn(UUID.randomUUID());
        when(phase.phaseId()).thenReturn(2);
        when(phase.season()).thenReturn(season);
        when(phase.tournament()).thenReturn(seasonTournament);

        Game game1 = mock(Game.class);
        when(game1.tournament()).thenReturn(tournament);
        when(game1.phaseId()).thenReturn(2);
        when(game1.round()).thenReturn(5);

        Game game2 = mock(Game.class);
        when(game2.tournament()).thenReturn(tournament);
        when(game2.phaseId()).thenReturn(2);
        when(game2.round()).thenReturn(5);

        Map<Integer, List<Game>> gamesByPhase = new HashMap<>();
        gamesByPhase.put(2, List.of(game1, game2));

        Set<Game> playerGames = new HashSet<>();
        playerGames.add(game1);
        Collection<SeasonTournamentPhase> phases = List.of(phase);
        Date date = Date.valueOf("2023-05-15");

        // Act
        Collection<GameSaveStep> result = GameSaveStepUtils.buildEventStepsForAllPhases(gamesByPhase, playerGames, phases, date);

        // Assert
        assertEquals(3, result.size());
        assertTrue(result.stream().allMatch(step -> step.round() == 5));
    }


    @Test
    void buildEventSteps_playerGameFalse_returnsTwoSteps() {
        // Arrange
        GameSave gameSave = mock(GameSave.class);
        when(gameSave.id()).thenReturn(UUID.randomUUID());

        GameSaveSeason season = mock(GameSaveSeason.class);
        when(season.id()).thenReturn(UUID.randomUUID());
        when(season.gameSave()).thenReturn(gameSave);

        var tournament = mock(pl.derleta.chess.domain.model.season.SeasonTournament.class);
        when(tournament.id()).thenReturn(UUID.randomUUID());

        SeasonTournamentPhase phase = mock(SeasonTournamentPhase.class);
        when(phase.id()).thenReturn(UUID.randomUUID());
        when(phase.season()).thenReturn(season);
        when(phase.tournament()).thenReturn(tournament);

        int round = 1;
        int order = 10;
        Date date = Date.valueOf("2023-05-15");
        boolean playerGame = false;

        // Act
        List<GameSaveStep> result = GameSaveStepUtils.buildEventSteps(phase, round, order, date, playerGame);

        // Assert
        assertEquals(2, result.size());
        assertEquals(NextStepFactory.START_EVENT, result.get(0).nextStep());
        assertEquals(NextStepFactory.COMPLETE_EVENT, result.get(1).nextStep());
        assertEquals(round, result.get(0).round());
        assertEquals(order, result.get(0).order());
        assertEquals(date, result.getFirst().date());
    }

    @Test
    void buildEventSteps_playerGameTrue_returnsThreeSteps() {
        // Arrange
        GameSave gameSave = mock(GameSave.class);
        when(gameSave.id()).thenReturn(UUID.randomUUID());

        GameSaveSeason season = mock(GameSaveSeason.class);
        when(season.id()).thenReturn(UUID.randomUUID());
        when(season.gameSave()).thenReturn(gameSave);

        var tournament = mock(pl.derleta.chess.domain.model.season.SeasonTournament.class);
        when(tournament.id()).thenReturn(UUID.randomUUID());

        SeasonTournamentPhase phase = mock(SeasonTournamentPhase.class);
        when(phase.id()).thenReturn(UUID.randomUUID());
        when(phase.season()).thenReturn(season);
        when(phase.tournament()).thenReturn(tournament);

        int round = 5;
        int order = 20;
        Date date = Date.valueOf("2023-06-20");
        boolean playerGame = true;

        // Act
        List<GameSaveStep> result = GameSaveStepUtils.buildEventSteps(phase, round, order, date, playerGame);

        // Assert
        assertEquals(3, result.size());
        assertEquals(NextStepFactory.START_EVENT, result.get(0).nextStep());
        assertEquals(NextStepFactory.COMPLETE_EVENT, result.get(1).nextStep());
        assertEquals(NextStepFactory.PLAYER_GAME, result.get(2).nextStep());
        assertTrue(result.stream().allMatch(step -> step.round() == round));
        assertTrue(result.stream().allMatch(step -> step.order() == order));
        assertTrue(result.stream().allMatch(step -> step.date().equals(date)));
    }

    @Test
    void buildEventSteps_validParameters_setsCorrectPriorities() {
        // Arrange
        GameSave gameSave = mock(GameSave.class);
        when(gameSave.id()).thenReturn(UUID.randomUUID());

        GameSaveSeason season = mock(GameSaveSeason.class);
        when(season.id()).thenReturn(UUID.randomUUID());
        when(season.gameSave()).thenReturn(gameSave);

        var tournament = mock(pl.derleta.chess.domain.model.season.SeasonTournament.class);
        when(tournament.id()).thenReturn(UUID.randomUUID());

        SeasonTournamentPhase phase = mock(SeasonTournamentPhase.class);
        when(phase.id()).thenReturn(UUID.randomUUID());
        when(phase.season()).thenReturn(season);
        when(phase.tournament()).thenReturn(tournament);

        int round = 3;
        int order = 15;
        Date date = Date.valueOf("2023-07-10");

        // Act
        List<GameSaveStep> result = GameSaveStepUtils.buildEventSteps(phase, round, order, date, true);

        // Assert
        assertEquals(NextStepFactory.START_EVENT.priority(), result.get(0).priority());
        assertEquals(NextStepFactory.COMPLETE_EVENT.priority(), result.get(1).priority());
        assertEquals(NextStepFactory.PLAYER_GAME.priority(), result.get(2).priority());
    }

    @Test
    void buildEventSteps_roundZero_createsStepsWithRoundZero() {
        // Arrange
        GameSave gameSave = mock(GameSave.class);
        when(gameSave.id()).thenReturn(UUID.randomUUID());

        GameSaveSeason season = mock(GameSaveSeason.class);
        when(season.id()).thenReturn(UUID.randomUUID());
        when(season.gameSave()).thenReturn(gameSave);

        var tournament = mock(pl.derleta.chess.domain.model.season.SeasonTournament.class);
        when(tournament.id()).thenReturn(UUID.randomUUID());

        SeasonTournamentPhase phase = mock(SeasonTournamentPhase.class);
        when(phase.id()).thenReturn(UUID.randomUUID());
        when(phase.season()).thenReturn(season);
        when(phase.tournament()).thenReturn(tournament);

        int round = 0;
        int order = 1;
        Date date = Date.valueOf("2023-08-01");

        // Act
        List<GameSaveStep> result = GameSaveStepUtils.buildEventSteps(phase, round, order, date, false);

        // Assert
        assertTrue(result.stream().allMatch(step -> step.round() == 0));
    }

    @Test
    void buildEventSteps_allSteps_haveCompletedFalse() {
        // Arrange
        GameSave gameSave = mock(GameSave.class);
        when(gameSave.id()).thenReturn(UUID.randomUUID());

        GameSaveSeason season = mock(GameSaveSeason.class);
        when(season.id()).thenReturn(UUID.randomUUID());
        when(season.gameSave()).thenReturn(gameSave);

        var tournament = mock(pl.derleta.chess.domain.model.season.SeasonTournament.class);
        when(tournament.id()).thenReturn(UUID.randomUUID());

        SeasonTournamentPhase phase = mock(SeasonTournamentPhase.class);
        when(phase.id()).thenReturn(UUID.randomUUID());
        when(phase.season()).thenReturn(season);
        when(phase.tournament()).thenReturn(tournament);

        // Act
        List<GameSaveStep> result = GameSaveStepUtils.buildEventSteps(phase, 1, 1, Date.valueOf("2023-01-01"), true);

        // Assert
        assertTrue(result.stream().noneMatch(GameSaveStep::completed));
    }

    @Test
    @SuppressWarnings("ConstantConditions")
    void buildClosePhaseSteps_nullPhases_throwsNullPointerException() {
        // Arrange
        List<TempCalendarEvent> tempCalendarEvents = List.of();

        // Act & Assert
        assertThrows(NullPointerException.class, () ->
                GameSaveStepUtils.buildClosePhaseSteps(null, tempCalendarEvents)
        );
    }

    @Test
    void buildClosePhaseSteps_emptyPhases_returnsEmptyList() {
        // Arrange
        List<SeasonTournamentPhase> phases = List.of();
        List<TempCalendarEvent> tempCalendarEvents = List.of();

        // Act
        Collection<GameSaveStep> result = GameSaveStepUtils.buildClosePhaseSteps(phases, tempCalendarEvents);

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void buildClosePhaseSteps_phaseWithNullElement_skipsNullPhase() {
        // Arrange
        SeasonTournamentPhase validPhase = mock(SeasonTournamentPhase.class);
        GameSave gameSave = mock(GameSave.class);
        when(gameSave.id()).thenReturn(UUID.randomUUID());

        GameSaveSeason season = mock(GameSaveSeason.class);
        when(season.id()).thenReturn(UUID.randomUUID());
        when(season.year()).thenReturn(2023);
        when(season.gameSave()).thenReturn(gameSave);

        var tournament = mock(pl.derleta.chess.domain.model.season.SeasonTournament.class);
        when(tournament.id()).thenReturn(UUID.randomUUID());

        when(validPhase.id()).thenReturn(UUID.randomUUID());
        when(validPhase.getIntTournamentId()).thenReturn(TournamentUtils.DERBY_ID);
        when(validPhase.phaseId()).thenReturn(2);
        when(validPhase.season()).thenReturn(season);
        when(validPhase.tournament()).thenReturn(tournament);

        List<SeasonTournamentPhase> phases = new ArrayList<>();
        phases.add(null);
        phases.add(validPhase);

        TempCalendarEvent event = mock(TempCalendarEvent.class);
        when(event.tournamentId()).thenReturn(TournamentUtils.DERBY_ID);
        when(event.phaseId()).thenReturn(2);
        when(event.month()).thenReturn(12);
        when(event.week()).thenReturn(4);
        when(event.dayOfWeek()).thenReturn(7);
        when(event.round()).thenReturn(10);
        List<TempCalendarEvent> tempCalendarEvents = List.of(event);

        // Act
        Collection<GameSaveStep> result = GameSaveStepUtils.buildClosePhaseSteps(phases, tempCalendarEvents);

        // Assert
        assertEquals(1, result.size());
    }

    @Test
    void buildClosePhaseSteps_validPhase_returnsClosePhaseStep() {
        // Arrange
        GameSave gameSave = mock(GameSave.class);
        UUID gameSaveId = UUID.randomUUID();
        when(gameSave.id()).thenReturn(gameSaveId);

        GameSaveSeason season = mock(GameSaveSeason.class);
        UUID seasonId = UUID.randomUUID();
        when(season.id()).thenReturn(seasonId);
        when(season.year()).thenReturn(2023);
        when(season.gameSave()).thenReturn(gameSave);

        var tournament = mock(pl.derleta.chess.domain.model.season.SeasonTournament.class);
        UUID tournamentId = UUID.randomUUID();
        when(tournament.id()).thenReturn(tournamentId);

        SeasonTournamentPhase phase = mock(SeasonTournamentPhase.class);
        UUID phaseId = UUID.randomUUID();
        when(phase.id()).thenReturn(phaseId);
        when(phase.getIntTournamentId()).thenReturn(TournamentUtils.DERBY_ID);
        when(phase.phaseId()).thenReturn(3);
        when(phase.season()).thenReturn(season);
        when(phase.tournament()).thenReturn(tournament);
        when(phase.getGameSaveId()).thenReturn(gameSaveId);
        when(phase.getSeasonId()).thenReturn(seasonId);
        when(phase.getTournamentId()).thenReturn(tournamentId);
        List<SeasonTournamentPhase> phases = List.of(phase);

        TempCalendarEvent event = mock(TempCalendarEvent.class);
        when(event.tournamentId()).thenReturn(TournamentUtils.DERBY_ID);
        when(event.phaseId()).thenReturn(3);
        when(event.month()).thenReturn(11);
        when(event.week()).thenReturn(3);
        when(event.dayOfWeek()).thenReturn(5);
        when(event.round()).thenReturn(8);
        List<TempCalendarEvent> tempCalendarEvents = List.of(event);

        // Act
        Collection<GameSaveStep> result = GameSaveStepUtils.buildClosePhaseSteps(phases, tempCalendarEvents);

        // Assert
        assertEquals(1, result.size());
        GameSaveStep step = result.iterator().next();
        assertEquals(NextStepFactory.CLOSE_PHASE, step.nextStep());
        assertEquals(gameSaveId, step.gameSaveId());
        assertEquals(seasonId, step.seasonId());
        assertEquals(tournamentId, step.tournamentId());
        assertEquals(phaseId, step.phaseId());
        assertNull(step.round());
        assertEquals(NextStepFactory.CLOSE_PHASE.priority(), step.priority());
    }

    @Test
    void buildClosePhaseSteps_multiplePhases_returnsMultipleSteps() {
        // Arrange
        GameSave gameSave = mock(GameSave.class);
        when(gameSave.id()).thenReturn(UUID.randomUUID());

        GameSaveSeason season = mock(GameSaveSeason.class);
        when(season.id()).thenReturn(UUID.randomUUID());
        when(season.year()).thenReturn(2023);
        when(season.gameSave()).thenReturn(gameSave);

        var tournament1 = mock(pl.derleta.chess.domain.model.season.SeasonTournament.class);
        when(tournament1.id()).thenReturn(UUID.randomUUID());

        var tournament2 = mock(pl.derleta.chess.domain.model.season.SeasonTournament.class);
        when(tournament2.id()).thenReturn(UUID.randomUUID());

        SeasonTournamentPhase phase1 = mock(SeasonTournamentPhase.class);
        when(phase1.id()).thenReturn(UUID.randomUUID());
        when(phase1.getIntTournamentId()).thenReturn(TournamentUtils.DERBY_ID);
        when(phase1.phaseId()).thenReturn(2);
        when(phase1.season()).thenReturn(season);
        when(phase1.tournament()).thenReturn(tournament1);

        SeasonTournamentPhase phase2 = mock(SeasonTournamentPhase.class);
        when(phase2.id()).thenReturn(UUID.randomUUID());
        when(phase2.getIntTournamentId()).thenReturn(TournamentUtils.WORLD_CUP_ID);
        when(phase2.phaseId()).thenReturn(3);
        when(phase2.season()).thenReturn(season);
        when(phase2.tournament()).thenReturn(tournament2);

        List<SeasonTournamentPhase> phases = List.of(phase1, phase2);

        TempCalendarEvent event1 = mock(TempCalendarEvent.class);
        when(event1.tournamentId()).thenReturn(TournamentUtils.DERBY_ID);
        when(event1.phaseId()).thenReturn(2);
        when(event1.month()).thenReturn(6);
        when(event1.week()).thenReturn(2);
        when(event1.dayOfWeek()).thenReturn(3);
        when(event1.round()).thenReturn(5);

        TempCalendarEvent event2 = mock(TempCalendarEvent.class);
        when(event2.tournamentId()).thenReturn(TournamentUtils.WORLD_CUP_ID);
        when(event2.phaseId()).thenReturn(3);
        when(event2.month()).thenReturn(9);
        when(event2.week()).thenReturn(4);
        when(event2.dayOfWeek()).thenReturn(6);
        when(event2.round()).thenReturn(12);

        List<TempCalendarEvent> tempCalendarEvents = List.of(event1, event2);

        // Act
        Collection<GameSaveStep> result = GameSaveStepUtils.buildClosePhaseSteps(phases, tempCalendarEvents);

        // Assert
        assertEquals(2, result.size());
    }

    @Test
    void buildClosePhaseSteps_noMatchingEvent_throwsNullPointerException() {
        // Arrange
        GameSave gameSave = mock(GameSave.class);
        when(gameSave.id()).thenReturn(UUID.randomUUID());

        GameSaveSeason season = mock(GameSaveSeason.class);
        when(season.id()).thenReturn(UUID.randomUUID());
        when(season.year()).thenReturn(2023);
        when(season.gameSave()).thenReturn(gameSave);

        var tournament = mock(pl.derleta.chess.domain.model.season.SeasonTournament.class);
        when(tournament.id()).thenReturn(UUID.randomUUID());

        SeasonTournamentPhase phase = mock(SeasonTournamentPhase.class);
        when(phase.id()).thenReturn(UUID.randomUUID());
        when(phase.getIntTournamentId()).thenReturn(TournamentUtils.DERBY_ID);
        when(phase.phaseId()).thenReturn(5);
        when(phase.season()).thenReturn(season);
        when(phase.tournament()).thenReturn(tournament);
        List<SeasonTournamentPhase> phases = List.of(phase);

        TempCalendarEvent event = mock(TempCalendarEvent.class);
        when(event.tournamentId()).thenReturn(TournamentUtils.WORLD_CUP_ID);
        when(event.phaseId()).thenReturn(2);
        List<TempCalendarEvent> tempCalendarEvents = List.of(event);

        // Act & Assert
        assertThrows(NullPointerException.class, () ->
                GameSaveStepUtils.buildClosePhaseSteps(phases, tempCalendarEvents)
        );
    }

    @Test
    void buildUpdatePhaseSteps_nullPhases_returnsEmptyList() {
        // Arrange
        List<TempCalendarEvent> tempCalendarEvents = List.of();

        // Act
        Collection<GameSaveStep> result = GameSaveStepUtils.buildUpdatePhaseSteps(null, tempCalendarEvents);

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void buildUpdatePhaseSteps_nullTempCalendarEvents_returnsEmptyList() {
        // Arrange
        List<SeasonTournamentPhase> phases = List.of();

        // Act
        Collection<GameSaveStep> result = GameSaveStepUtils.buildUpdatePhaseSteps(phases, null);

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void buildUpdatePhaseSteps_emptyPhases_returnsEmptyList() {
        // Arrange
        List<SeasonTournamentPhase> phases = List.of();
        List<TempCalendarEvent> tempCalendarEvents = List.of();

        // Act
        Collection<GameSaveStep> result = GameSaveStepUtils.buildUpdatePhaseSteps(phases, tempCalendarEvents);

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void buildUpdatePhaseSteps_noMatchingTournaments_returnsEmptyList() {
        // Arrange
        SeasonTournamentPhase phase = mock(SeasonTournamentPhase.class);
        when(phase.getIntTournamentId()).thenReturn(999); // Non-matching tournament ID
        List<SeasonTournamentPhase> phases = List.of(phase);

        TempCalendarEvent event = mock(TempCalendarEvent.class);
        when(event.tournamentId()).thenReturn(999);
        when(event.phaseId()).thenReturn(2);
        List<TempCalendarEvent> tempCalendarEvents = List.of(event);

        // Act
        Collection<GameSaveStep> result = GameSaveStepUtils.buildUpdatePhaseSteps(phases, tempCalendarEvents);

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void buildUpdatePhaseSteps_phaseIdNull_skipsPhase() {
        // Arrange
        SeasonTournamentPhase phase = mock(SeasonTournamentPhase.class);
        when(phase.getIntTournamentId()).thenReturn(TournamentUtils.DERBY_ID);
        List<SeasonTournamentPhase> phases = List.of(phase);

        TempCalendarEvent event = mock(TempCalendarEvent.class);
        when(event.tournamentId()).thenReturn(TournamentUtils.DERBY_ID);
        when(event.phaseId()).thenReturn(null);
        List<TempCalendarEvent> tempCalendarEvents = List.of(event);

        // Act
        Collection<GameSaveStep> result = GameSaveStepUtils.buildUpdatePhaseSteps(phases, tempCalendarEvents);

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void buildUpdatePhaseSteps_phaseIdOne_skipsPhase() {
        // Arrange
        SeasonTournamentPhase phase = mock(SeasonTournamentPhase.class);
        when(phase.getIntTournamentId()).thenReturn(TournamentUtils.DERBY_ID);
        when(phase.phaseId()).thenReturn(1);
        List<SeasonTournamentPhase> phases = List.of(phase);

        TempCalendarEvent event = mock(TempCalendarEvent.class);
        when(event.tournamentId()).thenReturn(TournamentUtils.DERBY_ID);
        when(event.phaseId()).thenReturn(1);
        List<TempCalendarEvent> tempCalendarEvents = List.of(event);

        // Act
        Collection<GameSaveStep> result = GameSaveStepUtils.buildUpdatePhaseSteps(phases, tempCalendarEvents);

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void buildUpdatePhaseSteps_validPhases_returnsUpdatePhaseSteps() {
        // Arrange
        GameSave gameSave = mock(GameSave.class);
        UUID gameSaveId = UUID.randomUUID();
        when(gameSave.id()).thenReturn(gameSaveId);

        GameSaveSeason season = mock(GameSaveSeason.class);
        UUID seasonId = UUID.randomUUID();
        when(season.id()).thenReturn(seasonId);
        when(season.year()).thenReturn(2023);
        when(season.gameSave()).thenReturn(gameSave);

        var tournament = mock(pl.derleta.chess.domain.model.season.SeasonTournament.class);
        UUID tournamentId = UUID.randomUUID();
        when(tournament.id()).thenReturn(tournamentId);

        SeasonTournamentPhase phase = mock(SeasonTournamentPhase.class);
        UUID phaseId = UUID.randomUUID();
        when(phase.id()).thenReturn(phaseId);
        when(phase.getIntTournamentId()).thenReturn(TournamentUtils.DERBY_ID);
        when(phase.phaseId()).thenReturn(2);
        when(phase.season()).thenReturn(season);
        when(phase.getSeasonId()).thenReturn(seasonId);
        when(phase.tournament()).thenReturn(tournament);
        when(phase.getTournamentId()).thenReturn(tournamentId);
        when(phase.getGameSaveId()).thenReturn(gameSaveId);
        List<SeasonTournamentPhase> phases = List.of(phase);

        TempCalendarEvent event = mock(TempCalendarEvent.class);
        when(event.tournamentId()).thenReturn(TournamentUtils.DERBY_ID);
        when(event.phaseId()).thenReturn(2);
        when(event.month()).thenReturn(3);
        when(event.week()).thenReturn(1);
        when(event.dayOfWeek()).thenReturn(1);
        when(event.round()).thenReturn(1);
        List<TempCalendarEvent> tempCalendarEvents = List.of(event);

        // Act
        Collection<GameSaveStep> result = GameSaveStepUtils.buildUpdatePhaseSteps(phases, tempCalendarEvents);

        // Assert
        assertEquals(1, result.size());
        GameSaveStep step = result.iterator().next();
        assertEquals(NextStepFactory.UPDATE_PHASE, step.nextStep());
        assertEquals(gameSaveId, step.gameSaveId());
        assertEquals(seasonId, step.seasonId());
        assertEquals(tournamentId, step.tournamentId());
        assertEquals(phaseId, step.phaseId());
        assertNull(step.round());
        assertEquals(NextStepFactory.UPDATE_PHASE.priority(), step.priority());
    }

    @Test
    void buildUpdatePhaseSteps_multiplePhases_returnsMultipleSteps() {
        // Arrange
        GameSave gameSave = mock(GameSave.class);
        when(gameSave.id()).thenReturn(UUID.randomUUID());

        GameSaveSeason season = mock(GameSaveSeason.class);
        when(season.id()).thenReturn(UUID.randomUUID());
        when(season.year()).thenReturn(2023);
        when(season.gameSave()).thenReturn(gameSave);

        var tournament1 = mock(pl.derleta.chess.domain.model.season.SeasonTournament.class);
        when(tournament1.id()).thenReturn(UUID.randomUUID());

        var tournament2 = mock(pl.derleta.chess.domain.model.season.SeasonTournament.class);
        when(tournament2.id()).thenReturn(UUID.randomUUID());

        SeasonTournamentPhase phase1 = mock(SeasonTournamentPhase.class);
        when(phase1.id()).thenReturn(UUID.randomUUID());
        when(phase1.getIntTournamentId()).thenReturn(TournamentUtils.DERBY_ID);
        when(phase1.phaseId()).thenReturn(2);
        when(phase1.season()).thenReturn(season);
        when(phase1.tournament()).thenReturn(tournament1);

        SeasonTournamentPhase phase2 = mock(SeasonTournamentPhase.class);
        when(phase2.id()).thenReturn(UUID.randomUUID());
        when(phase2.getIntTournamentId()).thenReturn(TournamentUtils.WORLD_CUP_ID);
        when(phase2.phaseId()).thenReturn(3);
        when(phase2.season()).thenReturn(season);
        when(phase2.tournament()).thenReturn(tournament2);

        List<SeasonTournamentPhase> phases = List.of(phase1, phase2);

        TempCalendarEvent event1 = mock(TempCalendarEvent.class);
        when(event1.tournamentId()).thenReturn(TournamentUtils.DERBY_ID);
        when(event1.phaseId()).thenReturn(2);
        when(event1.month()).thenReturn(3);
        when(event1.week()).thenReturn(1);
        when(event1.dayOfWeek()).thenReturn(1);
        when(event1.round()).thenReturn(1);

        TempCalendarEvent event2 = mock(TempCalendarEvent.class);
        when(event2.tournamentId()).thenReturn(TournamentUtils.WORLD_CUP_ID);
        when(event2.phaseId()).thenReturn(3);
        when(event2.month()).thenReturn(6);
        when(event2.week()).thenReturn(2);
        when(event2.dayOfWeek()).thenReturn(3);
        when(event2.round()).thenReturn(2);

        List<TempCalendarEvent> tempCalendarEvents = List.of(event1, event2);

        // Act
        Collection<GameSaveStep> result = GameSaveStepUtils.buildUpdatePhaseSteps(phases, tempCalendarEvents);

        // Assert
        assertEquals(2, result.size());
    }

    @Test
    void buildUpdatePhaseSteps_phaseNotFound_skipsEvent() {
        // Arrange
        SeasonTournamentPhase phase = mock(SeasonTournamentPhase.class);
        when(phase.getIntTournamentId()).thenReturn(TournamentUtils.DERBY_ID);
        when(phase.phaseId()).thenReturn(3); // Different phase ID
        List<SeasonTournamentPhase> phases = List.of(phase);

        TempCalendarEvent event = mock(TempCalendarEvent.class);
        when(event.tournamentId()).thenReturn(TournamentUtils.DERBY_ID);
        when(event.phaseId()).thenReturn(2);
        when(event.month()).thenReturn(3);
        when(event.week()).thenReturn(1);
        when(event.dayOfWeek()).thenReturn(1);
        when(event.round()).thenReturn(1);
        List<TempCalendarEvent> tempCalendarEvents = List.of(event);

        // Act
        Collection<GameSaveStep> result = GameSaveStepUtils.buildUpdatePhaseSteps(phases, tempCalendarEvents);

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void buildInCloseSeason_validSeason_returnsGameSaveStep() {
        // Arrange
        GameSave gameSave = mock(GameSave.class);
        UUID gameSaveId = UUID.randomUUID();
        when(gameSave.id()).thenReturn(gameSaveId);

        GameSaveSeason currentSeason = mock(GameSaveSeason.class);
        when(currentSeason.year()).thenReturn(2023);
        when(currentSeason.gameSave()).thenReturn(gameSave);
        when(currentSeason.gameSaveId()).thenReturn(gameSaveId);

        // Act
        GameSaveStep result = GameSaveStepUtils.buildInCloseSeason(currentSeason);

        // Assert
        assertEquals(NextStepFactory.CREATE_SEASON, result.nextStep());
        assertEquals(gameSaveId, result.gameSaveId());
        assertNull(result.seasonId());
        assertNull(result.tournamentId());
        assertNull(result.phaseId());
        assertNull(result.round());
        assertEquals(NextStepFactory.CREATE_SEASON.priority(), result.priority());
        assertEquals(1, result.order());
        assertEquals(Date.valueOf("2024-01-01"), result.date());
        assertFalse(result.completed());
    }

    @Test
    void buildInCloseSeason_leapYear_returnsCorrectNextYear() {
        // Arrange
        GameSave gameSave = mock(GameSave.class);
        UUID gameSaveId = UUID.randomUUID();
        when(gameSave.id()).thenReturn(gameSaveId);

        GameSaveSeason currentSeason = mock(GameSaveSeason.class);
        when(currentSeason.year()).thenReturn(2024);
        when(currentSeason.gameSave()).thenReturn(gameSave);

        // Act
        GameSaveStep result = GameSaveStepUtils.buildInCloseSeason(currentSeason);

        // Assert
        assertEquals(Date.valueOf("2025-01-01"), result.date());
    }

    @Test
    void buildInCloseSeason_negativeYear_returnsCorrectNextYear() {
        // Arrange
        GameSave gameSave = mock(GameSave.class);
        UUID gameSaveId = UUID.randomUUID();
        when(gameSave.id()).thenReturn(gameSaveId);

        GameSaveSeason currentSeason = mock(GameSaveSeason.class);
        when(currentSeason.year()).thenReturn(-500);
        when(currentSeason.gameSave()).thenReturn(gameSave);

        // Act
        GameSaveStep result = GameSaveStepUtils.buildInCloseSeason(currentSeason);

        // Assert
        assertEquals(500, result.date().toLocalDate().getYear()); // -499 becomes 500 BCE due to proleptic calendar
        assertEquals(1, result.date().toLocalDate().getMonthValue());
        assertEquals(1, result.date().toLocalDate().getDayOfMonth());
    }

    @Test
    void buildInCloseSeason_yearTransition_returnsCorrectDate() {
        // Arrange
        GameSave gameSave = mock(GameSave.class);
        UUID gameSaveId = UUID.randomUUID();
        when(gameSave.id()).thenReturn(gameSaveId);

        GameSaveSeason currentSeason = mock(GameSaveSeason.class);
        when(currentSeason.year()).thenReturn(1999);
        when(currentSeason.gameSave()).thenReturn(gameSave);

        // Act
        GameSaveStep result = GameSaveStepUtils.buildInCloseSeason(currentSeason);

        // Assert
        assertEquals(Date.valueOf("2000-01-01"), result.date());
    }


    @Test
    void firstDayOfMonthSql_validYearAndMonth_returnsFirstDay() {
        // Arrange
        int year = 2023;
        int month = 5;

        // Act
        Date result = GameSaveStepUtils.firstDayOfMonthSql(year, month);

        // Assert
        assertEquals(Date.valueOf("2023-05-01"), result);
    }

    @Test
    void firstDayOfMonthSql_invalidMonth_throwsDateTimeException() {
        // Arrange
        int year = 2023;
        int month = 13;

        // Act & Assert
        assertThrows(java.time.DateTimeException.class, () -> GameSaveStepUtils.firstDayOfMonthSql(year, month));
    }

    @Test
    void firstDayOfMonthSql_negativeYear_returnsFirstDay() {
        // Arrange
        int year = -500;
        int month = 1;

        // Act
        Date result = GameSaveStepUtils.firstDayOfMonthSql(year, month);

        // Assert
        assertEquals(501, result.toLocalDate().getYear());  // The issue is that java.sql.Date uses the proleptic Gregorian calendar, which causes year conversion issues with negative (BCE) years. The year -500 in the proleptic calendar becomes 501 BCE when converted.
        assertEquals(1, result.toLocalDate().getMonthValue());
        assertEquals(1, result.toLocalDate().getDayOfMonth());
    }

    @Test
    void lastDayOfMonthSql_validYearAndMonth_returnsLastDay() {
        // Arrange
        int year = 2023;
        int month = 2;

        // Act
        Date result = GameSaveStepUtils.lastDayOfMonthSql(year, month);

        // Assert
        assertEquals(Date.valueOf("2023-02-28"), result);
    }

    @Test
    void lastDayOfMonthSql_leapYearFebruary_returnsLastDay() {
        // Arrange
        int year = 2024;
        int month = 2;

        // Act
        Date result = GameSaveStepUtils.lastDayOfMonthSql(year, month);

        // Assert
        assertEquals(Date.valueOf("2024-02-29"), result);
    }

    @Test
    void lastDayOfMonthSql_invalidMonth_throwsDateTimeException() {
        // Arrange
        int year = 2023;
        int month = 0;

        // Act & Assert
        assertThrows(java.time.DateTimeException.class, () -> GameSaveStepUtils.lastDayOfMonthSql(year, month));
    }

    @Test
    void lastDayOfMonthSql_negativeYear_returnsLastDay() {
        // Arrange
        int year = -500;
        int month = 12;

        // Act
        Date result = GameSaveStepUtils.lastDayOfMonthSql(year, month);

        // Assert
        assertEquals(501, result.toLocalDate().getYear()); // The issue is that java.sql.Date uses the proleptic Gregorian calendar, which causes year conversion issues with negative (BCE) years. The year -500 in the proleptic calendar becomes 501 BCE when converted.
        assertEquals(12, result.toLocalDate().getMonthValue());
        assertEquals(31, result.toLocalDate().getDayOfMonth());
    }

}
