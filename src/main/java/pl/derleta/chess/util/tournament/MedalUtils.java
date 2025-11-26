package pl.derleta.chess.util.tournament;

import pl.derleta.chess.domain.model.game.save.GameSaveMedal;
import pl.derleta.chess.domain.model.reference.Trophy;
import pl.derleta.chess.domain.model.season.SeasonGroupPlayer;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

import static pl.derleta.chess.util.tournament.TournamentUtils.*;


/**
 * Utility class for operations related to tournament medals.
 * <p>
 * This class provides static methods for finding medalists and creating medal objects
 * based on tournament, phase, and player data. It is not intended to be instantiated.
 */
public final class MedalUtils {

    public static final Integer GOLD_TROPHY_ID = 1;

    private MedalUtils() {
    }

    private static final List<Integer> MEDAL_POSITIONS = List.of(1, 2, 3);

    /**
     * used to get phase group players that contain candidates for medal positions
     */
    public static final Map<Integer, List<Integer>> TOURNAMENT_MEDAL_PHASES = Map.ofEntries(
            Map.entry(LEAGUE_ID, List.of(1)),
            Map.entry(DERBY_ID, List.of(8, 7)),
            Map.entry(WORLD_CUP_ID, List.of(6, 5)),
            Map.entry(CONTINENTAL_CUP_ID, List.of(41, 42, 43, 44, 45, 46, 47, 31, 32, 33, 34, 35, 36, 37)),
            Map.entry(SWISS_NATIONAL_ID, List.of(1, 2, 3)),
            Map.entry(SWISS_CONTINENTAL_ID, List.of(1, 2, 3)),
            Map.entry(SWISS_WORLD_ID, List.of(1, 2, 3)),
            Map.entry(SWISS_RANDOM_ID, List.of(1, 2, 3)),
            Map.entry(CUP_OF_NATIONS_ID, List.of(5)),
            Map.entry(WINNING_CHALLENGE_ID, List.of(9, 8)),
            Map.entry(FOURTH_CHALLENGE_ID, List.of(5)),
            Map.entry(MASTERS_ID, List.of(1))
    );

    /**
     * Finds medalists from the given list of candidates based on the tournament type.
     * <p>
     * This method determines the tournament ID from the candidates, retrieves the associated
     * trophy and phases, and delegates the medalist selection to the appropriate method
     * depending on the tournament type. If the candidate list is empty or the tournament ID
     * is not recognized, an empty list is returned.
     *
     * @param candidates the list of `SeasonGroupPlayer` objects to process
     * @return a list of `GameSaveMedal` objects representing the medalists, or an empty list
     * if no medalists are found
     */
    public static List<GameSaveMedal> findMedalists(List<SeasonGroupPlayer> candidates) {
        if (candidates.isEmpty()) return List.of();
        var tournamentId = candidates.getFirst().tournamentId();
        var trophy = TrophyUtils.trophyMap.get(tournamentId);
        var phases = TOURNAMENT_MEDAL_PHASES.get(tournamentId);

        return switch (tournamentId) {
            case LEAGUE_ID, CUP_OF_NATIONS_ID, FOURTH_CHALLENGE_ID, MASTERS_ID ->
                    findMedalistsInSinglePhase(candidates, phases.getFirst(), trophy);
            case DERBY_ID, WORLD_CUP_ID, WINNING_CHALLENGE_ID -> findMedalists(candidates, phases, trophy);
            case CONTINENTAL_CUP_ID, SWISS_NATIONAL_ID, SWISS_CONTINENTAL_ID, SWISS_WORLD_ID, SWISS_RANDOM_ID ->
                    findMedalistsForEachPhase(candidates, trophy);
            default -> List.of();
        };
    }

    /**
     * Finds medalists in a single phase from the given list of candidates.
     * <p>
     * This method filters the players belonging to the specified phase ID,
     * checks if their positions are within the predefined medal positions,
     * and creates a `GameSaveMedal` object for each eligible player.
     *
     * @param candidates the list of `SeasonGroupPlayer` objects to process
     * @param phaseId    the ID of the phase to filter players by
     * @param trophy     the trophy associated with the tournament
     * @return a list of `GameSaveMedal` objects representing the medalists
     */
    public static List<GameSaveMedal> findMedalistsInSinglePhase(final List<SeasonGroupPlayer> candidates, final Integer phaseId, final Trophy trophy) {
        var phasePlayers = getCandidatesGroupedByPhaseDesc(candidates).getOrDefault(phaseId, List.of());
        return phasePlayers.stream()
                .filter(player -> MEDAL_POSITIONS.contains(player.position()))
                .map(player -> createMedal(player, trophy))
                .toList();
    }

