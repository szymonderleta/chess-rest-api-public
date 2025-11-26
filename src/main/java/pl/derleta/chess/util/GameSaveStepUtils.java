package pl.derleta.chess.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pl.derleta.chess.domain.model.game.Game;
import pl.derleta.chess.domain.model.game.save.GameSaveSeason;
import pl.derleta.chess.domain.model.game.save.GameSaveStep;
import pl.derleta.chess.domain.model.reference.NextStep;
import pl.derleta.chess.domain.model.season.SeasonGroupPlayer;
import pl.derleta.chess.domain.model.season.SeasonTournamentPhase;
import pl.derleta.chess.domain.model.temp.TempCalendarEvent;
import pl.derleta.chess.domain.raw.GameSaveSeasonRaw;
import pl.derleta.chess.domain.raw.SeasonTournamentRaw;
import pl.derleta.chess.step.base.factory.NextStepFactory;
import pl.derleta.chess.util.tournament.TournamentUtils;

import java.sql.Date;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;


/**
 * Utility class for building `GameSaveStep` objects used in the game save process.
 * This class contains methods for creating steps related to seasons, tournaments, and phases.
 * It also defines constants for tournaments that require phase updates.
 *
 * <p>This class is not meant to be instantiated and serves as a collection of static utility methods.</p>
 */
public final class GameSaveStepUtils {

    /**
     * Logger instance for logging messages and errors.
     */
    private static final Logger logger = LoggerFactory.getLogger(GameSaveStepUtils.class);

    /**
     * List of tournament IDs that require phase updates.
     * These tournaments have specific steps for updating their phases during the game save process.
     */
    private static final List<Integer> TOURNAMENTS_WITH_UPDATE_PHASES = List.of(
            TournamentUtils.DERBY_ID,
            TournamentUtils.WORLD_CUP_ID,
            TournamentUtils.CONTINENTAL_CUP_ID,
            TournamentUtils.WINNING_CHALLENGE_ID,
            TournamentUtils.FOURTH_CHALLENGE_ID,
            TournamentUtils.CUP_OF_NATIONS_ID
    );

    /**
     * Private constructor to prevent instantiation of this utility class.
     */
    private GameSaveStepUtils() {
    }

    /**
     * Builds a list of `GameSaveStep` objects for creating a season in the game save process.
     * This method generates steps for closing the previous season, creating the pre-season phase,
     * creating start and close month steps, and closing tournaments based on the provided data.
     *
     * @param rawSeason          the raw season data used to populate the steps, including the year.
     * @param rawTournaments     the list of raw tournament data to process. Can be empty but not null.
     * @param tempCalendarEvents the list of temporary calendar events used to find the last event for each tournament.
     *                           Can be null or empty; if null, tournament close steps are skipped.
     * @return a list of `GameSaveStep` objects representing the steps for creating a season.
     */
    public static List<GameSaveStep> buildInCreateSeason(GameSaveSeasonRaw rawSeason, List<SeasonTournamentRaw> rawTournaments, List<TempCalendarEvent> tempCalendarEvents) {
        // create a close season step
        List<GameSaveStep> result = new ArrayList<>();
        result.add(
                buildCloseSeasonStep(rawSeason)
        );
        // create a pre-season CREATE_PHASE step
        result.add(
                buildPreSeasonPhaseStep(rawSeason)
        );
        // create start and close month steps
        result.addAll(
                buildMonthSteps(rawSeason)
        );
        // create a close tournament step for each tournament
        if (tempCalendarEvents != null && !tempCalendarEvents.isEmpty()) {
            result.addAll(
                    buildTournamentCloseSteps(rawSeason, rawTournaments, tempCalendarEvents)
            );
        }
        return result;
    }

    /**
     * Builds a `GameSaveStep` for the "close season" step in the game save process.
     * This method calculates the first day of December in the season's year and sets it
     * as the date for the step. The step is initialized with the `CLOSE_SEASON` next step.
     *
     * @param rawSeason the raw season data used to populate the step, including the year.
     * @return a `GameSaveStep` object representing the "close season" step.
     */
    public static GameSaveStep buildCloseSeasonStep(GameSaveSeasonRaw rawSeason) {
        Timestamp now = new Timestamp(System.currentTimeMillis());
        Date decLast = firstDayOfMonthSql(rawSeason.year(), 12);
        NextStep nextStep = NextStepFactory.CLOSE_SEASON;
        return buildNonTournamentStep(rawSeason, nextStep, decLast, now);
    }

