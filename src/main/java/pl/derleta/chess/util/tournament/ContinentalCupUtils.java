package pl.derleta.chess.util.tournament;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pl.derleta.chess.domain.model.game.save.GameSavePlayer;
import pl.derleta.chess.domain.model.game.save.GameSaveRankingGlobal;
import pl.derleta.chess.domain.model.season.SeasonGroupPlayer;
import pl.derleta.chess.domain.model.season.SeasonPhaseGroup;
import pl.derleta.chess.domain.model.temp.TempTournamentPhase;
import pl.derleta.chess.util.tournament.record.ContinentalCupPlayersBuildData;

import java.util.*;
import java.util.stream.Collectors;


/**
 * Utility class for managing operations related to the Continental Cup tournament.
 * This class contains constants and methods for handling tournament phases, groups,
 * and player assignments. It is designed to be non-instantiable.
 */
public final class ContinentalCupUtils {

    private ContinentalCupUtils() {
    }

    private static final Logger logger = LoggerFactory.getLogger(ContinentalCupUtils.class);

    public static final List<Integer> GROUP_PHASE_IDS = List.of(1, 2, 3, 4, 5, 6, 7);
    public static final int REGION_CONTINENTAL_CUP_PLAYERS = 32;

    /**
     * Creates a list of {@link SeasonGroupPlayer} objects for tournament phase groups
     * based on the provided global rankings and phase templates. This method assigns
     * players to phase groups according to their regional rankings and associated
     * tournament phases.
     *
     * @param phaseGroups          the list of {@link SeasonPhaseGroup} objects representing
     *                             the tournament's phase groups.
     * @param rankingGlobals       the list of {@link GameSaveRankingGlobal} objects representing
     *                             global ranking entries for players.
     * @param tempTournamentPhases the list of {@link TempTournamentPhase} objects representing
     *                             templates for tournament phases.
     * @return a list of {@link SeasonGroupPlayer} objects distributed across the phase groups
     * based on their rankings.
     */
    public static List<SeasonGroupPlayer> createGroupPlayersBasedOnGlobalRanking(final List<SeasonPhaseGroup> phaseGroups,
                                                                                 final List<GameSaveRankingGlobal> rankingGlobals,
                                                                                 final List<TempTournamentPhase> tempTournamentPhases) {
        List<TempTournamentPhase> tempPhases = findCupGroupPhaseTemplates(tempTournamentPhases);

        List<SeasonPhaseGroup> firstPhaseGroups = phaseGroups.stream()
                .filter(item -> GROUP_PHASE_IDS.contains(
                        item.getPhaseId()
                ))
                .sorted(Comparator.comparingInt(SeasonPhaseGroup::getPhaseId)
                        .thenComparingInt(SeasonPhaseGroup::groupId)
                )
                .toList();

        Map<Integer, List<GameSaveRankingGlobal>> regionRankings = splitToRegionRankings(rankingGlobals);

        checkSizes(regionRankings, firstPhaseGroups, tempPhases);

        return getContinentalCupEntryGroupPlayers(regionRankings, firstPhaseGroups);
    }

    /**
     * Filters the list of tournament phase templates to find those that belong to the Continental Cup
     * and match the predefined group phase IDs.
     *
     * @param tempTournamentPhases the list of {@link TempTournamentPhase} objects representing
     *                             the templates for tournament phases.
     * @return a list of {@link TempTournamentPhase} objects that belong to the Continental Cup
     * and have a phase ID included in the {@code GROUP_PHASE_IDS}.
     */
    static List<TempTournamentPhase> findCupGroupPhaseTemplates(List<TempTournamentPhase> tempTournamentPhases) {
        return tempTournamentPhases.stream()
                .filter(temp -> temp.tournamentId() == TournamentUtils.CONTINENTAL_CUP_ID)
                .filter(temp -> GROUP_PHASE_IDS.contains(temp.phaseId()))
                .toList();
    }

