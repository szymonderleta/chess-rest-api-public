package pl.derleta.chess.util.tournament;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pl.derleta.chess.domain.model.game.save.GameSave;
import pl.derleta.chess.domain.model.game.save.GameSavePlayer;
import pl.derleta.chess.domain.model.reference.nationality.Region;
import pl.derleta.chess.domain.model.season.SeasonGroupPlayer;
import pl.derleta.chess.domain.model.season.SeasonPhaseGroup;
import pl.derleta.chess.domain.model.season.SeasonTournament;
import pl.derleta.chess.domain.model.season.SeasonTournamentPhase;
import pl.derleta.chess.domain.model.temp.TempTournamentPhase;
import pl.derleta.chess.domain.model.view.VNationalityCount;
import pl.derleta.chess.util.StatusUtils;

import java.sql.Timestamp;
import java.time.Month;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;


/**
 * Utility class containing helper methods related to tournament setup,
 * grouping, status transitions, and other tournament\-level operations.
 * <p>
 * This class is stateless and not intended to be instantiated.
 * All functionality is exposed via static methods.
 * </p>
 */
public final class TournamentUtils {

    private TournamentUtils() {
    }

    private static final Logger logger = LoggerFactory.getLogger(TournamentUtils.class);

    public static final int REGION_ID_MULTIPLIER = 1000;
    public static final int DEFAULT_GROUP_PAIR = 1;
    public static final int TOP_SEASON_PLAYERS_FOR_WINNING_CHALLENGE = 512;
    public static final int TOP_SEASON_PLAYERS_FOR_FOURTH_CHALLENGE = 256;
    public static final int CUP_OF_NATIONS_PLAYERS = 64;
    public static final List<Integer> WORLD_CUP_PROMOTION_PHASE_IDS = List.of(4);
    public static final List<Integer> CONTINENTAL_CUP_PROMOTION_PHASE_IDS = List.of(41, 42, 43, 44, 45, 46, 47);

    public static final List<Integer> TOURNAMENTS_PROMOTED_TO_MASTERS = List.of(1, 2, 3, 4, 9, 10, 11);


    public static final int DEFAULT_SWISS_GROUP_ROUNDS = 10;
    public static final int MINIMUM_PLAYERS_COUNT_FOR_SWISS_NATIONAL_GROUP = 11;
    public static final int MINIMUM_COMPLETED_SEASONS_FOR_CUP_TOURNAMENTS = 2;
    public static final int DEFAULT_PLAYERS_PROMOTED_IN_SWISS_GROUP = 4;

    private static final String[] REGION_NAMES = {"Unknown", "Africa", "North America", "South America", "Antarctica", "Asia", "Australia", "Europe"};

    public static final int LEAGUE_ID = 1;
    public static final int DERBY_ID = 2;
    public static final int WORLD_CUP_ID = 3;
    public static final int CONTINENTAL_CUP_ID = 4;
    public static final int SWISS_NATIONAL_ID = 5;
    public static final int SWISS_CONTINENTAL_ID = 6;
    public static final int SWISS_WORLD_ID = 7;
    public static final int SWISS_RANDOM_ID = 8;
    public static final int CUP_OF_NATIONS_ID = 9;
    public static final int WINNING_CHALLENGE_ID = 10;
    public static final int FOURTH_CHALLENGE_ID = 11;
    public static final int MASTERS_ID = 12;

    public static final List<Integer> SWISS_TOURNAMENT_TYPE_IDS = List.of(SWISS_NATIONAL_ID, SWISS_CONTINENTAL_ID, SWISS_WORLD_ID, SWISS_RANDOM_ID);
    public static final List<Integer> PROGRESSIVE_TOURNAMENT_TYPE_IDS = List.of(CUP_OF_NATIONS_ID);
    public static final List<Integer> KNOCKOUT_TOURNAMENT_TYPE_IDS = List.of(DERBY_ID, WINNING_CHALLENGE_ID);
    public static final List<Integer> CHALLENGE_TOURNAMENT_TYPE_IDS = List.of(WINNING_CHALLENGE_ID, FOURTH_CHALLENGE_ID);
    public static final List<Integer> CUP_TOURNAMENT_TYPE_IDS = List.of(WORLD_CUP_ID, CONTINENTAL_CUP_ID);