    /**
     * Builds a collection of `GameSaveStep` objects for each month of the year.
     * This method generates two steps for each month: one for the start of the month
     * and another for the end of the month. The steps are initialized with the
     * appropriate `NextStep` values (`START_MONTH` and `CLOSE_MONTH`) and dates.
     *
     * @param rawSeason the raw season data used to populate the steps, including the year.
     * @return a collection of `GameSaveStep` objects representing the start and close steps for each month.
     */
    public static Collection<GameSaveStep> buildMonthSteps(GameSaveSeasonRaw rawSeason) {
        List<GameSaveStep> result = new ArrayList<>();
        var now = new Timestamp(System.currentTimeMillis());

        for (int i = 1; i <= 12; i++) {
            Date firstDay = firstDayOfMonthSql(rawSeason.year(), i);
            Date lastDay = lastDayOfMonthSql(rawSeason.year(), i);
            result.add(
                    buildNonTournamentStep(rawSeason, NextStepFactory.START_MONTH, firstDay, now)
            );
            result.add(
                    buildNonTournamentStep(rawSeason, NextStepFactory.CLOSE_MONTH, lastDay, now)
            );
        }
        return result;
    }

    /**
     * Builds a collection of `GameSaveStep` objects for closing tournaments.
     * This method iterates through the provided list of tournaments and generates
     * a `GameSaveStep` for each tournament, using the last relevant temporary calendar event
     * to determine the date for the step.
     *
     * @param rawSeason          the raw season data used to populate the steps.
     * @param rawTournaments     the list of raw tournament data to process.
     * @param tempCalendarEvents the list of temporary calendar events used to find the last event for each tournament.
     * @return a collection of `GameSaveStep` objects representing the close tournament steps.
     */
    public static Collection<GameSaveStep> buildTournamentCloseSteps(GameSaveSeasonRaw rawSeason, final List<SeasonTournamentRaw> rawTournaments, final List<TempCalendarEvent> tempCalendarEvents) {
        List<GameSaveStep> result = new ArrayList<>();
        var now = new Timestamp(System.currentTimeMillis());

        for (SeasonTournamentRaw rawTournament : rawTournaments) {
            var tempEvent = findLastTournamentPhaseRound(tempCalendarEvents, rawTournament.tournamentId());
            var date = CalendarUtils.getDate(rawSeason.year(), tempEvent);
            result.add(
                    buildCloseTournamentStep(rawSeason, rawTournament, date, now)
            );
        }
        return result;
    }

    /**
     * Finds the last temporary calendar event for a specific tournament phase.
     * This method filters the provided list of temporary calendar events to find
     * the event with the highest combination of phase ID, round, month, week, and day of the week.
     *
     * @param tempCalendarEvents the list of temporary calendar events to search through.
     * @param tournamentId       the ID of the tournament to match.
     * @return the last `TempCalendarEvent` for the specified tournament phase, or `null` if no match is found.
     */
    private static TempCalendarEvent findLastTournamentPhaseRound(List<TempCalendarEvent> tempCalendarEvents, int tournamentId) {
        return tempCalendarEvents.stream()
                .filter(item -> item.tournamentId() == tournamentId)
                .max(Comparator.comparingInt(TempCalendarEvent::phaseId)
                        .thenComparingInt(TempCalendarEvent::round)
                        .thenComparingInt(TempCalendarEvent::month)
                        .thenComparingInt(TempCalendarEvent::week)
                        .thenComparingInt(TempCalendarEvent::dayOfWeek)
                )
                .orElse(null);
    }

