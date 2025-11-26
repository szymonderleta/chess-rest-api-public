package pl.derleta.chess.util.tournament;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pl.derleta.chess.domain.model.game.save.GameSaveRankingGlobal;
import pl.derleta.chess.domain.model.season.SeasonGroupPlayer;
import pl.derleta.chess.domain.model.season.SeasonPhaseGroup;
import pl.derleta.chess.domain.model.temp.TempTournamentPhase;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;


/**
 * Utility class providing helper methods related to league tournaments.
 * <p>
 * All methods are static, and the class is not intended to be instantiated.
 * </p>
 */
public final class LeagueUtils {

    private LeagueUtils() {
    }

    private static final Logger logger = LoggerFactory.getLogger(LeagueUtils.class);

    private static final int PROMOTION_OFFSET = -1;
    private static final int DEGRADATION_OFFSET = 1;

    /**
     * Used to store sorted players into promotion, no change, and degradation groups.
     *
     * @param promotionPlayers   players to promote to higher league
     * @param noChangePlayers
     * @param degradationPlayers
     */
    protected record PromotionPlayerData(
            Map<Integer, List<SeasonGroupPlayer>> promotionPlayers,  // store players to promote to higher league
            Map<Integer, List<SeasonGroupPlayer>> noChangePlayers,  // store players to keep as they are
            Map<Integer, List<SeasonGroupPlayer>> degradationPlayers // store players to degrade to the lower league
    ) {
    }

    /**
     * Creates a list of players for each league group based on previous league results
     *
     * @param phaseGroups          Phase groups instance of SeasonPhaseGroups stores base information to build entities
     * @param leagueGroupPlayers   List of SeasonGroupPlayer entities stores previous league results
     * @param tempTournamentPhases Template data of tournament phases like promotion or degradation position, group size, etc.
     * @return generated a list of SeasonGroupPlayer entities for league groups
     */
    public static Collection<SeasonGroupPlayer> buildLeagueGroupPlayers(final List<SeasonPhaseGroup> phaseGroups,
                                                                        final List<SeasonGroupPlayer> leagueGroupPlayers,
                                                                        final List<TempTournamentPhase> tempTournamentPhases) {
        // grouping previous league data by tournament phase
        Map<Integer, List<SeasonGroupPlayer>> previousGroupsByPhaseId =
                TournamentUtils.filterByTournamentAndGroupPlayersByPhaseId(leagueGroupPlayers, TournamentUtils.LEAGUE_ID);

        // grouping temp data by tournament phase
        Map<Integer, TempTournamentPhase> tempGroupsByPhaseId = TournamentUtils.groupTemplatePhasesByPhaseId(tempTournamentPhases);

        // grouping phase groups by tournament phase, TreeMap to preserve order
        Map<Integer, List<SeasonPhaseGroup>> phasesGroupedById = TournamentUtils.groupPhaseGroupsById(phaseGroups);

        // sort by promoted, no change and degraded players, then add to the corresponding group
        PromotionPlayerData promotions = sortPlayersByPromotionStatus(previousGroupsByPhaseId, tempGroupsByPhaseId);

        // generate group players
        return generateLeagueDivisionGroupPlayers(phasesGroupedById, promotions);
    }