    /**
     * Splits the given list of global rankings into a map, grouping rankings by their corresponding region IDs.
     * The rankings within each region are sorted by their position in ascending order.
     *
     * @param rankingGlobals the list of {@link GameSaveRankingGlobal} objects representing global rankings.
     * @return a map where the key is the region ID (as {@link Integer}), and the value is a list of
     * {@link GameSaveRankingGlobal} objects for that region, sorted by their position.
     */
    public static Map<Integer, List<GameSaveRankingGlobal>> splitToRegionRankings(List<GameSaveRankingGlobal> rankingGlobals) {
        return rankingGlobals.stream()
                .collect(Collectors.groupingBy(
                        GameSaveRankingGlobal::nationalityRegionId,
                        Collectors.collectingAndThen(
                                Collectors.toList(),
                                list -> list.stream()
                                        .sorted(Comparator.comparingInt(GameSaveRankingGlobal::position))
                                        .toList()
                        )
                ));
    }

    /**
     * Validates the sizes of region rankings, first phase groups, and temporary tournament phases.
     * This method ensures that there are enough players in the rankings for each region and that
     * the number of groups in the first phase matches the expected group count for each tournament phase.
     *
     * @param regionRankings   a map where the key is the region ID and the value is a list of
     *                         {@link GameSaveRankingGlobal} objects representing the global rankings
     *                         for that region.
     * @param firstPhaseGroups a list of {@link SeasonPhaseGroup} objects representing the groups
     *                         in the first phase of the tournament.
     * @param tempPhases       a list of {@link TempTournamentPhase} objects representing the
     *                         templates for tournament phases.
     */
    private static void checkSizes(Map<Integer, List<GameSaveRankingGlobal>> regionRankings,
                                   List<SeasonPhaseGroup> firstPhaseGroups,
                                   List<TempTournamentPhase> tempPhases) {
        // Check if each region has enough players in the rankings
        for (var entry : regionRankings.entrySet()) {
            if (entry.getValue().size() < REGION_CONTINENTAL_CUP_PLAYERS) {
                logger.warn("Not enough players in ranking to create region {} Continental Cup. Expected {}, but got {}",
                        entry.getKey(), REGION_CONTINENTAL_CUP_PLAYERS, entry.getValue().size());
            }
        }

        // Check if the number of groups in the first phase matches the expected group count for each tournament phase
        for (TempTournamentPhase tempPhase : tempPhases) {
            if (firstPhaseGroups.size() != tempPhase.groupsCount()) {
                logger.warn("Not enough groups in phase {}. Expected {}, but got {}",
                        tempPhase.phaseId(), tempPhase.groupsCount(), firstPhaseGroups.size());
            }
        }
    }

    /**
     * Retrieves a list of {@link SeasonGroupPlayer} objects for the initial phase groups
     * of a continental cup tournament based on regional global rankings.
     * The method associates players from region rankings with the respective phase groups.
     *
     * @param regionRankings   a map where the key represents the phase ID and the value is a list
     *                         of {@link GameSaveRankingGlobal} objects representing the global rankings
     *                         for each region, sorted by rank
     * @param firstPhaseGroups a list of {@link SeasonPhaseGroup} objects representing the groups
     *                         in the first phase of the tournament
     * @return a list of {@link SeasonGroupPlayer} objects that represent the players
     * distributed across the phase groups based on their rankings
     */
    public static List<SeasonGroupPlayer> getContinentalCupEntryGroupPlayers(Map<Integer, List<GameSaveRankingGlobal>> regionRankings, List<SeasonPhaseGroup> firstPhaseGroups) {
        List<SeasonGroupPlayer> result = new ArrayList<>();
        for (var entry : regionRankings.entrySet()) {
            List<SeasonPhaseGroup> regionPhaseGroups = firstPhaseGroups.stream()
                    .filter(item -> Objects.equals(item.getPhaseId(), entry.getKey()))
                    .toList();
            result.addAll(
                    createFirstPhaseGroupPlayers(regionPhaseGroups, entry.getValue())
            );
        }
        return result;
    }