    /**
     * Builds a `GameSaveStep` for the pre-season phase step in the game save process.
     * This method calculates the first day of January in the season's year and sets it
     * as the date for the step. The step is initialized with the `CREATE_PHASES` next step.
     *
     * @param rawSeason the raw season data used to populate the step.
     * @return a `GameSaveStep` object representing the pre-season phase step.
     */
    public static GameSaveStep buildPreSeasonPhaseStep(GameSaveSeasonRaw rawSeason) {
        Timestamp now = new Timestamp(System.currentTimeMillis());
        Date janFirst = firstDayOfMonthSql(rawSeason.year(), 1);
        NextStep nextStep = NextStepFactory.CREATE_PHASES;
        return buildNonTournamentStep(rawSeason, nextStep, janFirst, now);
    }

    /**
     * Builds a list of `GameSaveStep` objects for event steps based on the provided group players and games.
     * This method processes a list of group players to extract their associated phases and uses these phases
     * along with the provided games to generate event steps.
     *
     * @param groupPlayers the list of `SeasonGroupPlayer` objects representing the players in the group.
     *                     If `null`, an empty list is returned.
     * @param games        the list of `Game` objects to process. If `null`, an empty list is returned.
     * @return a list of `GameSaveStep` objects representing the event steps. If no phases are found
     * or the input lists are `null`, an empty list is returned.
     */
    // this method is used in MonthStartBuildGameSaveStepsProcessor and UpdatePhaseBuildGameSaveStepsProcessor
    public static List<GameSaveStep> buildEventSteps(List<SeasonGroupPlayer> groupPlayers, List<Game> games) {
        if (groupPlayers == null || games == null) return Collections.emptyList();

        var phases = groupPlayers.stream()
                .map(SeasonGroupPlayer::phase)
                .collect(Collectors.toSet());

        if (phases.isEmpty()) {
            return List.of();
        }

        UUID gameSavePlayerId = phases.iterator().next().gameSavePlayerId();
        return buildEventStepsFromCreatePhaseGames(games, phases, gameSavePlayerId).stream().toList();
    }

    /**
     * Builds a list of `GameSaveStep` objects for creating phases in a game save process.
     * This method processes a list of tournament phases, games, and temporary calendar events
     * to generate steps for closing phases, updating phases, and creating event steps.
     *
     * @param phases             the list of tournament phases to process. If `null` or empty, an empty list is returned.
     * @param games              the list of games to process. If `null`, an empty list is returned.
     * @param tempCalendarEvents the list of temporary calendar events used to find relevant dates for steps.
     * @return a list of `GameSaveStep` objects representing the steps for creating phases.
     */
    public static List<GameSaveStep> buildInCreatePhases(List<SeasonTournamentPhase> phases, List<Game> games, List<TempCalendarEvent> tempCalendarEvents) {
        if (phases == null || games == null || phases.isEmpty()) return Collections.emptyList();
        var gameSavePlayerId = phases.getFirst().gameSavePlayerId();

        List<GameSaveStep> result = new ArrayList<>();
        // Build all close phase steps in the season
        result.addAll(
                buildClosePhaseSteps(phases, tempCalendarEvents)
        );
        // Build update phase steps
        result.addAll(
                buildUpdatePhaseSteps(phases, tempCalendarEvents)
        );

        // Build event steps: START_EVENT, PLAYER_GAME (if it is a player game), COMPLETE_EVENT
        result.addAll(
                buildEventStepsFromCreatePhaseGames(games, phases, gameSavePlayerId)
        );
        return result;
    }

    /**
     * Builds a collection of `GameSaveStep` objects from the provided games and phases.
     * This method processes a list of games and tournament phases to generate event steps
     * such as START_EVENT, PLAYER_GAME, and COMPLETE_EVENT. The games are grouped by date,
     * and for each date, the method ensures that there is no more than one tournament ID.
     * It then identifies player games and groups games by their phase to build the event steps.
     *
     * @param games            the list of games to process.
     * @param phases           the collection of tournament phases to match against the games.
     * @param gameSavePlayerId the unique identifier of the player to find in the games.
     * @return a collection of `GameSaveStep` objects representing the event steps.
     */
    public static Collection<GameSaveStep> buildEventStepsFromCreatePhaseGames(List<Game> games, Collection<SeasonTournamentPhase> phases, UUID gameSavePlayerId) {
        // group by date, there shouldn't be two different events with the same date (only Swiss-family tournaments can have multiple games in the same event day)
        var gamesByDate = games.stream().collect(Collectors.groupingBy(Game::date));
        List<GameSaveStep> result = new ArrayList<>();

        for (var entry : gamesByDate.entrySet()) {
            var date = entry.getKey();
            checkIfNoMoreThanOneTournamentIdExist(entry); // there shouldn't be more than one tournament id in the same event day'
            // find player games
            var playerGames = findPlayerGames(entry.getValue(), gameSavePlayerId);
            // group games by Phase, i. ex. League can have two independent phases in the same event day, also Continental Cup has multiple phases in the same event day for each region separately
            var gamesByPhase = entry.getValue().stream().collect(Collectors.groupingBy(Game::phaseId));
            result.addAll(
                    buildEventStepsForAllPhases(gamesByPhase, playerGames, phases, date)
            );
        }
        return result;
    }