    /**
     * Sorts players by their promotion status based on their positions in the previous groups
     * and the promotion/degradation criteria defined in the temporary tournament phases.
     * <p>
     * The method categorizes players into three groups:
     * 1. Players who are promoted to a higher league.
     * 2. Players who remain in the same league.
     * 3. Players who are degraded to a lower league.
     *
     * @param previousGroupsByPhaseId a map where the key is the phase ID and the value is
     *                                the list of players (SeasonGroupPlayer) in that phase from previous results.
     * @param tempGroupsByPhaseId     a map where the key is the phase ID and the value is the temporary
     *                                tournament phase (TempTournamentPhase) containing promotion and
     *                                degradation positions, among other data.
     * @return an instance of PromotionPlayerData containing categorized players into promotion, no change, and degradation groups.
     */
    static PromotionPlayerData sortPlayersByPromotionStatus(
            Map<Integer, List<SeasonGroupPlayer>> previousGroupsByPhaseId,
            Map<Integer, TempTournamentPhase> tempGroupsByPhaseId
    ) {
        PromotionPlayerData promotions = new PromotionPlayerData(new HashMap<>(), new HashMap<>(), new HashMap<>());

        for (var phaseData : previousGroupsByPhaseId.entrySet()) {
            int phaseId = phaseData.getKey();
            TempTournamentPhase tempTournamentPhase = tempGroupsByPhaseId.get(phaseId);
            if (tempTournamentPhase == null) {
                logger.error("Missing template data for League phaseId: {}", phaseId);
                continue;
            }
            for (var item : phaseData.getValue()) {
                if (item.position() >= tempTournamentPhase.degradationPosition()) {
                    promotions.degradationPlayers().computeIfAbsent(phaseId + DEGRADATION_OFFSET, _ -> new ArrayList<>()).add(item);
                } else if (item.position() <= tempTournamentPhase.promotionPosition()) {
                    promotions.promotionPlayers().computeIfAbsent(phaseId + PROMOTION_OFFSET, _ -> new ArrayList<>()).add(item);
                } else {
                    promotions.noChangePlayers().computeIfAbsent(phaseId, _ -> new ArrayList<>()).add(item);
                }
            }
        }
        return promotions;
    }

    /**
     * Generates a list of SeasonGroupPlayer entities for league divisions based on grouped phases
     * and categorized player data (promotion, no change, degradation).
     *
     * @param phasesGroupedById a map where the key is the phase ID and the value is a list of
     *                          SeasonPhaseGroup instances representing the grouped phases.
     * @param promotions        an instance of PromotionPlayerData containing categorized players
     *                          into promotion, no change, and degradation groups.
     * @return a list of SeasonGroupPlayer entities generated for the respective league divisions.
     */
    static List<SeasonGroupPlayer> generateLeagueDivisionGroupPlayers(
            Map<Integer, List<SeasonPhaseGroup>> phasesGroupedById,
            PromotionPlayerData promotions
    ) {
        List<SeasonGroupPlayer> result = new ArrayList<>();
        for (var entry : phasesGroupedById.entrySet()) {
            int phaseId = entry.getKey();
            List<SeasonPhaseGroup> phaseGroups = entry.getValue();

            List<SeasonGroupPlayer> promoted = promotions.promotionPlayers().getOrDefault(phaseId, List.of());
            List<SeasonGroupPlayer> noChange = promotions.noChangePlayers().getOrDefault(phaseId, List.of());
            List<SeasonGroupPlayer> degraded = promotions.degradationPlayers().getOrDefault(phaseId, List.of());
            result.addAll(getLeagueDivisionGroupPlayers(phaseGroups, promoted, noChange, degraded));
        }
        return result;
    }

    /**
     * Retrieves a collection of players associated with each league division group based on
     * the given phase groups and categorized players (promoted, no change, and degraded).
     *
     * @param phaseGroups     a list of {@code SeasonPhaseGroup} instances representing the league phase groups.
     * @param promotedPlayers a list of {@code SeasonGroupPlayer} instances representing players promoted to a higher league.
     * @param noChangePlayers a list of {@code SeasonGroupPlayer} instances representing players who remain in the same league.
     * @param degradedPlayers a list of {@code SeasonGroupPlayer} instances representing players degraded to a lower league.
     * @return a {@code Collection} of {@code SeasonGroupPlayer} instances reflecting the constructed league division groups.
     */
    static Collection<SeasonGroupPlayer> getLeagueDivisionGroupPlayers(List<SeasonPhaseGroup> phaseGroups,
                                                                       List<SeasonGroupPlayer> promotedPlayers,
                                                                       List<SeasonGroupPlayer> noChangePlayers,
                                                                       List<SeasonGroupPlayer> degradedPlayers) {

        int size = phaseGroups.size();

        // divide players into subgroups
        Map<Integer, List<SeasonGroupPlayer>> noChangeGroupedByGroupId = noChangePlayers.stream()
                .collect(Collectors.groupingBy(SeasonGroupPlayer::groupId));
        Map<Integer, List<SeasonGroupPlayer>> promotedSubgroups;
        Map<Integer, List<SeasonGroupPlayer>> degradedSubgroups;
        if (size == 1) {
            promotedSubgroups = Map.of(0, new ArrayList<>(promotedPlayers));
            degradedSubgroups = Map.of(0, new ArrayList<>(degradedPlayers));
        } else {
            promotedSubgroups = GroupPlayerUtils.splitIntoSubgroupsMap(promotedPlayers, size);
            degradedSubgroups = GroupPlayerUtils.splitIntoSubgroupsMap(degradedPlayers, size);
        }

        return IntStream.range(0, size)
                .mapToObj(i -> {
                    var phaseGroup = phaseGroups.get(i);
                    int groupId = phaseGroup.groupId();
                    return getPlayersForGroup(
                            phaseGroup,
                            noChangeGroupedByGroupId.getOrDefault(groupId, List.of()),
                            promotedSubgroups.getOrDefault(i, List.of()),
                            degradedSubgroups.getOrDefault(i, List.of())
                    );
                })
                .flatMap(Collection::stream)
                .collect(Collectors.toList());
    }