    /**
     * Creates a list of {@link SeasonGroupPlayer} objects for the first phase of a tournament
     * based on the provided phase groups and global ranking information.
     * This method shuffles the top-ranked players from the given ranking list and assigns them
     * to the provided phase groups.
     *
     * @param phaseGroups             the list of season phase groups representing the tournament's initial phase
     * @param rankingGroupingByRegion the global ranking data grouped by region, sorted by rank
     * @return a list of {@link SeasonGroupPlayer} objects distributed across the phase groups
     */
    public static List<SeasonGroupPlayer> createFirstPhaseGroupPlayers(final List<SeasonPhaseGroup> phaseGroups,
                                                                       final List<GameSaveRankingGlobal> rankingGroupingByRegion) {
        int safeToIndex = Math.min(REGION_CONTINENTAL_CUP_PLAYERS, rankingGroupingByRegion.size());
        List<GameSaveRankingGlobal> shuffled = new ArrayList<>(rankingGroupingByRegion.subList(0, safeToIndex));
        Collections.shuffle(shuffled);

        List<SeasonGroupPlayer> result = new ArrayList<>();

        int counter = 0;
        for (var item : phaseGroups) {
            int size = item.phase().groupsSize();
            for (int idx = 0; idx < size; idx++) {
                SeasonGroupPlayer seasonGroupPlayer = GroupPlayerUtils.createGroupPlayer(item, shuffled.get(counter));
                result.add(seasonGroupPlayer);
                counter++;
                if (counter >= shuffled.size()) {
                    break;
                }
            }
        }
        return result;
    }

    /**
     * Creates a list of {@link SeasonGroupPlayer} objects for the Continental Cup tournament
     * by distributing players into groups based on their regional rankings and previous group data.
     *
     * <p>This method performs the following steps:</p>
     * <ol>
     *     <li>Retrieves players from the previous Continental Cup grouped by their region.</li>
     *     <li>Groups players by their region based on the global rankings.</li>
     *     <li>Updates the grouped players with additional players from the rankings to ensure
     *     the required number of players per region is met.</li>
     *     <li>Distributes the players into the current phase groups of the tournament.</li>
     * </ol>
     *
     * @param playersBuildData an instance of {@link ContinentalCupPlayersBuildData} containing
     *                         the data required to build the players for the Continental Cup,
     *                         including previous group players, global rankings, and current phase groups.
     * @return a list of {@link SeasonGroupPlayer} objects representing the players distributed
     * across the current phase groups of the Continental Cup.
     */
    public static List<SeasonGroupPlayer> createGroupPlayer(final ContinentalCupPlayersBuildData playersBuildData) {
        // Key - Region, List - region players to distribute in groups
        Map<Integer, List<GameSavePlayer>> regionGroupsPlayers = createPreviousGroupPlayers(playersBuildData);
        Map<Integer, List<GameSaveRankingGlobal>> regionRanking = WorldCupUtils.groupPlayersByRegion(playersBuildData.rankingGlobal());
        Map<Integer, List<GameSavePlayer>> groupPlayers = updateEntryWithRankingPlayers(regionGroupsPlayers, regionRanking);
        return getEntryContinentalCupPlayers(playersBuildData.currentPhaseGroups(), groupPlayers);
    }

    /**
     * Creates a map of players from the previous Continental Cup grouped by their region.
     *
     * @param playersBuildData The data structure containing information about players, including
     *                         the previous Continental Cup group players and their associated details.
     * @return A map where the key is the region identifier, and the value is a list of players
     * belonging to that region.
     */
    public static Map<Integer, List<GameSavePlayer>> createPreviousGroupPlayers(final ContinentalCupPlayersBuildData playersBuildData) {
        // Key - Region, List - region players to distribute in groups
        Map<Integer, List<GameSavePlayer>> result = TournamentUtils.initEmptyMap(GROUP_PHASE_IDS.size());
        Set<Long> usedPlayerIds = new HashSet<>();

        playersBuildData.lastContinentalCupGroupPlayers().forEach(item -> {
            final int regionId = item.nationalityRegionId();
            List<GameSavePlayer> regionList = result.get(regionId);
            if (regionList != null && !usedPlayerIds.contains(item.playerLongId())) {
                regionList.add(item.gameSavePlayer());
                usedPlayerIds.add(item.playerLongId());
            }
            usedPlayerIds.add(item.playerLongId());
        });

        return result;
    }

