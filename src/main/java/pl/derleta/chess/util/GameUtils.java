package pl.derleta.chess.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pl.derleta.chess.domain.model.game.Game;
import pl.derleta.chess.domain.model.game.GameScore;
import pl.derleta.chess.domain.model.reference.GameType;
import pl.derleta.chess.domain.model.reference.Rules;
import pl.derleta.chess.domain.model.season.SeasonGroupPlayer;
import pl.derleta.chess.domain.model.season.SeasonPhaseGroup;
import pl.derleta.chess.domain.model.temp.TempCalendarEvent;
import pl.derleta.chess.util.tournament.TournamentUtils;

import java.sql.Date;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;


/**
 * Utility class providing helpers for constructing and manipulating {@code Game} related objects.
 * <p>
 * This class is final and intended to be used statically. It holds a logger and a set of
 * immutable constants used as defaults across game-building logic.
 * </p>
 *
 * <p><b>Thread-safety:</b> All exposed members are immutable constants; the class is stateless
 * and safe for concurrent use.</p>
 *
 * @see Rules
 * @see GameType
 */
public final class GameUtils {

    public static final int WIN_RESULT_ID = 1;

    private static final Logger logger = LoggerFactory.getLogger(GameUtils.class);

    private static final Rules DEFAULT_RULE = new Rules(0, "Default Rules", 3600, 10);
    private static final GameType DEFAULT_GAME_TYPE = new GameType(1, "Default Game Type", null);

    public static final List<Integer> CLASSICAL_GAME_TYPE_IDS = List.of(1, 2, 3, 4);

    /**
     * Updates a list of games with their corresponding scores.
     * <p>
     * This method groups the provided scores by game ID for efficient lookup,
     * then iterates through the list of games, retrieves the matching scores
     * for each game, and updates the game with those scores. The updated games
     * are returned as a new list.
     * </p>
     *
     * @param games  the list of {@code Game} objects to be updated
     * @param scores the list of {@code GameScore} objects containing the scores to be applied
     * @return a list of updated {@code Game} objects
     */
    public static List<Game> updateGames(List<Game> games, List<GameScore> scores) {
        Map<UUID, List<GameScore>> scoresByGameId = scores.stream()
                .collect(Collectors.groupingBy(GameScore::gameId));

        return games.stream()
                .map(game -> {
                    List<GameScore> gameScores = scoresByGameId.getOrDefault(game.id(), Collections.emptyList());
                    return updateGameWithScores(game, gameScores);
                }).toList();
    }

    /**
     * Updates a single game with the provided list of scores.
     * <p>
     * This method extracts the white and black player scores from the provided list of scores
     * and updates the game with these scores. The game's status is set to "FINISHED" and the
     * updated timestamp is set to the current time.
     * </p>
     *
     * @param game       the {@code Game} object to be updated
     * @param gameScores the list of {@code GameScore} objects containing the scores for the game
     * @return the updated {@code Game} object
     */
    private static Game updateGameWithScores(Game game, List<GameScore> gameScores) {
        var whiteScore = gameScores.stream().filter(GameScore::isWhite).findFirst().orElse(null);
        var blackScore = gameScores.stream().filter(item -> !item.isWhite()).findFirst().orElse(null);
        var now = Timestamp.from(Instant.now());
        return new Game(
                game.id(),
                game.name(),
                game.gameSaveId(),
                game.seasonId(),
                game.whitePlayer(),
                game.blackPlayer(),
                StatusUtils.FINISHED,
                game.rules(),
                game.gameType(),
                game.tournament(),
                game.phaseId(),
                game.groupId(),
                game.round(),
                game.date(),
                whiteScore,
                blackScore,
                now,
                game.createdAt()
        );
    }

    /**
     * Represents a collection of player pairs organized by round numbers.
     * <p>
     * The {@code EventPairs} record encapsulates a mapping between round numbers
     * and a list of pairs players. This can be used to manage events with multiple
     * rounds, where each round has specific pairings of players.
     * <p>
     * Immutable by design, this record ensures the data integrity of the event's
     * structure.
     *
     * @param map A mapping where the key is the round number (an {@code Integer}),
     *            and the value is a {@code List} of {@code Pair} objects representing
     *            the paired players for that round.
     */
    // key - round number, value - list of pairs of players
    public record EventPairs(Map<Integer, List<Pair>> map) {
    }

    /**
     * Represents an immutable pair of two SeasonGroupPlayer instances.
     * <p>
     * This class is a record that holds two objects of the type SeasonGroupPlayer,
     * referred to as `first` and `second`. It is designed to encapsulate a logical
     * pair of related SeasonGroupPlayer objects.
     * <p>
     * Instances of this class are immutable and designed to be used as data
     * carriers.
     */
    public record Pair(SeasonGroupPlayer first, SeasonGroupPlayer second) {
        public List<SeasonGroupPlayer> getList() {
            return java.util.Collections.unmodifiableList(java.util.Arrays.asList(this.first, this.second));
        }
    }

    /**
     * Builds a list of monthly games based on the given players, game types, rules, and temporary calendar events.
     * This method organizes players into different categories based on their tournament IDs and creates games accordingly.
     *
     * @param groupPlayers the list of {@code SeasonGroupPlayer} representing the players grouped by their season
     * @param gameTypes    the list of {@code GameType} specifying different game types to be used
     * @param rules        the list of {@code Rules} defining the rules for the games
     * @param tempCalendar the list of {@code TempCalendarEvent} representing temporary calendar events
     * @return a list of {@code Game} objects representing the constructed monthly games
     */
    public static List<Game> buildMonthlyGames(List<SeasonGroupPlayer> groupPlayers, List<GameType> gameTypes,
                                               List<Rules> rules, List<TempCalendarEvent> tempCalendar) {
        var derbyPlayers = groupPlayers.stream()
                .filter(p -> p.group().getTournamentIntId() == TournamentUtils.DERBY_ID)
                .toList();
        var cupOfNationsPlayers = groupPlayers.stream()
                .filter(p -> p.group().getTournamentIntId() == TournamentUtils.CUP_OF_NATIONS_ID)
                .toList();
        var otherPlayers = groupPlayers.stream()
                .filter(p -> p.group().getTournamentIntId() != TournamentUtils.DERBY_ID)
                .filter(p -> p.group().getTournamentIntId() != TournamentUtils.CUP_OF_NATIONS_ID)
                .toList();

        List<Game> result = new ArrayList<>(buildGamesFromData(otherPlayers, gameTypes, rules, tempCalendar));
        if (!derbyPlayers.isEmpty()) {
            var derbyGames = buildBestOfXGamesFromData(derbyPlayers, gameTypes, rules, tempCalendar);
            result.addAll(derbyGames);
        }

        if (!cupOfNationsPlayers.isEmpty()) {
            var cupOfNationsGames = createCupOfNationsEventPairs(cupOfNationsPlayers, gameTypes, rules, tempCalendar);
            result.addAll(cupOfNationsGames);
        }

        return result;
    }