    public static final Map<Month, List<Integer>> MONTHS_TO_TOURNAMENTS_STARTS = Map.ofEntries(
            Map.entry(Month.JANUARY, List.of(LEAGUE_ID, SWISS_NATIONAL_ID)),
            Map.entry(Month.FEBRUARY, List.of(WINNING_CHALLENGE_ID, FOURTH_CHALLENGE_ID)),
            Map.entry(Month.MARCH, List.of(SWISS_CONTINENTAL_ID)),
            Map.entry(Month.MAY, List.of(SWISS_RANDOM_ID)),
            Map.entry(Month.JUNE, List.of(WORLD_CUP_ID, CONTINENTAL_CUP_ID)),
            Map.entry(Month.JULY, List.of(SWISS_WORLD_ID)),
            Map.entry(Month.AUGUST, List.of(CUP_OF_NATIONS_ID)),
            Map.entry(Month.SEPTEMBER, List.of(DERBY_ID)),
            Map.entry(Month.DECEMBER, List.of(MASTERS_ID))
    );
    private static final String GROUP_NAME_PREFIX_DEFAULT = "Group";
    private static final String GROUP_NAME_PREFIX_KNOCKOUT = "Group";
    private static final String GROUP_NAME_PREFIX_INSUFFICIENT = "Insufficient";

    /**
     * Marks the tournaments as started for the current game month.
     *
     * @param seasonTournaments a list of season tournaments to process
     * @return a list of tournaments updated as started for the current game month
     */
    public static List<SeasonTournament> markTournamentsAsStartedForMonth(List<SeasonTournament> seasonTournaments) {
        if (seasonTournaments.isEmpty()) return seasonTournaments;
        GameSave gameSave = seasonTournaments.stream().findFirst().get().gameSave();
        return markTournamentsAsStartedForMonth(seasonTournaments, gameSave.currentGameMonth());
    }

    /**
     * Updates the provided list of season tournaments by marking the tournaments
     * associated with the specified month as started, based on predefined mappings.
     *
     * @param seasonTournaments the list of season tournaments to be updated
     * @param integer           the integer value representing the month (1 for January to 12 for December)
     * @return a new list of season tournaments with the relevant tournaments marked as started
     */
    static List<SeasonTournament> markTournamentsAsStartedForMonth(List<SeasonTournament> seasonTournaments, Integer integer) {
        List<Integer> tournamentsStarts = MONTHS_TO_TOURNAMENTS_STARTS.get(Month.of(integer));
        if (tournamentsStarts == null) return seasonTournaments;

        return seasonTournaments.stream()
                .map(st -> tournamentsStarts.contains(st.tournament().id())
                        ? setTournamentStarted(st)
                        : st)
                .toList();
    }

    /**
     * Updates the given SeasonTournament object to mark it as started by setting its status to "IN_PROGRESS_STATUS"
     * and updating the timestamp indicating when the tournament was started.
     *
     * @param seasonTournament the SeasonTournament object to be updated
     * @return a new SeasonTournament instance with the updated status and timestamp
     */
    static SeasonTournament setTournamentStarted(SeasonTournament seasonTournament) {
        return new SeasonTournament(
                seasonTournament.id(),
                seasonTournament.name(),
                seasonTournament.gameSave(),
                seasonTournament.season(),
                seasonTournament.tournament(),
                StatusUtils.IN_PROGRESS_STATUS,
                seasonTournament.createdAt(),
                new Timestamp(System.currentTimeMillis())
        );
    }

    /**
     * Builds a list of {@code SeasonTournamentPhase} objects by combining information from a list of
     * {@code SeasonTournament} records and a list of {@code TempTournamentPhase} records. Each tournament's template
     * phases are used to generate corresponding season tournament phases.
     *
     * @param seasonTournaments        the list of {@code SeasonTournament} objects representing the current season's tournaments
     * @param templateTournamentPhases the list of {@code TempTournamentPhase} objects acting as templates for the tournament phases
     * @return a list of {@code SeasonTournamentPhase} objects created by combining the provided tournaments and their template phases;
     * returns an empty list if either input list is empty
     */
    public static List<SeasonTournamentPhase> buildSeasonTournamentPhases(List<SeasonTournament> seasonTournaments,
                                                                          List<TempTournamentPhase> templateTournamentPhases) {
        if (seasonTournaments.isEmpty()) return List.of();
        if (templateTournamentPhases.isEmpty()) return List.of();

        Map<Integer, List<TempTournamentPhase>> tempPhasesGroupedByTournamentId = templateTournamentPhases.stream()
                .collect(Collectors.groupingBy(TempTournamentPhase::tournamentId));
        List<SeasonTournamentPhase> result = new ArrayList<>();

        for (var item : seasonTournaments) {
            int tournamentId = item.tournament().id();
            result.addAll(
                    buildPhasesForTournament(item, tempPhasesGroupedByTournamentId.get(tournamentId))
            );
        }
        return result;
    }