    /**
     * Generates a list of {@code SeasonGroupPlayer} entities for a specific phase group by combining
     * and transforming players from the given lists of no-change, promoted, and degraded players.
     *
     * @param phaseGroup    the {@code SeasonPhaseGroup} instance representing the phase group
     *                      where the players will be assigned.
     * @param noChangeGroup a list of {@code SeasonGroupPlayer} instances representing players
     *                      who remain in the same league.
     * @param promotedGroup a list of {@code SeasonGroupPlayer} instances representing players
     *                      promoted to a higher league.
     * @param degradedGroup a list of {@code SeasonGroupPlayer} instances representing players
     *                      degraded to a lower league.
     * @return a list of {@code SeasonGroupPlayer} instances mapped to the given phase group.
     */
    static List<SeasonGroupPlayer> getPlayersForGroup(SeasonPhaseGroup phaseGroup, List<SeasonGroupPlayer> noChangeGroup, List<SeasonGroupPlayer> promotedGroup, List<SeasonGroupPlayer> degradedGroup) {
        return Stream.of(noChangeGroup, promotedGroup, degradedGroup)
                .flatMap(Collection::stream)
                .map(item -> GroupPlayerUtils.createGroupPlayer(phaseGroup, item))
                .collect(Collectors.toList());
    }

    /**
     * Builds league group players based on the global ranking and tournament phase templates.
     *
     * <p>This method processes the provided phase groups, global ranking data, and tournament phase
     * templates to generate a collection of {@code SeasonGroupPlayer} entities. It sorts the global
     * ranking by position, filters and sorts the tournament phase templates, and groups the phase
     * groups by their phase IDs. Players are then assigned to the respective phase groups based on
     * the tournament phase configuration.</p>
     *
     * @param phaseGroups            a list of {@code SeasonPhaseGroup} instances representing the phase groups.
     * @param gameSaveRankingGlobals a list of {@code GameSaveRankingGlobal} instances representing the global ranking data.
     * @param tempTournamentPhases   a list of {@code TempTournamentPhase} instances containing the tournament phase templates.
     * @return a collection of {@code SeasonGroupPlayer} entities representing the league group players.
     */
    public static Collection<SeasonGroupPlayer> buildLeagueGroupPlayersBasedOnGlobalRanking(final List<SeasonPhaseGroup> phaseGroups,
                                                                                            final List<GameSaveRankingGlobal> gameSaveRankingGlobals,
                                                                                            final List<TempTournamentPhase> tempTournamentPhases) {
        // sorting by position
        List<GameSaveRankingGlobal> sortedRanking = new ArrayList<>(gameSaveRankingGlobals);
        sortedRanking.sort(Comparator.comparingInt(GameSaveRankingGlobal::position));

        List<TempTournamentPhase> filteredAndSortedTemps = tempTournamentPhases.stream()
                .filter(t -> t.tournamentId() == TournamentUtils.LEAGUE_ID)
                .sorted(Comparator.comparingInt(TempTournamentPhase::phaseId))
                .toList();

        Map<Integer, List<SeasonPhaseGroup>> phaseGroupsByPhaseId = phaseGroups.stream()
                .collect(Collectors.groupingBy(SeasonPhaseGroup::getPhaseId));

        List<SeasonGroupPlayer> result = new ArrayList<>();
        int startingCounter = 0;

        for (var temp : filteredAndSortedTemps) {
            var phasePlayers = processDivisionGroups(temp, sortedRanking, startingCounter, phaseGroupsByPhaseId);
            result.addAll(phasePlayers);
            startingCounter += temp.groupsCount() * temp.groupSize();
        }

        return result;
    }

