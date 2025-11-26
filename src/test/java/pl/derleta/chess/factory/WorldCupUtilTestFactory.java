package pl.derleta.chess.factory;

import pl.derleta.chess.domain.model.game.save.GameSaveRankingGlobal;
import pl.derleta.chess.domain.model.reference.tournament.PhaseType;
import pl.derleta.chess.domain.model.season.SeasonGroupPlayer;
import pl.derleta.chess.domain.model.season.SeasonPhaseGroup;
import pl.derleta.chess.domain.model.temp.TempTournamentPhase;
import pl.derleta.chess.util.tournament.record.WorldCupPlayersBuildData;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static pl.derleta.chess.util.tournament.TournamentUtils.CONTINENTAL_CUP_ID;
import static pl.derleta.chess.util.tournament.TournamentUtils.WORLD_CUP_ID;
import static pl.derleta.chess.util.tournament.WorldCupUtils.GROUP_PHASE_ID;

public final class WorldCupUtilTestFactory {

    private WorldCupUtilTestFactory() {
    }

    public static WorldCupPlayersBuildData buildNoPlayersWorldCupPlayersData() {
        return new WorldCupPlayersBuildData(
                createWorldCupPhaseGroupData(),
                new ArrayList<>(),
                new ArrayList<>(),
                new ArrayList<>(),
                createTempTournamentPhases()
        );
    }

    public static WorldCupPlayersBuildData buildFullWorldCupPlayersData() {
        return new WorldCupPlayersBuildData(
                createWorldCupPhaseGroupData(),
                createLastWorldCupGroupPlayers(),
                createLastContinentalCupGroupPlayers(),
                createRankingGlobalPlayers(100),
                createTempTournamentPhases()
                );
    }

    public static WorldCupPlayersBuildData buildWorldCupPlayersDataNotEnoughRanking() {
        return new WorldCupPlayersBuildData(
                createWorldCupPhaseGroupData(),
                createLastWorldCupGroupPlayers(),
                createLastContinentalCupGroupPlayers(),
                createRankingGlobalPlayers(3),
                createTempTournamentPhases()
        );
    }

    private static List<TempTournamentPhase> createTempTournamentPhases() {
        int tournamentId = 3;
        List<TempTournamentPhase> result = new ArrayList<>();
        result.add(
                new TempTournamentPhase(
                        tournamentId,
                        TournamentTestFactory.createTournament(tournamentId),
                        1,
                        "GROUP_PHASE_WORLD_CUP",
                        "description",
                        8,
                        8,
                        new PhaseType(1, "Group Phase", "GROUP_PHASE"),
                        4,
                        5,
                        1.2,
                        1,
                        false
                )
        );
        return result;
    }

    private static List<GameSaveRankingGlobal> createRankingGlobalPlayers(int playersPerRegion) {
        List<GameSaveRankingGlobal> result = new ArrayList<>();
        for( int i = 1; i <= playersPerRegion; i++){
            result.addAll(
              List.of(
                      RankingTestFactory.createGameSaveRankingGlobal((long) (i*10 + i+1), 1, i*10 + i+1),
                      RankingTestFactory.createGameSaveRankingGlobal((long) (i*10 + i+2), 2, i*10 + i+2),
                      RankingTestFactory.createGameSaveRankingGlobal((long) (i*10 + i+3), 3, i*10 + i+3),
                      RankingTestFactory.createGameSaveRankingGlobal((long) (i*10 + i+4), 4, i*10 + i+4),
                      RankingTestFactory.createGameSaveRankingGlobal((long) (i*10 + i+5), 5, i*10 + i+5),
                      RankingTestFactory.createGameSaveRankingGlobal((long) (i*10 + i+6), 6, i*10 + i+6),
                      RankingTestFactory.createGameSaveRankingGlobal((long) (i*10 + i+7), 7, i*10 + i+7)
              )
            );
        }
        return result;
    }

    private static List<SeasonGroupPlayer> createLastWorldCupGroupPlayers() {
        List<SeasonGroupPlayer> result = new ArrayList<>();
        for (var i = 101; i < 108; i++) {
            result.add(
                    SeasonTestFactory.createSeasonGroupPlayerWithParams(UUID.randomUUID(), (long) i, i, WORLD_CUP_ID, 5)
            );
        }
        return result;
    }

    private static List<SeasonGroupPlayer> createLastContinentalCupGroupPlayers() {
        List<SeasonGroupPlayer> result = new ArrayList<>();
        for (var i = 1; i <= 7; i++) {
            result.addAll(
                    List.of(
                            SeasonTestFactory.createSeasonGroupPlayerWithParams(UUID.randomUUID(), (long) (200 + i), i, CONTINENTAL_CUP_ID, 5),
                            SeasonTestFactory.createSeasonGroupPlayerWithParams(UUID.randomUUID(), (long) (220 + i), i, CONTINENTAL_CUP_ID, 5),
                            SeasonTestFactory.createSeasonGroupPlayerWithParams(UUID.randomUUID(), (long) (240 + i), i, CONTINENTAL_CUP_ID, 5),
                            SeasonTestFactory.createSeasonGroupPlayerWithParams(UUID.randomUUID(), (long) (260 + i), i, CONTINENTAL_CUP_ID, 5)
                    )

            );
        }
        return result;
    }


    private static List<SeasonPhaseGroup> createWorldCupPhaseGroupData() {
        return List.of(
                SeasonTestFactory.createSeasonPhaseGroup(WORLD_CUP_ID, GROUP_PHASE_ID, 0),
                SeasonTestFactory.createSeasonPhaseGroup(WORLD_CUP_ID, GROUP_PHASE_ID, 1),
                SeasonTestFactory.createSeasonPhaseGroup(WORLD_CUP_ID, GROUP_PHASE_ID, 2),
                SeasonTestFactory.createSeasonPhaseGroup(WORLD_CUP_ID, GROUP_PHASE_ID, 3),
                SeasonTestFactory.createSeasonPhaseGroup(WORLD_CUP_ID, GROUP_PHASE_ID, 4),
                SeasonTestFactory.createSeasonPhaseGroup(WORLD_CUP_ID, GROUP_PHASE_ID, 5),
                SeasonTestFactory.createSeasonPhaseGroup(WORLD_CUP_ID, GROUP_PHASE_ID, 6),
                SeasonTestFactory.createSeasonPhaseGroup(WORLD_CUP_ID, GROUP_PHASE_ID, 7)
        );

    }

}