    /**
     * Updates the entries of grouped players with additional players based on regional rankings
     * and ensures the required number of players per region is met.
     *
     * @param previousGroupPlayers the map that contains the existing grouped players
     *                             for each region, where the key represents a region,
     *                             and the value is the list of players within that region
     * @param regionRanking        the map that contains the ranking of players for each region,
     *                             where the key represents the region and the value is the list
     *                             of ranked players in that region
     * @return a map that contains the updated player groups for each region, meeting the
     * desired number of players and incorporating players from the rankings if needed
     */
    public static Map<Integer, List<GameSavePlayer>> updateEntryWithRankingPlayers(Map<Integer, List<GameSavePlayer>> previousGroupPlayers,
                                                                                   Map<Integer, List<GameSaveRankingGlobal>> regionRanking) {
        Set<Long> alreadyChosenIds = TournamentUtils.getUniquePlayerIds(previousGroupPlayers);
        Map<Integer, List<GameSavePlayer>> result = TournamentUtils.initEmptyMap(previousGroupPlayers.size());

        for (var entry : previousGroupPlayers.entrySet()) {
            result.put(entry.getKey(), new ArrayList<>(entry.getValue()));
            int missing = REGION_CONTINENTAL_CUP_PLAYERS - entry.getValue().size();
            if (missing > 0) {
                List<GameSaveRankingGlobal> rankingList = regionRanking.get(entry.getKey());
                if (rankingList == null) continue;
                var candidates = new ArrayList<>(regionRanking.get(entry.getKey()).stream()
                        .sorted(Comparator.comparingInt(GameSaveRankingGlobal::position))
                        .filter(rg -> !alreadyChosenIds.contains(rg.gameSavePlayerLongId()))
                        .filter(rg -> alreadyChosenIds.add(rg.gameSavePlayerLongId()))
                        .limit(missing)
                        .map(GameSaveRankingGlobal::gameSavePlayer)
                        .toList());
                Iterator<GameSavePlayer> candidateIterator = candidates.iterator();
                while (entry.getValue().size() < REGION_CONTINENTAL_CUP_PLAYERS && candidateIterator.hasNext()) {
                    result.get(entry.getKey()).add(candidateIterator.next());
                }
            }
        }
        // shuffle players in each region
        for (var entry : result.entrySet()) Collections.shuffle(entry.getValue());
        return result;
    }

    /**
     * Collects and shuffles a list of players extracted from the given last cup group players,
     * ensuring that players whose IDs are already used are excluded and updates the set of used IDs.
     * The method filters out duplicate players based on their IDs and shuffles the resulting list.
     *
     * @param lastCupGroupPlayers the list of {@link SeasonGroupPlayer} objects representing the players
     *                            from the last cup group, from which {@link GameSavePlayer} objects will be extracted.
     * @param usedPlayerIds       the set of player IDs that have already been used; this method updates the set
     *                            by adding the IDs of the players included in the result.
     * @return a shuffled list of {@link GameSavePlayer} objects that have not been used previously,
     * extracted from the given list of {@link SeasonGroupPlayer} objects.
     */
    public static List<GameSavePlayer> collectAndShuffleCupPlayersWithUpdateUsedIds(List<SeasonGroupPlayer> lastCupGroupPlayers, Set<Long> usedPlayerIds) {
        List<GameSavePlayer> result = new ArrayList<>(lastCupGroupPlayers
                .stream()
                .map(SeasonGroupPlayer::gameSavePlayer)
                .filter(player -> !usedPlayerIds.contains(player.playerId()))
                .filter(player -> usedPlayerIds.add(player.playerId())) // Avoid duplicates
                .toList());
        Collections.shuffle(result);
        return result;
    }