    /**
     * Builds the phases for a given tournament based on the provided template tournament phases.
     *
     * @param seasonTournament         the season tournament for which phases are to be created
     * @param templateTournamentPhases the list of template tournament phases used to generate the season tournament phases
     * @return a collection of season tournament phases built from the template tournament phases
     */
    private static Collection<SeasonTournamentPhase> buildPhasesForTournament(SeasonTournament seasonTournament, List<TempTournamentPhase> templateTournamentPhases) {
        if (templateTournamentPhases == null) return List.of();
        List<SeasonTournamentPhase> result = new ArrayList<>();
        Timestamp now = new Timestamp(System.currentTimeMillis());
        for (var item : templateTournamentPhases) {
            SeasonTournamentPhase seasonTournamentPhase = new SeasonTournamentPhase(
                    UUID.randomUUID(),
                    item.name(),
                    seasonTournament.gameSave(),
                    seasonTournament.season(),
                    seasonTournament,
                    item.phaseId(),
                    StatusUtils.NOT_STARTED,
                    item.groupsCount(),
                    item.groupSize(),
                    item.phaseType(),
                    now,
                    now
            );
            result.add(seasonTournamentPhase);
        }
        return result;
    }

    /**
     * Builds a list of season phase groups based on the provided tournament phases
     * and nationality counts. The method handles different tournament types and
     * assigns players to groups based on specific criteria, such as national or
     * regional divisions.
     *
     * @param phases            the list of tournament phases to process
     * @param nationalityCounts the list of nationality counts associated with players
     * @return a list of {@code SeasonPhaseGroup} objects representing the groups
     * assigned to each tournament phase
     */
    public static List<SeasonPhaseGroup> buildSeasonPhaseGroups(List<SeasonTournamentPhase> phases, List<VNationalityCount> nationalityCounts) {
        List<SeasonPhaseGroup> result = new ArrayList<>();
        for (var phase : phases) {
            switch (phase.getIntTournamentId()) {
                case DERBY_ID, WINNING_CHALLENGE_ID -> result.addAll(
                        buildSeasonPhaseGroupForSwissNational(phase, nationalityCounts)
                );
                // Each tournament group represents players assigned to a specific continent (region).
                // Groups are created separately for each region, and their names reflect the continent they represent.
                case SWISS_CONTINENTAL_ID -> result.addAll(
                        buildSeasonPhaseGroupsGeneric(phase, TournamentUtils::groupRegion)
                );
                default -> result.addAll(
                        buildSeasonPhaseGroupsGeneric(phase, TournamentUtils::groupLetter)
                );
            }
        }
        return result;
    }

    /**
     * Builds season phase groups for the Swiss National tournament phase based on player nationality data.
     * Nationalities with sufficient players will have their own group, while those with insufficient players
     * will be grouped by their respective regions. Groups are marked inactive if the total player count for
     * a region is below the required threshold.
     *
     * @param phase             the tournament phase for which groups are to be constructed
     * @param nationalityCounts the list of player nationality counts containing information on nationalities and player numbers
     * @return a collection of {@code SeasonPhaseGroup} objects representing the constructed groups for the tournament phase
     */
    private static Collection<SeasonPhaseGroup> buildSeasonPhaseGroupForSwissNational(SeasonTournamentPhase phase, List<VNationalityCount> nationalityCounts) {
        List<SeasonPhaseGroup> result = new ArrayList<>();

        // grouping nationalities by minimum players group requirement
        Map<Boolean, List<VNationalityCount>> partitioned = nationalityCounts.stream()
                .collect(Collectors.partitioningBy(
                        nc -> nc.counts() >= MINIMUM_PLAYERS_COUNT_FOR_SWISS_NATIONAL_GROUP));

        List<VNationalityCount> sufficientNationalities = partitioned.get(true);
        List<VNationalityCount> insufficientNationalities = partitioned.get(false);

        sufficientNationalities.forEach(nc -> {
            String name = String.format("%s %s", getGroupNamePrefix(phase), nc.nationality().name());
            result.add(createSeasonPhaseGroup(phase, nc.nationalityId(), name));
        });

        Map<Region, Long> insufficientByRegion = insufficientNationalities.stream()
                .collect(Collectors.groupingBy(
                        nc -> nc.nationality().region(),
                        Collectors.summingLong(VNationalityCount::counts)));

        insufficientByRegion.forEach((region, totalCount) -> {
            if (totalCount < MINIMUM_PLAYERS_COUNT_FOR_SWISS_NATIONAL_GROUP) {
                logger.warn("Creating inactive group for region {} - insufficient players: {} (required: {})",
                        region.name(), totalCount, MINIMUM_PLAYERS_COUNT_FOR_SWISS_NATIONAL_GROUP);
                String name = String.format("%s %s", GROUP_NAME_PREFIX_INSUFFICIENT, region.name());
                result.add(createInsufficientPlayersSeasonPhaseGroup(phase, region.id() * REGION_ID_MULTIPLIER, name));
            } else {
                String name = String.format("%s %s", getGroupNamePrefix(phase), region.name());
                result.add(createSeasonPhaseGroup(phase, region.id() * REGION_ID_MULTIPLIER, name));
            }
        });

        return result;
    }