    /**
     * Builds a collection of `GameSaveStep` objects for all phases based on the provided games and phases.
     * This method processes a map of games grouped by phase, determines if the games include player games,
     * calculates the order for each step, and generates event steps for each phase.
     *
     * @param gamesByPhase a map where the key is the phase ID and the value is a list of games for that phase.
     * @param playerGames  a set of games that are considered player games.
     * @param phases       a collection of tournament phases to match against the games.
     * @param date         the date associated with the event steps.
     * @return a collection of `GameSaveStep` objects representing the event steps for all phases.
     */
    public static Collection<GameSaveStep> buildEventStepsForAllPhases(Map<Integer, List<Game>> gamesByPhase, Set<Game> playerGames, Collection<SeasonTournamentPhase> phases, Date date) {
        List<GameSaveStep> result = new ArrayList<>();

        AtomicInteger orderCounter = new AtomicInteger(1);

        gamesByPhase.forEach((phaseId, games) -> {
            var firstGame = games.stream().findFirst().orElse(null);
            if (firstGame == null) return;

            var phase = phases.stream()
                    .filter(item -> Objects.equals(item.getIntTournamentId(), firstGame.tournamentId())
                            && Objects.equals(item.phaseId(), phaseId))
                    .findFirst()
                    .orElse(null);

            boolean isPlayerGame = games.stream().anyMatch(playerGames::contains);
            int order = phaseId * 10 + orderCounter.get();
            result.addAll(buildEventSteps(phase, firstGame.round(), order, date, isPlayerGame));
            orderCounter.getAndIncrement();
        });

        return result;
    }

    /**
     * Validates that all games in the provided entry belong to the same tournament.
     * This method checks the list of games associated with a specific date to ensure
     * that there is only one distinct tournament ID. If multiple tournament IDs are found,
     * an error is logged, and an `IllegalStateException` is thrown.
     *
     * @param entry a map entry where the key is the date and the value is a list of games
     *              to be validated.
     * @throws IllegalStateException if more than one distinct tournament ID is found
     *                               for the same date.
     */
    private static void checkIfNoMoreThanOneTournamentIdExist(Map.Entry<Date, List<Game>> entry) {
        long distinctTournamentCount = entry.getValue().stream()
                .map(game -> game.tournament().id())
                .distinct()
                .count();

        if (distinctTournamentCount > 1) {
            logger.error("More than one tournament id found for the same date: {}", entry.getKey());
            throw new IllegalStateException("More than one tournament id found for the same date");
        }
    }

    /**
     * Finds all games where the specified player participated.
     * This method filters the provided list of games to identify those
     * where the player, identified by `gameSavePlayerId`, is either the white
     * or black player.
     *
     * @param games            the list of games to search through.
     * @param gameSavePlayerId the unique identifier of the player to find.
     * @return a set of `Game` objects where the specified player participated.
     */
    private static Set<Game> findPlayerGames(List<Game> games, UUID gameSavePlayerId) {
        return games.stream()
                .filter(game -> game.hasPlayer(gameSavePlayerId))
                .collect(Collectors.toSet());
    }