    /**
     * Distributes a list of players evenly into a specified number of groups. The method iterates
     * over the list of players and assigns each player to a group based on their index in the list.
     *
     * @param result  a map where the key represents the group index (as {@link Integer}) and the value is
     *                a list of {@link GameSavePlayer} representing the players assigned to that group
     * @param players the list of {@link GameSavePlayer} objects representing the players to be distributed
     * @param groups  the number of groups to which the players are distributed; must be greater than 0
     */
    public static void distributeCupPlayersToGroups(Map<Integer, List<GameSavePlayer>> result, List<GameSavePlayer> players, final int groups) {
        if (groups <= 0) {
            return;
        }
        for (int i = 0; i < players.size(); i++) {
            int groupIdx = i % groups; // Distribute evenly across groups
            result.putIfAbsent(groupIdx, new ArrayList<>());
            result.get(groupIdx).add(players.get(i));
        }
    }

    /**
     * Retrieves a list of {@link SeasonGroupPlayer} objects representing players
     * allocated to the continental cup tournament phase groups. The method filters
     * the given season phase groups to match the continental cup identification and
     * specified group phases, then assigns players to the corresponding phase groups.
     *
     * @param seasonPhaseGroups the list of {@link SeasonPhaseGroup} objects representing
     *                          all the phase groups of a tournament season, from which
     *                          the continental cup groups will be filtered.
     * @param groupPlayers      a map where the key is the phase ID and the value is a list
     *                          of {@link GameSavePlayer} objects representing players
     *                          associated with each phase.
     * @return a list of {@link SeasonGroupPlayer} objects representing players allocated
     * to the continental cup tournament groups.
     */
    public static List<SeasonGroupPlayer> getEntryContinentalCupPlayers(List<SeasonPhaseGroup> seasonPhaseGroups, Map<Integer, List<GameSavePlayer>> groupPlayers) {
        List<SeasonPhaseGroup> filteredGroups = seasonPhaseGroups.stream()
                .filter(item -> item.getTournamentIntId() == TournamentUtils.CONTINENTAL_CUP_ID)
                .filter(item -> GROUP_PHASE_IDS.contains(item.getPhaseId()))
                .toList();

        Map<Integer, List<SeasonPhaseGroup>> groupsByPhaseId = filteredGroups.stream()
                .collect(Collectors.groupingBy(SeasonPhaseGroup::getPhaseId));

        List<SeasonGroupPlayer> result = new ArrayList<>();

        for (var phase : groupsByPhaseId.entrySet()) {
            List<GameSavePlayer> players = groupPlayers.getOrDefault(phase.getKey(), Collections.emptyList());
            result.addAll(
                    createRegionPlayers(phase.getValue(), players)
            );
        }
        return result;
    }

    /**
     * Creates a collection of {@link SeasonGroupPlayer} objects for tournament phase groups
     * by assigning players from the provided list to the phases' groups. The method iterates
     * over the phase groups and assigns players based on the group size and their ranking data.
     *
     * @param phases  the list of {@link SeasonPhaseGroup} objects representing the tournament's phases
     *                and their respective groups.
     * @param players the list of {@link GameSavePlayer} objects representing players to be assigned
     *                to the tournament phases.
     * @return a collection of {@link SeasonGroupPlayer} objects representing the players allocated
     * to the phase groups.
     */
    public static Collection<SeasonGroupPlayer> createRegionPlayers(List<SeasonPhaseGroup> phases, List<GameSavePlayer> players) {
        List<SeasonGroupPlayer> result = new ArrayList<>();
        Iterator<GameSavePlayer> playerIterator = players.iterator();
        for (var phase : phases) {
            int size = phase.phase().groupsSize();
            List<GameSavePlayer> phasePlayers = new ArrayList<>();
            while (phasePlayers.size() < size && playerIterator.hasNext()) {
                phasePlayers.add(playerIterator.next());
            }

            for (var item : phasePlayers) {
                result.add(
                        GroupPlayerUtils.createGroupPlayerFromGameSavePlayer(phase, item)
                );
            }

        }
        return result;
    }

}