    /**
     * Builds a collection of season phase groups based on the specified tournament phase and a group name function.
     *
     * @param phase             the season tournament phase for which to build the groups
     * @param groupNameFunction a function that generates group names based on their group ID
     * @return a collection of season phase groups created based on the given tournament phase and group name function
     */
    private static Collection<SeasonPhaseGroup> buildSeasonPhaseGroupsGeneric(SeasonTournamentPhase phase,
                                                                              Function<Integer, String> groupNameFunction) {
        if (phase.groupsCount() == null || phase.groupsCount() <= 0) {
            return List.of();
        }
        String groupNamePrefix = getGroupNamePrefix(phase);
        return java.util.stream.IntStream.rangeClosed(1, phase.groupsCount())
                .mapToObj(groupId -> {
                    String name = String.format("%s %s", groupNamePrefix, groupNameFunction.apply(groupId));
                    return createSeasonPhaseGroup(phase, groupId, name);
                })
                .toList();
    }

    /**
     * Creates a SeasonPhaseGroup object representing a phase group with an insufficient players' status.
     *
     * @param phase     The season tournament phase associated with the group.
     * @param groupId   The unique identifier for the group within the phase.
     * @param groupName The name of the group.
     * @return A new instance of SeasonPhaseGroup with an "insufficient players" status.
     */
    private static SeasonPhaseGroup createInsufficientPlayersSeasonPhaseGroup(SeasonTournamentPhase phase, int groupId, String groupName) {
        UUID id = UUID.randomUUID();
        Timestamp now = new Timestamp(System.currentTimeMillis());
        return new SeasonPhaseGroup(
                id,
                groupName,
                phase,
                groupId,
                StatusUtils.INSUFFICIENT_PLAYERS,
                now,
                now
        );
    }

    /**
     * Creates a new instance of SeasonPhaseGroup with the specified phase, group ID, and group name.
     *
     * @param phase     the season tournament phase associated with the group
     * @param groupId   the unique identifier for the group within the phase
     * @param groupName the name of the group
     * @return a new SeasonPhaseGroup object initialized with the provided parameters and default values for status and timestamps
     */
    private static SeasonPhaseGroup createSeasonPhaseGroup(SeasonTournamentPhase phase, int groupId, String groupName) {
        UUID id = UUID.randomUUID();
        Timestamp now = new Timestamp(System.currentTimeMillis());
        return new SeasonPhaseGroup(
                id,
                groupName,
                phase,
                groupId,
                StatusUtils.NOT_STARTED,
                now,
                now
        );
    }

    /**
     * Determines and returns the prefix for a group name based on the given tournament phase.
     *
     * @param phase the SeasonTournamentPhase object containing details of the current tournament phase
     * @return the appropriate group name prefix based on the tournament ID and phase details
     */
    private static String getGroupNamePrefix(SeasonTournamentPhase phase) {
        return switch (phase.getIntTournamentId()) {
            case DERBY_ID, WINNING_CHALLENGE_ID -> GROUP_NAME_PREFIX_KNOCKOUT;
            case WORLD_CUP_ID, CONTINENTAL_CUP_ID -> {
                if (phase.phaseId() > 1) {
                    yield GROUP_NAME_PREFIX_KNOCKOUT;
                } else {
                    yield GROUP_NAME_PREFIX_DEFAULT;
                }
            }
            default -> GROUP_NAME_PREFIX_DEFAULT;
        };
    }