    /**
     * Builds a list of `GameSaveStep` objects for a specific event in a tournament phase.
     * This method creates steps for starting and completing the event and optionally adds
     * a step for a player game if the `playerGame` flag is set to true.
     *
     * @param phase      the tournament phase data used to populate the steps.
     * @param round      the round number associated with the event.
     * @param order      the order of the steps.
     * @param date       the date associated with the event.
     * @param playerGame a flag indicating whether the event includes a player game.
     * @return a list of `GameSaveStep` objects representing the event steps.
     */
    public static List<GameSaveStep> buildEventSteps(SeasonTournamentPhase phase, int round, int order, Date date, boolean playerGame) {
        var now = new Timestamp(System.currentTimeMillis());
        List<GameSaveStep> result = new ArrayList<>(List.of(
                buildEventStep(phase, round, order, NextStepFactory.START_EVENT, date, now),
                buildEventStep(phase, round, order, NextStepFactory.COMPLETE_EVENT, date, now)
        ));
        if (playerGame) {
            result.add(buildEventStep(phase, round, order, NextStepFactory.PLAYER_GAME, date, now));
        }
        return result;
    }

    /**
     * Builds a collection of `GameSaveStep` objects for closing tournament phases.
     * This method iterates through the provided list of tournament phases and generates
     * a `GameSaveStep` for each phase, using the last relevant temporary calendar event
     * to determine the date for the step.
     *
     * @param phases             the list of tournament phases to process. Null phases are skipped.
     * @param tempCalendarEvents the list of temporary calendar events used to find the last event for each phase.
     * @return a collection of `GameSaveStep` objects representing the close phase steps.
     */
    public static Collection<GameSaveStep> buildClosePhaseSteps(List<SeasonTournamentPhase> phases, List<TempCalendarEvent> tempCalendarEvents) {
        List<GameSaveStep> result = new ArrayList<>();
        var now = new Timestamp(System.currentTimeMillis());
        for (var phase : phases) {
            if (phase == null) continue;

            var tempCalendarEvent = findLastTempCalendarEventForTournamentPhase(tempCalendarEvents, phase.getIntTournamentId(), phase.phaseId());
            Date date = CalendarUtils.getDate(phase.seasonYear(), tempCalendarEvent);
            NextStep nextStep = NextStepFactory.CLOSE_PHASE;
            result.add(
                    buildPhaseStep(phase, nextStep, date, now)
            );
        }
        return result;
    }

    /**
     * Builds a collection of `GameSaveStep` objects for updating tournament phases.
     * This method processes a list of tournament phases and temporary calendar events
     * to generate steps for updating phases in tournaments that require updates.
     *
     * @param phases             the list of tournament phases to process. If `null`, an empty result is returned.
     * @param tempCalendarEvents the list of temporary calendar events to process. If `null`, an empty result is returned.
     * @return a collection of `GameSaveStep` objects representing the update phase steps.
     */
    public static Collection<GameSaveStep> buildUpdatePhaseSteps(List<SeasonTournamentPhase> phases, List<TempCalendarEvent> tempCalendarEvents) {
        List<GameSaveStep> result = new ArrayList<>();
        if (phases == null || tempCalendarEvents == null) return result;

        var now = new Timestamp(System.currentTimeMillis());
        var nextStep = NextStepFactory.UPDATE_PHASE;
        var eventsByTournament = tempCalendarEvents.stream()
                .collect(Collectors.groupingBy(TempCalendarEvent::tournamentId));

        for (var tournamentId : TOURNAMENTS_WITH_UPDATE_PHASES) {
            var tempEvents = eventsByTournament.getOrDefault(tournamentId, Collections.emptyList());
            if (tempEvents.isEmpty()) continue;
            var eventsByPhase = tempEvents.stream()
                    .filter(e -> e.phaseId() != null)
                    .collect(Collectors.groupingBy(TempCalendarEvent::phaseId));
            for (var entry : eventsByPhase.entrySet()) {
                Integer phaseId = entry.getKey();
                if (phaseId == null || phaseId == 1) continue; // skip the first phase or null
                var phase = findPhase(phases, tournamentId, phaseId);
                if (phase == null) continue;
                var tempEvent = findEarliestEvent(entry.getValue()).orElse(null);
                if (tempEvent == null) continue;
                Date date = CalendarUtils.getDate(phase.seasonYear(), tempEvent);
                result.add(buildPhaseStep(phase, nextStep, date, now));
            }
        }
        return result;
    }