    /**
     * Builds a list of games for a specific tournament phase based on the provided players, game types, rules,
     * temporary calendar events, and previous progressive players.
     * <p>
     * This method determines the type of tournament based on the tournament ID of the first player's group
     * and delegates the game-building process to the appropriate method.
     * </p>
     *
     * @param groupPlayers               the list of {@code SeasonGroupPlayer} representing the players grouped by their season
     * @param gameTypes                  the list of {@code GameType} specifying different game types to be used
     * @param rules                      the list of {@code Rules} defining the rules for the games
     * @param tempCalendar               the list of {@code TempCalendarEvent} representing temporary calendar events
     * @param previousProgressivePlayers the list of {@code SeasonGroupPlayer} representing players from previous progressive groups
     * @return a list of {@code Game} objects representing the constructed games for the tournament phase
     */
    public static List<Game> buildPhaseGames(List<SeasonGroupPlayer> groupPlayers,
                                             final List<GameType> gameTypes,
                                             final List<Rules> rules,
                                             final List<TempCalendarEvent> tempCalendar,
                                             List<SeasonGroupPlayer> previousProgressivePlayers) {
        var tournamentId = groupPlayers.getFirst().group().getTournamentIntId();
        return switch (tournamentId) {
            case TournamentUtils.DERBY_ID -> buildBestOfXGamesFromData(groupPlayers, gameTypes, rules, tempCalendar);
            case TournamentUtils.WORLD_CUP_ID, TournamentUtils.CONTINENTAL_CUP_ID, TournamentUtils.WINNING_CHALLENGE_ID,
                 TournamentUtils.FOURTH_CHALLENGE_ID ->
                    buildGamesFromData(groupPlayers, gameTypes, rules, tempCalendar);
            case TournamentUtils.CUP_OF_NATIONS_ID ->
                    createProgressiveGamesFromData(groupPlayers, gameTypes, rules, tempCalendar, previousProgressivePlayers);
            default -> List.of();
        };
    }

    /**
     * Creates progressive games from the provided data, including group players, game types, rules,
     * temporary calendar events, and previous progressive players.
     * <p>
     * This method organizes players into groups, processes the current and previous groups to generate
     * progressive event pairs, and builds games based on the provided rules, game types, and calendar events.
     * </p>
     *
     * @param groupPlayers               the list of {@code SeasonGroupPlayer} representing the players grouped by their season
     * @param gameTypes                  the list of {@code GameType} specifying different game types to be used
     * @param rules                      the list of {@code Rules} defining the rules for the games
     * @param tempCalendar               the list of {@code TempCalendarEvent} representing temporary calendar events
     * @param previousProgressivePlayers the list of {@code SeasonGroupPlayer} representing players from previous progressive groups
     * @return a list of {@code Game} objects representing the constructed progressive games
     */
    public static List<Game> createProgressiveGamesFromData(List<SeasonGroupPlayer> groupPlayers,
                                                            final List<GameType> gameTypes,
                                                            final List<Rules> rules,
                                                            final List<TempCalendarEvent> tempCalendar,
                                                            List<SeasonGroupPlayer> previousProgressivePlayers) {
        Map<SeasonPhaseGroup, List<SeasonGroupPlayer>> playersByGroup = sortPlayersByGroup(groupPlayers);
        Map<SeasonPhaseGroup, List<SeasonGroupPlayer>> previousGroups = sortPlayersByGroup(previousProgressivePlayers);

        Map<SeasonPhaseGroup, EventPairs> events = getProgressiveEvents(playersByGroup, previousGroups);
        GameBuildContext ctx = new GameBuildContext(rules, gameTypes);

        return buildGames(events, ctx.rulesMap, ctx.gameTypeMap, tempCalendar);
    }

    /**
     * Generates progressive event pairs for each group of players based on the current and previous groups.
     * <p>
     * This method processes the provided `playersByGroup` map, which contains the current groups of players,
     * and the `previousGroups` map, which contains the previous groups of players. It identifies relevant
     * previous groups for each current group, creates progressive event pairs, and maps them to their respective
     * groups.
     * <p>
     * The method performs the following steps:
     * 1. Iterates over each entry in the `playersByGroup` map.
     * 2. Extracts the current players and their IDs.
     * 3. Filters the `previousGroups` map to find relevant groups that share players with the current group.
     * 4. Creates progressive event pairs for the current group using the relevant previous groups.
     * 5. Stores the generated event pairs in the `events` map, keyed by the current group.
     *
     * @param playersByGroup A map where the key is a {@code SeasonPhaseGroup} representing the current group,
     *                       and the value is a list of {@code SeasonGroupPlayer} objects representing the players in that group.
     * @param previousGroups A map where the key is a {@code SeasonPhaseGroup} representing the previous group,
     *                       and the value is a list of {@code SeasonGroupPlayer} objects representing the players in that group.
     * @return A map where the key is a {@code SeasonPhaseGroup} representing the current group,
     * and the value is an {@code EventPairs} object containing the generated event pairs for that group.
     */
    public static Map<SeasonPhaseGroup, EventPairs> getProgressiveEvents(Map<SeasonPhaseGroup, List<SeasonGroupPlayer>> playersByGroup, Map<SeasonPhaseGroup, List<SeasonGroupPlayer>> previousGroups) {
        Map<SeasonPhaseGroup, EventPairs> events = new HashMap<>();
        for (var entry : playersByGroup.entrySet()) {

            List<SeasonGroupPlayer> currentPlayers = entry.getValue();
            Set<UUID> currentPlayerIds = currentPlayers.stream()
                    .map(p -> p.gameSavePlayer().id())
                    .collect(Collectors.toSet());

            Map<SeasonPhaseGroup, List<SeasonGroupPlayer>> relevantPreviousGroups = previousGroups.entrySet().stream()
                    .filter(e -> e.getValue().stream().anyMatch(p -> currentPlayerIds.contains(p.gameSavePlayer().id())))
                    .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));