    /**
     * Converts an integer to its corresponding alphabetical representation in group format.
     * For example, 1 maps to "A", 2 to "B", ..., 27 to "AA", and so on.
     *
     * @param i the index to be converted; must be greater than zero
     * @return a string representing the group letter corresponding to the given index
     * @throws IllegalArgumentException if the provided index is less than 1
     */
    public static String groupLetter(int i) {
        if (i < 1) {
            throw new IllegalArgumentException("Index must be greater than zero");
        }
        StringBuilder sb = new StringBuilder();
        int n = i;
        while (n > 0) {
            n--; // decrement, because A=1, not A=0
            sb.insert(0, (char) ('A' + (n % 26)));
            n /= 26;
        }
        return sb.toString();
    }

    /**
     * Returns the name of the region corresponding to the given region ID.
     * If the provided region ID exceeds the length of the {@code REGION_NAMES} array,
     * the name of the default region is returned.
     *
     * @param regionId the ID of the region for which the name is to be retrieved
     * @return the name of the region associated with the given region ID, or the default region name if the ID is out of bounds
     */
    public static String groupRegion(int regionId) {
        if (regionId > REGION_NAMES.length) {
            return REGION_NAMES[0];
        }
        return REGION_NAMES[regionId];
    }

    /**
     * Filters a list of {@code SeasonGroupPlayer} objects by the specified tournament ID and groups
     * them by their associated phase ID.
     *
     * @param leagueGroupPlayers the list of {@code SeasonGroupPlayer} objects to be filtered and grouped
     * @param tournamentId       the ID of the tournament to filter the players by
     * @return a {@code Map<Integer, List<SeasonGroupPlayer>>} where keys are the phase IDs, and values
     * are lists of {@code SeasonGroupPlayer} objects that belong to the specified tournament and phase
     */
    public static Map<Integer, List<SeasonGroupPlayer>> filterByTournamentAndGroupPlayersByPhaseId(
            final List<SeasonGroupPlayer> leagueGroupPlayers,
            final int tournamentId) {
        return leagueGroupPlayers.stream()
                .filter(g -> g.phase().getIntTournamentId() == tournamentId)
                .collect(Collectors.groupingBy(SeasonGroupPlayer::phaseId));
    }

    /**
     * Groups a list of {@code TempTournamentPhase} objects by their associated phase ID.
     * The resulting map uses the phase ID as keys and the corresponding {@code TempTournamentPhase} objects as values.
     *
     * @param tempTournamentPhases the list of {@code TempTournamentPhase} objects to be grouped by phase ID
     * @return a {@code Map<Integer, TempTournamentPhase>} where keys are the phase IDs, and values are
     * the corresponding {@code TempTournamentPhase} objects with those phase IDs
     */
    public static Map<Integer, TempTournamentPhase> groupTemplatePhasesByPhaseId(final List<TempTournamentPhase> tempTournamentPhases) {
        return tempTournamentPhases.stream()
                .collect(Collectors.toMap(
                        TempTournamentPhase::phaseId,
                        g -> g
                ));
    }

    /**
     * Groups a list of {@code SeasonPhaseGroup} objects by their associated phase ID.
     * The resulting map uses the phase ID as keys and the corresponding lists of
     * {@code SeasonPhaseGroup} objects as values.
     *
     * @param phaseGroups the list of {@code SeasonPhaseGroup} objects to be grouped by phase ID
     * @return a {@code Map<Integer, List<SeasonPhaseGroup>>} where keys are the phase IDs, and values
     * are lists of {@code SeasonPhaseGroup} objects sharing the same phase ID
     */
    public static Map<Integer, List<SeasonPhaseGroup>> groupPhaseGroupsById(final List<SeasonPhaseGroup> phaseGroups) {
        return new TreeMap<>(
                phaseGroups.stream()
                        .collect(Collectors.groupingBy(SeasonPhaseGroup::getPhaseId))
        );
    }

    /**
     * Initializes an empty map with keys ranging from 0 to the specified size (exclusive).
     * Each key is associated with an empty list of {@code GameSavePlayer}.
     *
     * @param size the number of keys to initialize in the map; keys will range from 0 to (size-1)
     * @return a {@code Map<Integer, List<GameSavePlayer>>} where each key is associated with an empty list
     */
    public static Map<Integer, List<GameSavePlayer>> initEmptyMap(int size) {
        Map<Integer, List<GameSavePlayer>> result = new HashMap<>();
        // Initialize empty lists for each group
        for (int i = 0; i < size; i++) {
            result.put(i, new ArrayList<>());
        }
        return result;
    }