    /**
     * Finds a specific tournament phase from the provided list of phases.
     * This method searches for a phase that matches the given tournament ID and phase ID.
     *
     * @param phases       the list of tournament phases to search through.
     * @param tournamentId the ID of the tournament to match.
     * @param phaseId      the ID of the phase to match.
     * @return the matching `SeasonTournamentPhase` object, or `null` if no match is found.
     */
    private static SeasonTournamentPhase findPhase(List<SeasonTournamentPhase> phases, Integer tournamentId, Integer phaseId) {
        return phases.stream()
                .filter(item -> Objects.equals(item.getIntTournamentId(), tournamentId) && Objects.equals(item.phaseId(), phaseId))
                .findFirst()
                .orElse(null);
    }

    /**
     * Finds the earliest temporary calendar event from the provided list of events.
     * This method determines the earliest event based on the round, month, week, and day of the week.
     *
     * @param events the list of temporary calendar events to search through.
     * @return an `Optional` containing the earliest `TempCalendarEvent`, or an empty `Optional` if the list is empty.
     */
    private static Optional<TempCalendarEvent> findEarliestEvent(List<TempCalendarEvent> events) {
        Comparator<TempCalendarEvent> comparator = Comparator
                .comparingInt(TempCalendarEvent::round)
                .thenComparingInt(TempCalendarEvent::month)
                .thenComparingInt(TempCalendarEvent::week)
                .thenComparingInt(TempCalendarEvent::dayOfWeek);
        return events.stream().min(comparator);
    }

    /**
     * Finds the last temporary calendar event for a specific tournament phase.
     * This method searches for the most recent event based on the month, week, day of the week, and round.
     *
     * @param tempCalendarEvents the list of temporary calendar events to search through.
     * @param tournamentId       the ID of the tournament to match.
     * @param phaseId            the ID of the phase to match.
     * @return the last `TempCalendarEvent` for the specified tournament phase, or `null` if no match is found.
     */
    private static TempCalendarEvent findLastTempCalendarEventForTournamentPhase(final List<TempCalendarEvent> tempCalendarEvents, final Integer tournamentId, final Integer phaseId) {
        return tempCalendarEvents.stream()
                .filter(e -> e.tournamentId().equals(tournamentId) && e.phaseId().equals(phaseId))
                .max(Comparator.comparingInt(TempCalendarEvent::month)
                        .thenComparingInt(TempCalendarEvent::week)
                        .thenComparingInt(TempCalendarEvent::dayOfWeek)
                        .thenComparingInt(TempCalendarEvent::round)
                )
                .orElse(null);
    }

    /**
     * Builds a `GameSaveStep` for the "close season" step in the game save process.
     * This method calculates the first day of January in the next year and sets it
     * as the date for the step. The step is initialized with the `CREATE_SEASON` next step.
     *
     * @param currentSeason the current game save season, used to determine the year
     *                      and associated game save information.
     * @return a `GameSaveStep` object representing the "close season" step.
     */
    public static GameSaveStep buildInCloseSeason(GameSaveSeason currentSeason) {
        Timestamp now = new Timestamp(System.currentTimeMillis());
        int nextYear = currentSeason.year() + 1;
        Date janFirst = firstDayOfMonthSql(nextYear, 1);
        NextStep nextStep = NextStepFactory.CREATE_SEASON;
        return new GameSaveStep(
                UUID.randomUUID(),
                nextStep,
                currentSeason.gameSaveId(),
                null, // at the current moment, seasonId is updated in CREATE_SEASON handler
                null, // no tournament data for this step
                null, // no phase data for this step
                null,  // no round data for this step
                nextStep.priority(),
                1,
                janFirst,
                false,
                now,
                now
        );
    }