            var pairs = createProgressiveEventPairs(currentPlayers, relevantPreviousGroups);
            events.put(entry.getKey(), pairs);
        }
        return events;
    }

    /**
     * Creates progressive event pairs for a tournament phase by balancing two groups of players
     * and generating pairings for multiple rounds.
     * <p>
     * This method performs the following steps:
     * 1. Validates the input list of players and the map of previous progressive players.
     * 2. Balances the two groups of players by adding BYE players to the smaller group if necessary.
     * 3. Generates pairings for each round by rotating one group and matching players from both groups.
     *
     * @param originalPlayers            A list of {@code SeasonGroupPlayer} objects representing the original players.
     *                                   Must contain at least two players.
     * @param previousProgressivePlayers A map where the key is a {@code SeasonPhaseGroup} and the value is a list of
     *                                   {@code SeasonGroupPlayer} objects representing the players in the previous phase.
     *                                   Must contain exactly two groups.
     * @return An {@code EventPairs} object containing the generated pairings for each round.
     * @throws IllegalArgumentException if the {@code originalPlayers} list is null or contains fewer than two players.
     */
    public static EventPairs createProgressiveEventPairs(List<SeasonGroupPlayer> originalPlayers, Map<SeasonPhaseGroup, List<SeasonGroupPlayer>> previousProgressivePlayers) {
        if (originalPlayers == null || originalPlayers.size() < 2)
            throw new IllegalArgumentException("Entry must contain at least two players");
        if (previousProgressivePlayers.size() != 2)
            logger.error("Previous progressive players must contain exactly two groups. Found: {}", previousProgressivePlayers.size());

        Map<UUID, SeasonGroupPlayer> playerMap = originalPlayers.stream()
                .collect(Collectors.toMap(p -> p.gameSavePlayer().id(), p -> p));
        List<UUID> originalPlayerIds = new ArrayList<>(playerMap.keySet());

        Iterator<List<SeasonGroupPlayer>> iterator = previousProgressivePlayers.values().iterator();
        List<UUID> groupA = iterator.hasNext() ? iterator.next().stream()
                .map(player -> player.gameSavePlayer().id())
                .filter(originalPlayerIds::contains)
                .collect(Collectors.toCollection(ArrayList::new)) : new ArrayList<>();
        List<UUID> groupB = iterator.hasNext() ? iterator.next().stream()
                .map(player -> player.gameSavePlayer().id())
                .filter(originalPlayerIds::contains)
                .collect(Collectors.toCollection(ArrayList::new)) : new ArrayList<>();

        validateProgressiveEventPairs(originalPlayerIds, groupA, groupB);

        Map<Integer, List<Pair>> result = new HashMap<>();
        List<UUID> rotatingGroupB = new ArrayList<>(groupB);
        int numRounds = Math.min(groupA.size(), groupB.size());
        for (int round = 0; round < numRounds; round++) {
            List<Pair> pairs = new ArrayList<>();
            // Create pairs for this round by matching each player in groupA with the corresponding player in rotatingGroupB
            for (int i = 0; i < groupA.size(); i++) {
                pairs.add(new Pair(playerMap.get(groupA.get(i)), playerMap.get(rotatingGroupB.get(i))));
            }

            result.put(round + 1, pairs);
            Collections.rotate(rotatingGroupB, -1);
        }
        return new EventPairs(result);
    }

    /**
     * Validates and adjusts the sizes of two groups (groupA and groupB) to ensure they are balanced
     * and consistent with the original player IDs.
     * <p>
     * This method performs the following checks and adjustments:
     * 1. Verifies that the total size of groupA and groupB matches the size of the original player IDs.
     * Logs an error if there is a mismatch.
     * 2. Ensures that groupA and groupB have the same size. If they are uneven, it balances them by
     * adding BYE players to the smaller group and logs an error.
     * <p>
     * Note: The groupA and groupB parameters must be mutable lists to allow adding BYE players.
     *
     * @param originalPlayerIds A list of UUIDs representing the IDs of the original players.
     * @param groupA            A mutable list of UUIDs representing the first group of players.
     * @param groupB            A mutable list of UUIDs representing the second group of players.
     * @throws UnsupportedOperationException if groupA or groupB are immutable lists
     */
    private static void validateProgressiveEventPairs(final List<UUID> originalPlayerIds, List<UUID> groupA, List<UUID> groupB) {
        if (originalPlayerIds.size() != groupA.size() + groupB.size()) {
            logger.error("Original players must contain exactly two same size groups. Found: {} vs {}", originalPlayerIds.size(), groupA.size() + groupB.size());
        }
        if (groupA.size() != groupB.size()) {
            logger.error("Previous progressive players must contain exactly two groups. Found: {} vs {}", groupA.size(), groupB.size());
            int maxSize = Math.max(groupA.size(), groupB.size());
            while (groupA.size() < maxSize) {
                groupA.add(SeasonGroupPlayer.BYE_PLAYER.gameSavePlayer().id());
            }
            while (groupB.size() < maxSize) {
                groupB.add(SeasonGroupPlayer.BYE_PLAYER.gameSavePlayer().id());
            }
        }
    }

    /**
     * The GameBuildContext class represents a context for building a game that maps rules
     * and game types by their respective identifiers. It ensures safe handling of null
     * lists by converting them into empty lists.
     * <p>
     * This class provides the following functionality:
     * - Maps a list of rules to a rule map using rule identifiers as keys.
     * - Maps a list of game types to a game type map using game type identifiers as keys.
     * <p>
     * The constructor of this class is designed to handle null input lists gracefully by
     * using empty collections as default.
     */
    private static class GameBuildContext {
        final Map<Integer, Rules> rulesMap;
        final Map<Integer, GameType> gameTypeMap;

        /**
         * Constructs a GameBuildContext object by creating maps of rules and game types based on their respective identifiers.
         * Handles null input lists by defaulting them to empty lists.
         *
         * @param rules     the list of rules to associate with their identifiers; if null, an empty list is used
         * @param gameTypes the list of game types to associate with their identifiers; if null, an empty list is used
         */
        GameBuildContext(List<Rules> rules, List<GameType> gameTypes) {
            List<Rules> safeRules = rules != null ? rules : Collections.emptyList();
            List<GameType> safeGameTypes = gameTypes != null ? gameTypes : Collections.emptyList();
            this.rulesMap = safeRules.stream().collect(Collectors.toMap(Rules::id, r -> r));
            this.gameTypeMap = safeGameTypes.stream().collect(Collectors.toMap(GameType::id, g -> g));
        }
    }

    /**
     * Generates a list of games using preseason data, which includes group players, game types,
     * rules, and temporary calendar events.
     *
     * @param groupPlayers a list of players categorized by their season phase groups
     * @param gameTypes    a list of game types used to classify games
     * @param rules        a list of rules associated with the games
     * @param tempCalendar a list of temporary calendar events used to assign dates for the games
     * @return a list of games created based on the preseason data
     */
    public static List<Game> buildGamesFromData(List<SeasonGroupPlayer> groupPlayers, List<GameType> gameTypes,
                                                List<Rules> rules, List<TempCalendarEvent> tempCalendar) {
        return buildGamesFromDataInternal(groupPlayers, gameTypes, rules, tempCalendar, GameUtils::buildGames);
    }

    /**
     * Constructs a list of 'best of X' games based on provided data for players, game types, rules,
     * and temporary calendar events. Uses an internal method to create the game list.
     *
     * @param groupPlayers a list of players grouped by season, providing the player data for the games.
     * @param gameTypes    a list of game types that define the types of games to be included in the selection.
     * @param rules        a list of rules that govern the structure and constraints of the games.
     * @param tempCalendar a list of temporary calendar events relevant to the games being created.
     * @return a list of games constructed based on the 'best of X' logic and provided inputs.
     */
    public static List<Game> buildBestOfXGamesFromData(List<SeasonGroupPlayer> groupPlayers, List<GameType> gameTypes,
                                                       List<Rules> rules, List<TempCalendarEvent> tempCalendar) {
        return buildGamesFromDataInternal(groupPlayers, gameTypes, rules, tempCalendar, GameUtils::buildBestOfXGames);
    }

    /**
     * Builds a list of Game objects based on the provided data, including group players,
     * game types, rules, temporary calendar events, and a custom builder function.
     *
     * @param groupPlayers    a list of SeasonGroupPlayer objects, representing players grouped by their season and phase
     * @param gameTypes       a list of GameType objects, representing the types of games to be created
     * @param rules           a list of Rules objects, defining the rules applicable to the games
     * @param tempCalendar    a list of TempCalendarEvent objects, representing temporary calendar events
     * @param builderFunction a GamesBuilderFunction to apply for constructing the games using the given data
     * @return a list of Game objects created using the provided data and builder function
     */
    private static List<Game> buildGamesFromDataInternal(List<SeasonGroupPlayer> groupPlayers, List<GameType> gameTypes,
                                                         List<Rules> rules, List<TempCalendarEvent> tempCalendar,
                                                         GamesBuilderFunction builderFunction) {
        // sort by SeasonPhaseGroup
        Map<SeasonPhaseGroup, List<SeasonGroupPlayer>> playersByGroup = sortPlayersByGroup(groupPlayers);
        Map<SeasonPhaseGroup, EventPairs> events = getEvents(playersByGroup);
        GameBuildContext ctx = new GameBuildContext(rules, gameTypes);
        return builderFunction.apply(events, ctx.rulesMap, ctx.gameTypeMap, tempCalendar);
    }

    /**
     * Functional interface representing a builder function to construct a list of games.
     * This interface is intended to process several input parameters including event mappings,
     * rule configurations, game types, and temporary calendar events, to produce a list of
     * {@code Game} objects.
     * <p>
     * The {@code apply} method should define the logic necessary to process the inputs and
     * return the resulting {@code List<Game>}.
     */
    @FunctionalInterface
    private interface GamesBuilderFunction {
        List<Game> apply(
                Map<SeasonPhaseGroup, EventPairs> events,
                Map<Integer, Rules> rules,
                Map<Integer, GameType> gameTypes,
                List<TempCalendarEvent> tempCalendar
        );
    }

    /**
     * Creates a list of game events for the Cup of Nations by generating event pairs for each group of players
     * and building games based on the provided rules, game types, and a temporary calendar.
     *
     * @param groupPlayers a list of players grouped by season groups; used to divide players into their respective groups
     * @param gameTypes    a list of game types that define the types of games to be created
     * @param rules        a list of rules to be applied when generating game events
     * @param tempCalendar a list of temporary calendar events used to schedule the generated games
     * @return a list of games generated based on the processed event pairs and provided input parameters
     */
    public static List<Game> createCupOfNationsEventPairs(List<SeasonGroupPlayer> groupPlayers, List<GameType> gameTypes, List<Rules> rules, List<TempCalendarEvent> tempCalendar) {
        Map<SeasonPhaseGroup, List<SeasonGroupPlayer>> playersByGroup = sortPlayersByGroup(groupPlayers);
        Map<SeasonPhaseGroup, EventPairs> events = new HashMap<>();
        for (var entry : playersByGroup.entrySet()) {
            var pairs = createRoundRobinEventPairs(entry.getValue());
            events.put(entry.getKey(), pairs);
        }
        GameBuildContext ctx = new GameBuildContext(rules, gameTypes);
        return buildGames(events, ctx.rulesMap, ctx.gameTypeMap, tempCalendar);
    }

    /**
     * Sorts and groups a list of players by their associated group.
     *
     * @param groupPlayers a list of SeasonGroupPlayer objects to be grouped
     * @return a map where the keys are SeasonPhaseGroup objects and the values are lists of SeasonGroupPlayer objects grouped by the key
     */
    private static Map<SeasonPhaseGroup, List<SeasonGroupPlayer>> sortPlayersByGroup(List<SeasonGroupPlayer> groupPlayers) {
        return groupPlayers.stream()
                .collect(Collectors.groupingBy(SeasonGroupPlayer::group));
    }

    /**
     * Generates a mapping of season phase groups to their corresponding event pairs.
     *
     * @param playersByGroup a map where the key is a SeasonPhaseGroup and the value
     *                       is a list of SeasonGroupPlayer objects associated with that group
     * @return a map where the key is a SeasonPhaseGroup and the value is an EventPairs
     * object representing the corresponding events for that group
     */
    private static Map<SeasonPhaseGroup, EventPairs> getEvents(Map<SeasonPhaseGroup, List<SeasonGroupPlayer>> playersByGroup) {
        Map<SeasonPhaseGroup, EventPairs> events = new HashMap<>();
        for (var entry : playersByGroup.entrySet()) {
            var pairs = getEvents(entry);
            events.put(entry.getKey(), pairs);
        }
        return events;
    }


    /**
     * Generates event pairs based on the type of tournament and the provided event map entry.
     *
     * @param eventsMapEntry a map entry containing a {@link SeasonPhaseGroup} as the key and a
     *                       list of {@link SeasonGroupPlayer} as the value. The map entry represents
     *                       the grouping of players and tournament phase details.
     * @return an {@link EventPairs} object containing the event matches or pairs generated based on
     * the tournament type and provided information in the map entry.
     * @throws UnsupportedOperationException if the tournament type is not supported, or specific
     *                                       tournaments are not implemented.
     */
    public static EventPairs getEvents(Map.Entry<SeasonPhaseGroup, List<SeasonGroupPlayer>> eventsMapEntry) {
        int tournamentId = eventsMapEntry.getKey().getTournamentIntId();
        return switch (tournamentId) {
            case TournamentUtils.LEAGUE_ID,
                 TournamentUtils.FOURTH_CHALLENGE_ID,
                 TournamentUtils.MASTERS_ID -> createRoundRobinEventPairs(eventsMapEntry.getValue());
            case TournamentUtils.WINNING_CHALLENGE_ID -> createKnockOutEventPairs(eventsMapEntry.getValue());
            case TournamentUtils.WORLD_CUP_ID,
                 TournamentUtils.CONTINENTAL_CUP_ID -> createCupEventPairs(eventsMapEntry);
            case TournamentUtils.SWISS_NATIONAL_ID,
                 TournamentUtils.SWISS_CONTINENTAL_ID,
                 TournamentUtils.SWISS_WORLD_ID,
                 TournamentUtils.SWISS_RANDOM_ID ->
                    createSwissPairsByRanking(eventsMapEntry.getValue(), TournamentUtils.DEFAULT_SWISS_GROUP_ROUNDS);
            case TournamentUtils.CUP_OF_NATIONS_ID -> throw new UnsupportedOperationException(String.format(
                    "Trying to build EventPairs for tournamentID: %d. Progressive tournaments are not supported by this method.",
                    tournamentId));
            default -> throw new UnsupportedOperationException(String.format(
                    "Tournament ID %d is not supported by this method.",
                    tournamentId));
        };
    }

    /**
     * Creates event pairs for a cup based on the phase of the season.
     *
     * @param eventsMapEntry a map entry containing the season phase group as the key and
     *                       a list of season group players as the value
     * @return an EventPairs object containing the created event pairs for the specified cup phase
     */
    public static EventPairs createCupEventPairs(Map.Entry<SeasonPhaseGroup, List<SeasonGroupPlayer>> eventsMapEntry) {
        var key = eventsMapEntry.getKey();
        if (key.phase().phaseId() == 1) {
            return createRoundRobinEventPairs(eventsMapEntry.getValue());
        } else {
            return createKnockOutEventPairs(eventsMapEntry.getValue());
        }
    }

    /**
     * Generates event pairings for a round-robin tournament scheduling based on the given list of players.
     * If the number of players is odd, a bye player is automatically added to ensure an even pairing.
     *
     * @param originalPlayers the list of players participating in the tournament. Must contain at least two players.
     *                        If null or fewer than two players are provided, an IllegalArgumentException is thrown.
     * @return an EventPairs object containing the round-robin pairing schedule for the provided players.
     * The map inside EventPairs associates each round with a list of player pairs.
     * @throws IllegalArgumentException if the input list is null or has fewer than two players.
     */
    public static EventPairs createRoundRobinEventPairs(List<SeasonGroupPlayer> originalPlayers) {
        if (originalPlayers == null || originalPlayers.size() < 2) {
            throw new IllegalArgumentException("Entry must contain at least two players");
        }

        List<SeasonGroupPlayer> players = new ArrayList<>(originalPlayers);
        if (players.size() % 2 != 0) {
            players.add(SeasonGroupPlayer.BYE_PLAYER); // Add a bye if odd number of players
        }

        Map<Integer, List<Pair>> result = new HashMap<>();
        int rounds = players.size() - 1;

        for (int round = 0; round < rounds; round++) {
            List<Pair> pairs = new ArrayList<>();
            for (int i = 0; i < players.size() / 2; i++) {
                SeasonGroupPlayer p1 = players.get(i);
                SeasonGroupPlayer p2 = players.get(players.size() - 1 - i);
                if (p1 != null && p2 != null) {
                    pairs.add(new Pair(p1, p2));
                }
            }
            result.put(round + 1, pairs);
            players.add(1, players.removeLast()); // Rotate players
        }

        return new EventPairs(result);
    }

    /**
     * Generates knockout event pairing for a list of players. If the number of players
     * is not a power of two, BYE players are added to make the total count a power of two.
     *
     * @param originalPlayers the list of players participating in the event. It must contain
     *                        at least two players; otherwise, an IllegalArgumentException is thrown.
     * @return an EventPairs object that contains the pairing for the knockout event.
     * @throws IllegalArgumentException if the provided list contains fewer than two players.
     */
    public static EventPairs createKnockOutEventPairs(final List<SeasonGroupPlayer> originalPlayers) {
        if (originalPlayers == null || originalPlayers.size() < 2) {
            throw new IllegalArgumentException("Entry must contain at least two players");
        }

        List<SeasonGroupPlayer> players = new ArrayList<>(originalPlayers);
        // fill to power of two BYE_PLAYERS
        int nextPowerOfTwo = Integer.highestOneBit(players.size());
        if (nextPowerOfTwo < players.size()) {
            nextPowerOfTwo <<= 1;
        }
        while (players.size() < nextPowerOfTwo) {
            players.add(SeasonGroupPlayer.BYE_PLAYER);
        }

        Map<Integer, List<Pair>> result = new HashMap<>();
        List<Pair> pairs = new ArrayList<>();
        for (int i = 0; i < players.size(); i += 2) {
            SeasonGroupPlayer p1 = players.get(i);
            SeasonGroupPlayer p2 = players.get(i + 1);
            if (p1 != null && p2 != null) {
                pairs.add(new Pair(p1, p2));
            }
        }
        result.put(1, pairs);

        return new EventPairs(result);
    }

    /**
     * Creates Swiss pairing for players based on their global rankings and tournament settings.
     * The Swiss system pairs players in successive rounds such that players with similar
     * scores face each other, while ensuring minimal repetition of matchups.
     *
     * @param originalPlayers the list of players to be paired, ordered by their initial rankings
     *                        or positions
     * @param maxGames        the maximum number of games each player can participate in during the tournament
     * @return an EventPairs object containing the round-wise pairings of players for the tournament
     */
    public static EventPairs createSwissPairsByRanking(final List<SeasonGroupPlayer> originalPlayers, final int maxGames) {
        if (originalPlayers == null || originalPlayers.size() < 2) {
            return new EventPairs(Collections.emptyMap());
        }

        List<SeasonGroupPlayer> players = originalPlayers.stream()
                .sorted(Comparator.comparing(SeasonGroupPlayer::getGlobalPositon))
                .toList();

        Map<SeasonGroupPlayer, Integer> gamesPlayed = players.stream()
                .collect(Collectors.toMap(p -> p, _ -> 0));
        Set<Set<SeasonGroupPlayer>> playedPairs = new HashSet<>(); // set instead of Pair allows check (a, b) and (b, a) as the same pair
        Map<Integer, List<Pair>> rounds = new HashMap<>();
        Set<SeasonGroupPlayer> byePlayers = new HashSet<>();

        for (int round = 1; round <= maxGames; round++) {
            List<SeasonGroupPlayer> available = players.stream()
                    .filter(p -> gamesPlayed.get(p) < maxGames)
                    .toList();
            if (available.size() < 2) break;

            List<Pair> roundPairs = new ArrayList<>();
            Set<SeasonGroupPlayer> used = new HashSet<>();

            // BYE for odd number of players
            if (available.size() % 2 != 0) {
                assignByePlayer(available, byePlayers, used, roundPairs);
            }

            // Try to pair players, prefer unique pairs
            for (SeasonGroupPlayer p1 : available) {
                if (used.contains(p1)) continue;
                boolean paired = tryPairUniquePlayers(p1, available, used, playedPairs, roundPairs, gamesPlayed);
                if (!paired) tryPairPlayers(p1, available, used, roundPairs, gamesPlayed);
            }
            if (roundPairs.isEmpty()) break;
            rounds.put(round, roundPairs);
        }
        return new EventPairs(rounds);
    }

    /**
     * Assigns a bye to an available player for the current round of a tournament.
     * <p>
     * This method checks the list of available players and finds the first player who has not
     * already been assigned a bye for the round. Once identified, the player is paired with
     * a special BYE_PLAYER constant to indicate they are skipping the round. The relevant data
     * structures are updated to reflect the assignment.
     *
     * @param available  the list of players who are eligible for a bye
     * @param byePlayers the set of players who have already been assigned a bye
     * @param used       the set of players who have already been used in the current round
     * @param roundPairs the list of player pairs for the current round
     */
    private static void assignByePlayer(List<SeasonGroupPlayer> available,
                                        Set<SeasonGroupPlayer> byePlayers,
                                        Set<SeasonGroupPlayer> used,
                                        List<Pair> roundPairs
    ) {
        available.stream()
                .filter(p -> !byePlayers.contains(p))
                .findFirst()
                .ifPresent(p -> {
                    roundPairs.add(new Pair(p, SeasonGroupPlayer.BYE_PLAYER));
                    byePlayers.add(p);
                    used.add(p);
                });
    }

    /**
     * Attempts to pair a given player with another unique available player by following specific constraints.
     * This method ensures that the players are not already used in the current round, are not paired with themselves,
     * and have not been previously paired together. If a valid pairing is found, it updates the relevant lists,
     * sets, and maps to reflect the new pairing.
     *
     * @param p1          the player to be paired with another player
     * @param available   the list of players available for pairing
     * @param used        the set of players that have already been paired in this round
     * @param playedPairs the set of player pairs that have already played together
     * @param roundPairs  the list of player pairs formed for the current round
     * @param gamesPlayed the map tracking the count of games played by each player
     * @return true if a unique pairing was successfully created, false otherwise
     */
    private static boolean tryPairUniquePlayers(SeasonGroupPlayer p1,
                                                List<SeasonGroupPlayer> available,
                                                Set<SeasonGroupPlayer> used,
                                                Set<Set<SeasonGroupPlayer>> playedPairs,
                                                List<Pair> roundPairs,
                                                Map<SeasonGroupPlayer, Integer> gamesPlayed
    ) {
        return available.stream()
                .filter(p2 -> !used.contains(p2)
                        && !p1.equals(p2)
                        && !playedPairs.contains(Set.of(p1, p2)))
                .findFirst()
                .map(p2 -> {
                    roundPairs.add(new Pair(p1, p2));
                    playedPairs.add(Set.of(p1, p2));
                    gamesPlayed.merge(p1, 1, Integer::sum);
                    gamesPlayed.merge(p2, 1, Integer::sum);
                    used.add(p1);
                    used.add(p2);
                    return true;
                }).orElse(false);
    }

    /**
     * Attempts to pair a given player with another available player from the list of available players.
     * The method ensures that players are not already used or paired with themselves.
     * Once paired, the pair is added to the round pairs list, the usage and games played data are updated.
     *
     * @param p1          the player to be paired with another player
     * @param available   the list of players available for pairing
     * @param used        the set of players that have already been paired in this round
     * @param roundPairs  the list of player pairs formed for the current round
     * @param gamesPlayed the map tracking the count of games played by each player
     */
    private static void tryPairPlayers(SeasonGroupPlayer p1,
                                       List<SeasonGroupPlayer> available,
                                       Set<SeasonGroupPlayer> used,
                                       List<Pair> roundPairs,
                                       Map<SeasonGroupPlayer, Integer> gamesPlayed
    ) {
        available.stream()
                .filter(p2 -> !used.contains(p2) && !p1.equals(p2))
                .findFirst()
                .ifPresent(p2 -> {
                    roundPairs.add(new Pair(p1, p2));
                    gamesPlayed.merge(p1, 1, Integer::sum);
                    gamesPlayed.merge(p2, 1, Integer::sum);
                    used.add(p1);
                    used.add(p2);
                });
    }

    /**
     * Builds a list of Game objects from the provided events, rules, game types, and temporary calendar events.
     * Each entry in the events map is processed to generate a collection of games based on the input data.
     *
     * @param events       a map where the key represents the season phase group and the value is the event pairs
     *                     containing the rounds and player pairs for those events
     * @param rules        a map of rule identifiers to their corresponding Rules objects, used to configure the games
     * @param gameTypes    a map of game type identifiers to their corresponding GameType objects, specifying the
     *                     type of the games
     * @param tempCalendar a list of temporary calendar events that provides scheduling details for the games
     * @return a list of Game objects representing the games generated based on the provided input
     */
    public static List<Game> buildGames(
            final Map<SeasonPhaseGroup, EventPairs> events,
            final Map<Integer, Rules> rules,
            final Map<Integer, GameType> gameTypes,
            final List<TempCalendarEvent> tempCalendar) {
        return buildGamesInternal(events, rules, gameTypes, tempCalendar, GameUtils::getRoundGames);
    }

    /**
     * Builds a list of games configured as "Best of X" series based on the provided event details, rules, and game types.
     *
     * @param events       a map of SeasonPhaseGroup instances to their associated EventPairs, defining the event structure.
     * @param rules        a map where the key is an integer identifier for rules, and the value is a Rules object that specifies the rule set.
     * @param gameTypes    a map where the key is an integer identifier for game types, and the value is a GameType object that specifies the game type details.
     * @param tempCalendar a list of TempCalendarEvent objects that represent temporary calendar scheduling events.
     * @return a list of Game objects representing the constructed "Best of X" game series.
     */
    public static List<Game> buildBestOfXGames(
            final Map<SeasonPhaseGroup, EventPairs> events,
            final Map<Integer, Rules> rules,
            final Map<Integer, GameType> gameTypes,
            final List<TempCalendarEvent> tempCalendar) {
        return buildGamesInternal(events, rules, gameTypes, tempCalendar, GameUtils::getBestOfXRoundGames);
    }

    /**
     * Builds a list of {@link Game} objects based on the provided event data, rules, game types,
     * temporary calendar events, and a function to process game rounds.
     *
     * @param events        a map where the key represents the season phase group and the value contains event pairs
     * @param rules         a map of rule configurations, where each key is the rule ID and the value is the corresponding {@link Rules} object
     * @param gameTypes     a map of game types, where each key is the game type ID and the value is the corresponding {@link GameType} object
     * @param tempCalendar  a list of temporary calendar events used during the building process
     * @param roundFunction a functional interface that processes game rounds based on events and associated parameters
     * @return a list of {@link Game} objects built using the provided inputs
     */
    private static List<Game> buildGamesInternal(
            final Map<SeasonPhaseGroup, EventPairs> events,
            final Map<Integer, Rules> rules,
            final Map<Integer, GameType> gameTypes,
            final List<TempCalendarEvent> tempCalendar,
            GameRoundFunction roundFunction) {
        List<Game> result = new ArrayList<>();
        for (var entry : events.entrySet()) {
            var group = entry.getKey();
            var eventPairs = entry.getValue();
            for (var event : eventPairs.map().entrySet()) {
                var applyResult = roundFunction.apply(event, group, rules, gameTypes, tempCalendar);
                result.addAll(applyResult);
            }
        }
        return result;
    }

    /**
     * Functional interface defining the behavior for processing a game round
     * based on input parameters such as event data, season phase group,
     * rules, game types, and temporary calendar events.
     * <p>
     * This interface represents a single method contract to be implemented
     * for applying the function to the given input parameters and returning
     * the resulting collection of games.
     */
    @FunctionalInterface
    private interface GameRoundFunction {
        Collection<Game> apply(
                Map.Entry<Integer, List<GameUtils.Pair>> event,
                SeasonPhaseGroup group,
                Map<Integer, Rules> rules,
                Map<Integer, GameType> gameTypes,
                List<TempCalendarEvent> tempCalendar
        );
    }

    /**
     * Generates a collection of Game instances based on the provided round details, group, rules,
     * game types, and temporary calendar events. Each Pair in the round is converted into a Game object.
     *
     * @param event        a Map.Entry representing the round information where the key is the round number
     *                     and the value is the list of player pairs (Pair) for that round
     * @param group        the season phase group providing tournament, phase, and group context for the games
     * @param rules        a map of tournament IDs to their corresponding rules, used to configure the games
     * @param gameTypes    a map of tournament IDs to their corresponding game types, used to specify the type of game
     * @param tempCalendar a list of temporary calendar events used to determine the dates of the games
     * @return a collection of Game objects generated for the specified round
     */
    public static Collection<Game> getRoundGames(final Map.Entry<Integer, List<Pair>> event, SeasonPhaseGroup group,
                                                 final Map<Integer, Rules> rules, Map<Integer, GameType> gameTypes,
                                                 final List<TempCalendarEvent> tempCalendar) {
        var round = event.getKey();
        var pairs = event.getValue();
        List<Game> result = new ArrayList<>();
        for (var pair : pairs) {
            result.add(
                    getGameFromPair(round, pair, group, rules, gameTypes, tempCalendar)
            );
        }
        return result;
    }

    /**
     * Generates a collection of games for a best-of-X round format based on the given event,
     * season phase group, rules, game types, and temporary calendar events.
     *
     * @param event        the map entry containing an integer key and a list of pairs representing the event data
     * @param group        the season phase group associated with the games
     * @param rules        a map of integer keys to Rules objects defining the rules for the games
     * @param gameTypes    a map of integer keys to GameType objects specifying the types of games
     * @param tempCalendar a list of temporary calendar events influencing game scheduling
     * @return a collection of Game objects generated for the specified best-of-X round format
     */
    public static Collection<Game> getBestOfXRoundGames(final Map.Entry<Integer, List<Pair>> event,
                                                        SeasonPhaseGroup group,
                                                        final Map<Integer, Rules> rules,
                                                        Map<Integer, GameType> gameTypes,
                                                        final List<TempCalendarEvent> tempCalendar) {
        List<Game> result = new ArrayList<>();
        for (var pair : event.getValue()) {
            for (int round = 1; round <= 3; round++) {
                result.add(getGameFromPair(round, pair, group, rules, gameTypes, tempCalendar));
            }
        }
        return result;
    }


    /**
     * Creates and returns a new Game instance using the provided parameters. This method
     * generates a unique identifier for the game, sets up the name, players, rules, type, and status,
     * and determines the game's date based on the provided temporary calendar and group details.
     *
     * @param round        the round number in the current phase group for which the game is being created
     * @param pair         a Pair object containing the two players that will participate in the game
     * @param group        the season phase group providing tournament, phase, and group context for the game
     * @param rules        a map of tournament IDs with their corresponding rules
     * @param gameTypes    a map of tournament IDs to their corresponding game types
     * @param tempCalendar a list of temporary calendar events used to determine the game's date
     * @return a Game object representing the created game with initialized properties
     */
    public static Game getGameFromPair(final Integer round, final Pair pair,
                                       final SeasonPhaseGroup group, Map<Integer, Rules> rules,
                                       final Map<Integer, GameType> gameTypes,
                                       final List<TempCalendarEvent> tempCalendar) {
        var pai1 = pair.first();
        var pai2 = pair.second();
        int tournamentId = group.getTournamentIntId();
        Timestamp now = new Timestamp(System.currentTimeMillis());

        return new Game(
                UUID.randomUUID(),
                getGameName(pai1, pai2, group, round),
                group.getGameSaveId(),
                group.getSeasonId(),
                pair.first().gameSavePlayer(),
                pair.second().gameSavePlayer(),
                StatusUtils.NOT_STARTED,
                rules.getOrDefault(tournamentId, DEFAULT_RULE),
                gameTypes.getOrDefault(tournamentId, DEFAULT_GAME_TYPE),
                group.getTournament(),
                group.getPhaseId(),
                group.groupId(),
                round,
                getGameDate(tempCalendar, group, round),
                null,
                null,
                now,
                now
        );
    }

    /**
     * Generates and returns the name of a game based on the tournament, phase, group, round,
     * and the participating players.
     *
     * @param homePlayer the home player participating in the game, providing details like their display name
     * @param awayPlayer the away player participating in the game, providing details like their display name
     * @param group      the phase group that provides tournament, phase, and group information of the game
     * @param round      the round number of the game within the current tournament phase group
     * @return a formatted string representing the game name, including tournament, phase, group, round,
     * and the participating players' names
     */
    public static String getGameName(final SeasonGroupPlayer homePlayer, final SeasonGroupPlayer awayPlayer, final SeasonPhaseGroup group, final Integer round) {
        Objects.requireNonNull(homePlayer, "homePlayer");
        Objects.requireNonNull(awayPlayer, "awayPlayer");
        Objects.requireNonNull(group, "group");

        // enforce NPE when display names are missing (matches test expectation)
        String homeName = Objects.requireNonNull(homePlayer.getPlayerDisplayName(), "home player name");
        String awayName = Objects.requireNonNull(awayPlayer.getPlayerDisplayName(), "away player name");

        String tournamentName = group.getTournamentName();
        String phaseName = group.getPhaseName();
        String groupName = group.name();
        String roundStr = String.valueOf(round);

        return String.format("%s, %s, %s %s, %s vs %s",
                tournamentName, phaseName, groupName, roundStr, homeName, awayName);
    }

    /**
     * Retrieves the date of a game based on the provided calendar, phase group, and round.
     * If the game details cannot be found in the calendar or if any parameter is null,
     * a default futuristic date is returned.
     *
     * @param tempCalendar the list of temporary calendar events representing a season schedule
     * @param group        the group within a specific tournament phase for which the game date is required
     * @param round        the round number for which the game date is needed
     * @return the date of the game if found, or a default future date if no match exists or input is invalid
     */
    public static Date getGameDate(final List<TempCalendarEvent> tempCalendar, final SeasonPhaseGroup group, final Integer round) {
        if (tempCalendar == null || group == null || round == null) {
            return Date.valueOf("3000-01-01");
        }
        TempCalendarEvent tempCalendarEvent = tempCalendar.stream()
                .filter(item ->
                        Objects.equals(item.tournamentId(), group.getTournamentIntId())
                                && Objects.equals(item.phaseId(), group.getPhaseId())
                                && Objects.equals(item.round(), round))
                .findFirst().orElse(null);
        int year = group.getSeasonYear();
        if (tempCalendarEvent == null) {
            String date = String.format("%d-01-01", year + 1000);
            return Date.valueOf(date);
        }
        return CalendarUtils.getDate(year, tempCalendarEvent);
    }

    /**
     * Creates player pairs using the snake system pairing method. The players are first sorted
     * by their seed score in descending order and then paired accordingly. If the number of players
     * is odd, the last player is paired with a predefined "BYE" player.
     *
     * @param players the list of players to be paired, each represented as a SeasonGroupPlayer object
     * @return a list of pairs, where each pair contains two SeasonGroupPlayer objects. In cases of an odd
     * number of players, one pair will include the "BYE" player as the second participant
     */
    public static List<Pair> createPlayerPairsWithSnakeSystem(List<SeasonGroupPlayer> players) {
        // Sort players by Seed Score in descending order
        List<SeasonGroupPlayer> mutablePlayers = new ArrayList<>(players);
        mutablePlayers.sort(Comparator.comparingInt(SeasonGroupPlayer::getSeedScore).reversed());

        List<GameUtils.Pair> pairs = new ArrayList<>();
        int n = mutablePlayers.size();
        for (int i = 0; i < n / 2; i++) {
            pairs.add(new GameUtils.Pair(mutablePlayers.get(i), mutablePlayers.get(n - i - 1)));
        }
        if (n % 2 != 0) {
            // Handle odd player count by adding the last player as a single pair
            pairs.add(new GameUtils.Pair(mutablePlayers.get(n / 2), SeasonGroupPlayer.BYE_PLAYER));
        }
        return pairs;
    }

}