    /**
     * Initializes an empty map with the provided keys.
     * Each key from the input set is mapped to an empty list.
     *
     * @param keys a set of integers representing the keys to initialize the map with
     * @return a {@code Map<Integer, List<GameSavePlayer>>} where each key is associated with an empty list
     */
    public static Map<Integer, List<GameSavePlayer>> initEmptyMap(Set<Integer> keys) {
        return keys.stream()
                .collect(Collectors.toMap(Function.identity(), _ -> new ArrayList<>()));
    }

    /**
     * Retrieves a set of unique player IDs from the provided map of group players.
     * Iterates through each group and its associated players to collect distinct player IDs.
     *
     * @param groupPlayers a map where the key represents a group identifier and the value is a list of {@code GameSavePlayer} objects
     *                     associated with that group
     * @return a {@code Set<Long>} containing all unique player IDs found in the provided groups
     */
    public static Set<Long> getUniquePlayerIds(Map<Integer, List<GameSavePlayer>> groupPlayers) {
        return groupPlayers.values().stream()
                .flatMap(List::stream)
                .map(GameSavePlayer::playerId)
                .collect(Collectors.toSet());
    }

    /**
     * Filters a list of {@code SeasonTournament} objects, identifies those with a status of "NOT_STARTED",
     * and updates their status to "IN_PROGRESS".
     *
     * @param tournaments a list of {@code SeasonTournament} objects representing the tournaments to be evaluated and updated
     * @return a list of {@code SeasonTournament} objects with updated statuses where applicable
     */
    public static List<SeasonTournament> setInProgressSeasonTournaments(List<SeasonTournament> tournaments) {
        return tournaments.stream()
                .filter(t -> t.status().equals(StatusUtils.NOT_STARTED))
                .map(SeasonTournament::withInProgressStatus)
                .toList();
    }

    /**
     * Sets the status of {@code SeasonTournamentPhase} objects from the provided list
     * to in-progress if they currently have a status of "NOT_STARTED".
     *
     * @param phases the list of {@code SeasonTournamentPhase} objects to be evaluated and updated
     * @return a list of {@code SeasonTournamentPhase} objects with updated statuses if applicable
     */
    public static List<SeasonTournamentPhase> setInProgressSeasonTournamentPhases(List<SeasonTournamentPhase> phases) {
        return phases.stream()
                .filter(item -> item.status().equals(StatusUtils.NOT_STARTED))
                .map(SeasonTournamentPhase::withInProgressStatus)
                .toList();
    }

    /**
     * Updates the given list of season phase groups by setting the status of groups
     * that have a "NOT_STARTED" status to "IN_PROGRESS".
     *
     * @param groups the list of season phase groups to process
     * @return a new list of season phase groups with the updated status for applicable groups
     */
    public static List<SeasonPhaseGroup> setInProgressSeasonPhaseGroups(List<SeasonPhaseGroup> groups) {
        return groups.stream()
                .filter(t -> t.status().equals(StatusUtils.NOT_STARTED))
                .map(SeasonPhaseGroup::withInProgressStatus)
                .toList();
    }

    /**
     * Closes a season tournament phase by updating its status to "FINISHED".
     *
     * @param seasonTournamentPhase the {@code SeasonTournamentPhase} to be closed
     * @return a new {@code SeasonTournamentPhase} instance with the status set to "FINISHED"
     */
    public static SeasonTournamentPhase closeSeasonTournamentPhase(SeasonTournamentPhase seasonTournamentPhase) {
        return seasonTournamentPhase.withFinishedStatus();
    }

    /**
     * Closes a list of season phase groups by updating the status of groups
     * currently in "IN_PROGRESS" to "FINISHED".
     *
     * @param seasonPhaseGroups the list of {@code SeasonPhaseGroup} objects to be closed
     * @return a new list of {@code SeasonPhaseGroup} objects with the status set to "FINISHED"
     * for groups that were previously in "IN_PROGRESS"
     */
    public static List<SeasonPhaseGroup> closePhaseGroups(List<SeasonPhaseGroup> seasonPhaseGroups) {
        return seasonPhaseGroups.stream()
                .filter(g -> g.status().equals(StatusUtils.IN_PROGRESS_STATUS))
                .map(SeasonPhaseGroup::withFinishedStatus)
                .toList();
    }

}