    /**
     * Builds a `GameSaveStep` for a non-tournament step.
     * This method creates a step for operations that are not tied to a specific tournament or phase.
     *
     * @param rawSeason the raw season data used to populate the step.
     * @param nextStep  the next step to be performed.
     * @param date      the date associated with the step.
     * @param now       the current timestamp.
     * @return a `GameSaveStep` object representing the non-tournament step.
     */
    private static GameSaveStep buildNonTournamentStep(GameSaveSeasonRaw rawSeason, NextStep nextStep, Date date, Timestamp now) {
        return new GameSaveStep(
                UUID.randomUUID(),
                nextStep,
                rawSeason.gameSaveId(),
                rawSeason.id(),
                null, // no tournament data for this step
                null, // no phase data for this step
                null,  // no round data for this step
                nextStep.priority(),
                1,
                date,
                false,
                now,
                now
        );
    }

    /**
     * Builds a `GameSaveStep` for closing a tournament.
     * This method creates a step for closing a specific tournament in the game save process.
     *
     * @param rawSeason     the raw season data used to populate the step.
     * @param rawTournament the raw tournament data used to populate the step.
     * @param date          the date associated with the step.
     * @param now           the current timestamp.
     * @return a `GameSaveStep` object representing the close tournament step.
     */
    private static GameSaveStep buildCloseTournamentStep(GameSaveSeasonRaw rawSeason, SeasonTournamentRaw rawTournament, Date date, Timestamp now) {
        return new GameSaveStep(
                UUID.randomUUID(),
                NextStepFactory.CLOSE_TOURNAMENT,
                rawSeason.gameSaveId(),
                rawSeason.id(),
                rawTournament.id(),
                null, // no phase data for this step
                null,  // no round data for this step
                NextStepFactory.CLOSE_TOURNAMENT.priority(),
                1,
                date,
                false,
                now,
                now
        );
    }

    /**
     * Builds a `GameSaveStep` for a specific tournament phase.
     * This method creates a step for operations tied to a specific tournament phase.
     *
     * @param tournamentPhase the tournament phase data used to populate the step.
     * @param nextStep        the next step to be performed.
     * @param date            the date associated with the step.
     * @param now             the current timestamp.
     * @return a `GameSaveStep` object representing the phase step.
     */
    private static GameSaveStep buildPhaseStep(SeasonTournamentPhase tournamentPhase, NextStep nextStep, Date date, Timestamp now) {
        return new GameSaveStep(
                UUID.randomUUID(),
                nextStep,
                tournamentPhase.getGameSaveId(),
                tournamentPhase.getSeasonId(),
                tournamentPhase.getTournamentId(),
                tournamentPhase.id(),
                null,  // no round data for this step
                nextStep.priority(),
                1,
                date,
                false,
                now,
                now
        );
    }

    /**
     * Builds a `GameSaveStep` for a specific event in a tournament phase.
     * This method creates a step for operations tied to a specific event, such as a round, in a tournament phase.
     *
     * @param tournamentPhase the tournament phase data used to populate the step.
     * @param round           the round number associated with the event.
     * @param order           the order of the step.
     * @param nextStep        the next step to be performed.
     * @param date            the date associated with the step.
     * @param now             the current timestamp.
     * @return a `GameSaveStep` object representing the event step.
     */
    private static GameSaveStep buildEventStep(SeasonTournamentPhase tournamentPhase, int round, int order, NextStep nextStep, Date date, Timestamp now) {
        return new GameSaveStep(
                UUID.randomUUID(),
                nextStep,
                tournamentPhase.getGameSaveId(),
                tournamentPhase.getSeasonId(),
                tournamentPhase.getTournamentId(),
                tournamentPhase.id(),
                round,
                nextStep.priority(),
                order,
                date,
                false,
                now,
                now
        );
    }

    /**
     * Return java.sql.Date for the first day of the given month in the given year.
     */
    public static Date firstDayOfMonthSql(final int year, final int month) {
        // month: 1 (January) .. 12 (December)
        LocalDate firstDay = LocalDate.of(year, month, 1);
        return Date.valueOf(firstDay);
    }

    /**
     * Return java.sql.Date for the last day of the given month in the given year.
     */
    public static Date lastDayOfMonthSql(final int year, final int month) {
        // month: 1 (January) .. 12 (December)
        LocalDate lastDay = LocalDate.of(year, month, 1).withDayOfMonth(
                LocalDate.of(year, month, 1).lengthOfMonth()
        );
        return Date.valueOf(lastDay);
    }

}