    /**
     * Finds medalists from the given list of candidates for the specified tournament and phases.
     * <p>
     * This method processes the candidates by grouping them based on their phase and group IDs,
     * sorting them by their positions, and creating a `GameSaveMedal` object for the top players.
     * The method stops once three medals are created.
     *
     * @param candidates the list of `SeasonGroupPlayer` objects to process
     * @param phases     the list of phase IDs to consider, in descending order
     * @param trophy     the trophy associated with the tournament
     * @return a list of up to three `GameSaveMedal` objects representing the medalists
     */
    public static List<GameSaveMedal> findMedalists(List<SeasonGroupPlayer> candidates, List<Integer> phases, Trophy trophy) {
        var phasesDesc = phases.stream().sorted(Comparator.reverseOrder()).toList();
        List<GameSaveMedal> result = new ArrayList<>(3);
        int position = 1;
        for (Integer phaseId : phasesDesc) {
            Map<Integer, List<SeasonGroupPlayer>> phaseCandidatesByGroup = candidates.stream()
                    .filter(item -> item.phaseId().equals(phaseId))
                    .collect(Collectors.groupingBy(
                            SeasonGroupPlayer::groupId));

            for (var entry : phaseCandidatesByGroup.entrySet()) {
                var sortedPlayers = entry.getValue().stream()
                        .sorted(Comparator.comparingInt(SeasonGroupPlayer::position))
                        .toList();
                for (SeasonGroupPlayer player : sortedPlayers) {
                    result.add(createMedal(player, trophy, position));
                    position++;
                    if (position > 3) return result;
                }
            }
        }
        return result;
    }

    /**
     * Finds medalists for each phase from the given list of candidates and trophy.
     * <p>
     * The method groups the candidates by their phase IDs in descending order,
     * filters players based on their positions (only medal positions are considered),
     * and creates a `GameSaveMedal` object for each eligible player.
     *
     * @param candidates the list of `SeasonGroupPlayer` objects to process
     * @param trophy     the trophy associated with the tournament
     * @return a list of `GameSaveMedal` objects representing the medalists
     */
    public static List<GameSaveMedal> findMedalistsForEachPhase(final List<SeasonGroupPlayer> candidates, final Trophy trophy) {
        var groupedByPhaseDesc = getCandidatesGroupedByPhaseDesc(candidates);
        List<GameSaveMedal> result = new ArrayList<>();

        groupedByPhaseDesc.forEach((_, players) -> players.stream()
                .filter(player -> MEDAL_POSITIONS.contains(player.position()))
                .map(player -> createMedal(player, trophy))
                .forEach(result::add));

        return result;
    }

    /**
     * Groups the given list of candidates by their phase IDs in descending order.
     * The result is a map where the keys are phase IDs, and the values are lists of
     * `SeasonGroupPlayer` objects belonging to each phase. The map is sorted in
     * descending order of phase IDs.
     *
     * @param candidates the list of `SeasonGroupPlayer` objects to be grouped
     * @return a map with phase IDs as keys and lists of players as values, sorted
     * in descending order of phase IDs
     */
    public static Map<Integer, List<SeasonGroupPlayer>> getCandidatesGroupedByPhaseDesc(final List<SeasonGroupPlayer> candidates) {
        return candidates.stream()
                .collect(Collectors.groupingBy(
                        item -> item.phase().phaseId(),
                        () -> new TreeMap<Integer, List<SeasonGroupPlayer>>(Comparator.reverseOrder()),
                        Collectors.toList()
                ));
    }

    /**
     * Creates a `GameSaveMedal` object for the given player and trophy.
     *
     * @param player the player who is being awarded the medal
     * @param trophy the trophy associated with the tournament
     * @return a new `GameSaveMedal` object containing the medal details
     */
    private static GameSaveMedal createMedal(final SeasonGroupPlayer player, final Trophy trophy) {
        var now = Timestamp.from(Instant.now());
        return new GameSaveMedal(UUID.randomUUID(),
                player.gameSaveId(),
                player.seasonId(),
                trophy,
                player.gameSavePlayer(),
                player.playerId(),
                player.position(),
                now,
                now
        );
    }

    /**
     * Creates a `GameSaveMedal` object for the given player, trophy, and medal position.
     *
     * @param player   the player who is being awarded the medal
     * @param trophy   the trophy associated with the tournament
     * @param position the position of the player (1 for gold, 2 for silver, 3 for bronze)
     * @return a new `GameSaveMedal` object containing the medal details
     */
    private static GameSaveMedal createMedal(final SeasonGroupPlayer player, final Trophy trophy, final int position) {
        var now = Timestamp.from(Instant.now());
        return new GameSaveMedal(UUID.randomUUID(),
                player.gameSaveId(),
                player.seasonId(),
                trophy,
                player.gameSavePlayer(),
                player.playerId(),
                position,
                now,
                now
        );
    }
}