    /**
     * Processes division groups by assigning players from the global ranking to the specified phase groups.
     *
     * <p>This method calculates the total number of players required for the division based on the
     * group size and count defined in the tournament phase. It validates that there are enough players
     * in the global ranking to fill all groups. The players are then shuffled for randomness and
     * distributed among the phase groups.</p>
     *
     * @param temp                 the {@code TempTournamentPhase} instance containing the group size,
     *                             group count, and other configuration details for the division.
     * @param sortedRanking        a list of {@code GameSaveRankingGlobal} instances representing the
     *                             players sorted by their global ranking.
     * @param startingCounter      the starting index in the ranking list from which players will be selected.
     * @param phaseGroupsByPhaseId a map where the key is the phase ID and the value is a list of
     *                             {@code SeasonPhaseGroup} instances representing the phase groups.
     * @return a list of {@code SeasonGroupPlayer} entities representing the players assigned to the phase groups.
     * @throws IllegalArgumentException if there are not enough players in the global ranking to fill all league groups.
     */
    static List<SeasonGroupPlayer> processDivisionGroups(
            TempTournamentPhase temp,
            List<GameSaveRankingGlobal> sortedRanking,
            int startingCounter,
            Map<Integer, List<SeasonPhaseGroup>> phaseGroupsByPhaseId
    ) {
        int totalPlayersInDivision = temp.groupsCount() * temp.groupSize();
        if (startingCounter + totalPlayersInDivision > sortedRanking.size()) {
            throw new IllegalArgumentException("Too few players in global ranking to fill all league groups");
        }
        List<GameSaveRankingGlobal> rankingSubGroup = new ArrayList<>(
                List.copyOf(sortedRanking.subList(startingCounter, startingCounter + totalPlayersInDivision))
        );
        Collections.shuffle(rankingSubGroup);
        List<SeasonPhaseGroup> phaseGroupsSubgroup = phaseGroupsByPhaseId.get(temp.phaseId());
        return getGroupPlayerForPhase(phaseGroupsSubgroup, rankingSubGroup, temp);
    }


    /**
     * Generates a list of {@code SeasonGroupPlayer} entities for a specific phase
     * based on the provided phase groups, ranking players, and phase template.
     *
     * <p>This method processes the given phase groups and assigns players from the
     * ranking list to each group according to the group size defined in the phase template.
     * The players are divided sequentially across the groups, and the method ensures
     * that the correct number of players is assigned to each group.</p>
     *
     * @param phaseGroupsSubgroup a list of {@code SeasonPhaseGroup} instances representing
     *                            the phase groups to which players will be assigned.
     * @param rankingPlayers      a list of {@code GameSaveRankingGlobal} instances representing
     *                            the players to be distributed among the phase groups.
     * @param phaseTemplate       a {@code TempTournamentPhase} instance containing the group size
     *                            and other configuration details for the phase.
     * @return a list of {@code SeasonGroupPlayer} entities representing the players assigned
     * to the respective phase groups.
     */
    static List<SeasonGroupPlayer> getGroupPlayerForPhase(List<SeasonPhaseGroup> phaseGroupsSubgroup,
                                                          List<GameSaveRankingGlobal> rankingPlayers,
                                                          TempTournamentPhase phaseTemplate) {
        List<SeasonGroupPlayer> result = new ArrayList<>();
        int startingCounter = 0;
        for (var item : phaseGroupsSubgroup) {
            result.addAll(
                    GroupPlayerUtils.getGroupPlayersForGroup(
                            item,
                            rankingPlayers.subList(startingCounter, startingCounter + phaseTemplate.groupSize())
                    )
            );
            startingCounter += phaseTemplate.groupSize();
        }
        return result;
    }

}
