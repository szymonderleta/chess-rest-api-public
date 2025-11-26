package pl.derleta.chess.factory;

import pl.derleta.chess.domain.entity.game.save.GameSaveSeasonEntity;
import pl.derleta.chess.domain.model.game.save.GameSave;
import pl.derleta.chess.domain.model.reference.Status;
import pl.derleta.chess.factory.PlayerTestFactory;
import pl.derleta.chess.domain.entity.season.SeasonTournamentEntity;
import pl.derleta.chess.domain.entity.season.SeasonTournamentPhaseEntity;
import pl.derleta.chess.domain.entity.season.SeasonPhaseGroupEntity;
import pl.derleta.chess.domain.entity.season.SeasonGroupPlayerEntity;
import pl.derleta.chess.domain.model.game.save.GameSaveSeason;
import pl.derleta.chess.domain.model.season.SeasonTournament;
import pl.derleta.chess.domain.model.season.SeasonTournamentPhase;
import pl.derleta.chess.domain.model.season.SeasonPhaseGroup;
import pl.derleta.chess.domain.model.season.SeasonGroupPlayer;
import pl.derleta.chess.util.StatusUtils;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.UUID;

public class SeasonTestFactory {

    public static GameSaveSeasonEntity createGameSaveSeasonEntity() {
        GameSaveSeasonEntity entity = new GameSaveSeasonEntity();
        entity.setId(UUID.randomUUID());
        entity.setGameSave(GameSaveTestFactory.createGameSaveEntity());
        entity.setName("Test Season");
        entity.setStatus(StatusTestFactory.createStatusEntityCompleted());
        entity.setYear(2023);
        entity.setRanking(RankingTestFactory.createRankingEntity());
        entity.setCreatedAt(Timestamp.from(Instant.parse("2023-01-01T00:00:00Z")));
        entity.setUpdatedAt(Timestamp.from(Instant.parse("2023-01-02T00:00:00Z")));
        return entity;
    }

    public static GameSaveSeason createGameSaveSeason() {
        return new GameSaveSeason(
                UUID.randomUUID(),
                GameSaveTestFactory.createGameSave(),
                "Test Season",
                StatusTestFactory.createStatusCompleted(),
                2023,
                RankingTestFactory.createRanking(),
                Timestamp.from(Instant.parse("2023-01-01T00:00:00Z")),
                Timestamp.from(Instant.parse("2023-01-02T00:00:00Z"))
        );
    }

    public static GameSaveSeason createGameSaveSeason(Integer year, GameSave gameSave) {
        return new GameSaveSeason(
                UUID.randomUUID(),
                gameSave,
                "Test Season",
                StatusTestFactory.createStatusCompleted(),
                year,
                RankingTestFactory.createRanking(),
                Timestamp.from(Instant.parse("2023-01-01T00:00:00Z")),
                Timestamp.from(Instant.parse("2023-01-02T00:00:00Z"))
        );
    }

    public static GameSaveSeasonEntity createGameSaveSeasonEntity(UUID id) {
        GameSaveSeasonEntity entity = new GameSaveSeasonEntity();
        entity.setId(id);
        entity.setGameSave(GameSaveTestFactory.createGameSaveEntity());
        entity.setName("Test Season");
        entity.setStatus(StatusTestFactory.createStatusEntityCompleted());
        entity.setYear(2023);
        entity.setRanking(RankingTestFactory.createRankingEntity());
        entity.setCreatedAt(Timestamp.from(Instant.parse("2023-01-01T00:00:00Z")));
        entity.setUpdatedAt(Timestamp.from(Instant.parse("2023-01-02T00:00:00Z")));
        return entity;
    }

    public static GameSaveSeason createGameSaveSeason(UUID id) {
        return new GameSaveSeason(
                id,
                GameSaveTestFactory.createGameSave(),
                "Test Season",
                StatusTestFactory.createStatusCompleted(),
                2023,
                RankingTestFactory.createRanking(),
                Timestamp.from(Instant.parse("2023-01-01T00:00:00Z")),
                Timestamp.from(Instant.parse("2023-01-02T00:00:00Z"))
        );
    }

    public static SeasonTournamentEntity createSeasonTournamentEntity() {
        SeasonTournamentEntity entity = new SeasonTournamentEntity();
        entity.setId(UUID.randomUUID());
        entity.setName("Test Tournament");
        entity.setGameSave(GameSaveTestFactory.createGameSaveEntity());
        entity.setSeason(createGameSaveSeasonEntity());
        entity.setTournament(TournamentTestFactory.createTournamentEntity());
        entity.setStatus(StatusTestFactory.createStatusEntityCompleted());
        entity.setCreatedAt(Timestamp.from(Instant.parse("2023-01-01T00:00:00Z")));
        entity.setUpdatedAt(Timestamp.from(Instant.parse("2023-01-02T00:00:00Z")));
        return entity;
    }

    public static SeasonTournamentEntity createSeasonTournamentEntity(UUID id) {
        SeasonTournamentEntity entity = new SeasonTournamentEntity();
        entity.setId(id);
        entity.setName("Test Tournament");
        entity.setGameSave(GameSaveTestFactory.createGameSaveEntity());
        entity.setSeason(createGameSaveSeasonEntity());
        entity.setTournament(TournamentTestFactory.createTournamentEntity());
        entity.setStatus(StatusTestFactory.createStatusEntityCompleted());
        entity.setCreatedAt(Timestamp.from(Instant.parse("2023-01-01T00:00:00Z")));
        entity.setUpdatedAt(Timestamp.from(Instant.parse("2023-01-02T00:00:00Z")));
        return entity;
    }

    public static SeasonTournament createSeasonTournament() {
        return new SeasonTournament(
                UUID.randomUUID(),
                "Test Tournament",
                GameSaveTestFactory.createGameSave(),
                createGameSaveSeason(),
                TournamentTestFactory.createTournament(),
                StatusTestFactory.createStatusCompleted(),
                Timestamp.from(Instant.parse("2023-01-01T00:00:00Z")),
                Timestamp.from(Instant.parse("2023-01-02T00:00:00Z"))
        );
    }

    public static SeasonTournament createSeasonTournamentWithTournamentIntId(Integer tournamentIntId) {
        return new SeasonTournament(
                UUID.randomUUID(),
                "Test Tournament",
                GameSaveTestFactory.createGameSave(),
                createGameSaveSeason(),
                TournamentTestFactory.createTournament(tournamentIntId),
                StatusTestFactory.createStatusCompleted(),
                Timestamp.from(Instant.parse("2023-01-01T00:00:00Z")),
                Timestamp.from(Instant.parse("2023-01-02T00:00:00Z"))
        );
    }

    public static SeasonTournament createLeagueNotStarted() {
        return new SeasonTournament(
                UUID.randomUUID(),
                "Test Tournament",
                GameSaveTestFactory.createGameSave(),
                createGameSaveSeason(),
                TournamentTestFactory.createLeague(),
                StatusTestFactory.createStatusNotStarted(),
                Timestamp.from(Instant.parse("2023-01-01T00:00:00Z")),
                Timestamp.from(Instant.parse("2023-01-02T00:00:00Z"))
        );
    }

    public static SeasonTournament createDerby() {
        return new SeasonTournament(
                UUID.randomUUID(),
                "Test Tournament",
                GameSaveTestFactory.createGameSave(),
                createGameSaveSeason(),
                TournamentTestFactory.createDerby(),
                StatusTestFactory.createStatusNotStarted(),
                Timestamp.from(Instant.parse("2023-01-01T00:00:00Z")),
                Timestamp.from(Instant.parse("2023-01-02T00:00:00Z"))
        );
    }

    public static SeasonTournament createSeasonTournament(UUID id) {
        return new SeasonTournament(
                id,
                "Test Tournament",
                GameSaveTestFactory.createGameSave(),
                createGameSaveSeason(),
                TournamentTestFactory.createTournament(),
                StatusTestFactory.createStatusCompleted(),
                Timestamp.from(Instant.parse("2023-01-01T00:00:00Z")),
                Timestamp.from(Instant.parse("2023-01-02T00:00:00Z"))
        );
    }

    public static SeasonTournament createSeasonTournament(UUID id, int tournamentId) {
        return new SeasonTournament(
                UUID.randomUUID(),
                "Test Tournament",
                GameSaveTestFactory.createGameSave(),
                createGameSaveSeason(),
                TournamentTestFactory.createTournament(tournamentId),
                StatusTestFactory.createStatusCompleted(),
                Timestamp.from(Instant.parse("2023-01-01T00:00:00Z")),
                Timestamp.from(Instant.parse("2023-01-02T00:00:00Z"))
        );
    }

    public static SeasonTournamentPhaseEntity createSeasonTournamentPhaseEntity() {
        SeasonTournamentPhaseEntity entity = new SeasonTournamentPhaseEntity();
        entity.setId(UUID.randomUUID());
        entity.setName("Test Phase");
        entity.setGameSave(GameSaveTestFactory.createGameSaveEntity());
        entity.setSeason(createGameSaveSeasonEntity());
        entity.setTournament(createSeasonTournamentEntity());
        entity.setPhaseId(1);
        entity.setStatus(StatusTestFactory.createStatusEntityCompleted());
        entity.setGroupsCount(4);
        entity.setGroupsSize(8);
        entity.setType(TournamentTestFactory.createPhaseTypeEntity());
        entity.setCreatedAt(Timestamp.from(Instant.parse("2023-01-01T00:00:00Z")));
        entity.setUpdatedAt(Timestamp.from(Instant.parse("2023-01-02T00:00:00Z")));
        return entity;
    }

    public static SeasonTournamentPhaseEntity createSeasonTournamentPhaseEntity(UUID id) {
        SeasonTournamentPhaseEntity entity = new SeasonTournamentPhaseEntity();
        entity.setId(id);
        entity.setName("Test Phase");
        entity.setGameSave(GameSaveTestFactory.createGameSaveEntity());
        entity.setSeason(createGameSaveSeasonEntity());
        entity.setTournament(createSeasonTournamentEntity());
        entity.setPhaseId(1);
        entity.setStatus(StatusTestFactory.createStatusEntityCompleted());
        entity.setGroupsCount(4);
        entity.setGroupsSize(8);
        entity.setType(TournamentTestFactory.createPhaseTypeEntity());
        entity.setCreatedAt(Timestamp.from(Instant.parse("2023-01-01T00:00:00Z")));
        entity.setUpdatedAt(Timestamp.from(Instant.parse("2023-01-02T00:00:00Z")));
        return entity;
    }

    public static SeasonTournamentPhase createSeasonTournamentPhase() {
        return new SeasonTournamentPhase(
                UUID.randomUUID(),
                "Test Phase",
                GameSaveTestFactory.createGameSave(),
                createGameSaveSeason(),
                createSeasonTournament(),
                1,
                StatusTestFactory.createStatusCompleted(),
                4,
                8,
                new pl.derleta.chess.domain.model.reference.tournament.PhaseType(1, "Group Stages Phase", "The initial phase where players compete in groups."),
                Timestamp.from(Instant.parse("2023-01-01T00:00:00Z")),
                Timestamp.from(Instant.parse("2023-01-02T00:00:00Z"))
        );
    }

    public static SeasonTournamentPhase createSeasonTournamentPhaseNotStartedStatus() {
        return new SeasonTournamentPhase(
                UUID.randomUUID(),
                "Test Phase",
                GameSaveTestFactory.createGameSave(),
                createGameSaveSeason(),
                createSeasonTournament(),
                1,
                StatusUtils.NOT_STARTED,
                4,
                8,
                new pl.derleta.chess.domain.model.reference.tournament.PhaseType(1, "Group Stages Phase", "The initial phase where players compete in groups."),
                Timestamp.from(Instant.parse("2023-01-01T00:00:00Z")),
                Timestamp.from(Instant.parse("2023-01-02T00:00:00Z"))
        );
    }

    public static SeasonTournamentPhase createSeasonTournamentPhase(int tournamentId, int phaseId) {
        UUID uuidTournamentId = UUID.randomUUID();
        return new SeasonTournamentPhase(
                UUID.randomUUID(),
                "Test Phase",
                GameSaveTestFactory.createGameSave(),
                createGameSaveSeason(),
                createSeasonTournament(uuidTournamentId, tournamentId),
                phaseId,
                StatusTestFactory.createStatusCompleted(),
                4,
                8,
                new pl.derleta.chess.domain.model.reference.tournament.PhaseType(1, "Group Stages Phase", "The initial phase where players compete in groups."),
                Timestamp.from(Instant.parse("2023-01-01T00:00:00Z")),
                Timestamp.from(Instant.parse("2023-01-02T00:00:00Z"))
        );
    }

    public static SeasonTournamentPhase createSeasonTournamentPhaseWithStatus(Status status) {
        return new SeasonTournamentPhase(
                UUID.randomUUID(),
                "Test Phase",
                GameSaveTestFactory.createGameSave(),
                createGameSaveSeason(),
                createSeasonTournament(),
                1,
                status,
                4,
                8,
                new pl.derleta.chess.domain.model.reference.tournament.PhaseType(1, "Group Stages Phase", "The initial phase where players compete in groups."),
                Timestamp.from(Instant.parse("2023-01-01T00:00:00Z")),
                Timestamp.from(Instant.parse("2023-01-02T00:00:00Z"))
        );
    }

    public static SeasonTournamentPhase createSeasonTournamentPhase(UUID id) {
        return new SeasonTournamentPhase(
                id,
                "Test Phase",
                GameSaveTestFactory.createGameSave(),
                createGameSaveSeason(),
                createSeasonTournament(),
                1,
                StatusTestFactory.createStatusCompleted(),
                4,
                8,
                new pl.derleta.chess.domain.model.reference.tournament.PhaseType(1, "Group Stages Phase", "The initial phase where players compete in groups."),
                Timestamp.from(Instant.parse("2023-01-01T00:00:00Z")),
                Timestamp.from(Instant.parse("2023-01-02T00:00:00Z"))
        );
    }

    public static SeasonTournamentPhase createSeasonTournamentPhaseWithPhaseId(Integer phaseId) {
        return new SeasonTournamentPhase(
                UUID.randomUUID(),
                "Test Phase",
                GameSaveTestFactory.createGameSave(),
                createGameSaveSeason(),
                createSeasonTournament(),
                phaseId,
                StatusTestFactory.createStatusCompleted(),
                4,
                8,
                new pl.derleta.chess.domain.model.reference.tournament.PhaseType(1, "Group Stages Phase", "The initial phase where players compete in groups."),
                Timestamp.from(Instant.parse("2023-01-01T00:00:00Z")),
                Timestamp.from(Instant.parse("2023-01-02T00:00:00Z"))
        );
    }

    public static SeasonTournamentPhase createSeasonTournamentPhaseWithTournamentIntIdAndPhaseIntId(Integer tournamentId, Integer phaseId) {
        return new SeasonTournamentPhase(
                UUID.randomUUID(),
                "Test Phase",
                GameSaveTestFactory.createGameSave(),
                createGameSaveSeason(),
                createSeasonTournamentWithTournamentIntId(tournamentId),
                phaseId,
                StatusTestFactory.createStatusCompleted(),
                4,
                8,
                new pl.derleta.chess.domain.model.reference.tournament.PhaseType(1, "Group Stages Phase", "The initial phase where players compete in groups."),
                Timestamp.from(Instant.parse("2023-01-01T00:00:00Z")),
                Timestamp.from(Instant.parse("2023-01-02T00:00:00Z"))
        );
    }

    public static SeasonPhaseGroupEntity createSeasonPhaseGroupEntity() {
        SeasonPhaseGroupEntity entity = new SeasonPhaseGroupEntity();
        entity.setId(UUID.randomUUID());
        entity.setName("Test Group");
        entity.setGameSave(GameSaveTestFactory.createGameSaveEntity());
        entity.setSeason(createGameSaveSeasonEntity());
        entity.setTournament(createSeasonTournamentEntity());
        entity.setPhase(createSeasonTournamentPhaseEntity());
        entity.setGroupId(1);
        entity.setStatus(StatusTestFactory.createStatusEntityCompleted());
        entity.setCreatedAt(Timestamp.from(Instant.parse("2023-01-01T00:00:00Z")));
        entity.setUpdatedAt(Timestamp.from(Instant.parse("2023-01-02T00:00:00Z")));
        return entity;
    }

    public static SeasonPhaseGroupEntity createSeasonPhaseGroupEntity(UUID id) {
        SeasonPhaseGroupEntity entity = new SeasonPhaseGroupEntity();
        entity.setId(id);
        entity.setName("Test Group");
        entity.setGameSave(GameSaveTestFactory.createGameSaveEntity());
        entity.setSeason(createGameSaveSeasonEntity());
        entity.setTournament(createSeasonTournamentEntity());
        entity.setPhase(createSeasonTournamentPhaseEntity());
        entity.setGroupId(1);
        entity.setStatus(StatusTestFactory.createStatusEntityCompleted());
        entity.setCreatedAt(Timestamp.from(Instant.parse("2023-01-01T00:00:00Z")));
        entity.setUpdatedAt(Timestamp.from(Instant.parse("2023-01-02T00:00:00Z")));
        return entity;
    }

    public static SeasonPhaseGroup createSeasonPhaseGroup() {
        return new SeasonPhaseGroup(
                UUID.randomUUID(),
                "Test Group",
                createSeasonTournamentPhase(),
                1,
                StatusTestFactory.createStatusCompleted(),
                Timestamp.from(Instant.parse("2023-01-01T00:00:00Z")),
                Timestamp.from(Instant.parse("2023-01-02T00:00:00Z"))
        );
    }

    public static SeasonPhaseGroup createSeasonPhaseGroup(int tournamentId, int phaseId) {
        return new SeasonPhaseGroup(
                UUID.randomUUID(),
                "Test Group",
                createSeasonTournamentPhase(tournamentId, phaseId),
                1,
                StatusTestFactory.createStatusCompleted(),
                Timestamp.from(Instant.parse("2023-01-01T00:00:00Z")),
                Timestamp.from(Instant.parse("2023-01-02T00:00:00Z"))
        );
    }

    public static SeasonPhaseGroup createSeasonPhaseGroup(int tournamentId, int phaseId, int groupId) {
        return new SeasonPhaseGroup(
                UUID.randomUUID(),
                "Test Group",
                createSeasonTournamentPhase(tournamentId, phaseId),
                groupId,
                StatusTestFactory.createStatusCompleted(),
                Timestamp.from(Instant.parse("2023-01-01T00:00:00Z")),
                Timestamp.from(Instant.parse("2023-01-02T00:00:00Z"))
        );
    }

    public static SeasonPhaseGroup createSeasonPhaseGroupWithPhaseIntId(int phaseIntId){
        return new SeasonPhaseGroup(
                UUID.randomUUID(),
                "Test Group",
                createSeasonTournamentPhaseWithPhaseId(phaseIntId),
                1,
                StatusTestFactory.createStatusCompleted(),
                Timestamp.from(Instant.parse("2023-01-01T00:00:00Z")),
                Timestamp.from(Instant.parse("2023-01-02T00:00:00Z"))
        );
    }

    public static SeasonPhaseGroup createSeasonPhaseGroupWithTournamentIntIdPhaseIntId(int tournamentId, int phaseIntId){
        return new SeasonPhaseGroup(
                UUID.randomUUID(),
                "Test Group",
                createSeasonTournamentPhaseWithTournamentIntIdAndPhaseIntId(tournamentId, phaseIntId),
                1,
                StatusTestFactory.createStatusCompleted(),
                Timestamp.from(Instant.parse("2023-01-01T00:00:00Z")),
                Timestamp.from(Instant.parse("2023-01-02T00:00:00Z"))
        );
    }

    public static SeasonPhaseGroup createSeasonPhaseGroupWithParams(int tournamentId, int phaseIntId, int groupId){
        return new SeasonPhaseGroup(
                UUID.randomUUID(),
                "Test Group",
                createSeasonTournamentPhaseWithTournamentIntIdAndPhaseIntId(tournamentId, phaseIntId),
                groupId,
                StatusTestFactory.createStatusCompleted(),
                Timestamp.from(Instant.parse("2023-01-01T00:00:00Z")),
                Timestamp.from(Instant.parse("2023-01-02T00:00:00Z"))
        );
    }

    public static SeasonPhaseGroup createSeasonPhaseGroup(UUID id) {
        return new SeasonPhaseGroup(
                id,
                "Test Group",
                createSeasonTournamentPhase(),
                1,
                StatusTestFactory.createStatusCompleted(),
                Timestamp.from(Instant.parse("2023-01-01T00:00:00Z")),
                Timestamp.from(Instant.parse("2023-01-02T00:00:00Z"))
        );
    }

    public static SeasonGroupPlayerEntity createSeasonGroupPlayerEntity() {
        SeasonGroupPlayerEntity entity = new SeasonGroupPlayerEntity();
        entity.setId(UUID.randomUUID());
        entity.setGameSave(GameSaveTestFactory.createGameSaveEntity());
        entity.setSeason(createGameSaveSeasonEntity());
        entity.setTournament(createSeasonTournamentEntity());
        entity.setPhase(createSeasonTournamentPhaseEntity());
        entity.setGroup(createSeasonPhaseGroupEntity());
        entity.setGameSavePlayer(PlayerTestFactory.createGameSavePlayerCpuEntity());
        entity.setPlayerId(123L);
        entity.setPosition(1);
        entity.setPoints(10);
        entity.setWins(3);
        entity.setDraws(1);
        entity.setLoses(1);
        entity.setMatches(5);
        entity.setPairId(1);
        entity.setCreatedAt(Timestamp.from(Instant.parse("2023-01-01T00:00:00Z")));
        entity.setUpdatedAt(Timestamp.from(Instant.parse("2023-01-02T00:00:00Z")));
        return entity;
    }

    public static SeasonGroupPlayerEntity createSeasonGroupPlayerEntity(UUID id) {
        SeasonGroupPlayerEntity entity = new SeasonGroupPlayerEntity();
        entity.setId(id);
        entity.setGameSave(GameSaveTestFactory.createGameSaveEntity());
        entity.setSeason(createGameSaveSeasonEntity());
        entity.setTournament(createSeasonTournamentEntity());
        entity.setPhase(createSeasonTournamentPhaseEntity());
        entity.setGroup(createSeasonPhaseGroupEntity());
        entity.setGameSavePlayer(PlayerTestFactory.createGameSavePlayerCpuEntity());
        entity.setPlayerId(123L);
        entity.setPosition(1);
        entity.setPoints(10);
        entity.setWins(3);
        entity.setDraws(1);
        entity.setLoses(1);
        entity.setMatches(5);
        entity.setPairId(1);
        entity.setCreatedAt(Timestamp.from(Instant.parse("2023-01-01T00:00:00Z")));
        entity.setUpdatedAt(Timestamp.from(Instant.parse("2023-01-02T00:00:00Z")));
        return entity;
    }

    public static SeasonGroupPlayer createSeasonGroupPlayer() {
        return new SeasonGroupPlayer(
                UUID.randomUUID(),
                GameSaveTestFactory.createGameSave(),
                createGameSaveSeason(),
                createSeasonTournament(),
                createSeasonTournamentPhase(),
                createSeasonPhaseGroup(),
                PlayerTestFactory.createGameSavePlayerCpu(),
                123L,
                1,
                10,
                3,
                1,
                1,
                5,
                1,
                Timestamp.from(Instant.parse("2023-01-01T00:00:00Z")),
                Timestamp.from(Instant.parse("2023-01-02T00:00:00Z"))
        );
    }

    public static SeasonGroupPlayer createSeasonGroupPlayerWithTournamentIntIdAndPhaseIntId(Integer tournamentIntId, Integer phaseIntId) {
        return new SeasonGroupPlayer(
                UUID.randomUUID(),
                GameSaveTestFactory.createGameSave(),
                createGameSaveSeason(),
                createSeasonTournamentWithTournamentIntId(tournamentIntId),
                createSeasonTournamentPhaseWithTournamentIntIdAndPhaseIntId(tournamentIntId, phaseIntId),
                createSeasonPhaseGroupWithTournamentIntIdPhaseIntId(tournamentIntId, phaseIntId),
                PlayerTestFactory.createGameSavePlayerCpu(),
                123L,
                1,
                10,
                3,
                1,
                1,
                5,
                1,
                Timestamp.from(Instant.parse("2023-01-01T00:00:00Z")),
                Timestamp.from(Instant.parse("2023-01-02T00:00:00Z"))
        );
    }

    public static SeasonGroupPlayer createSeasonGroupPlayer(UUID id) {
        return new SeasonGroupPlayer(
                id,
                GameSaveTestFactory.createGameSave(),
                createGameSaveSeason(),
                createSeasonTournament(),
                createSeasonTournamentPhase(),
                createSeasonPhaseGroup(),
                PlayerTestFactory.createGameSavePlayerCpu(),
                123L,
                1,
                10,
                3,
                1,
                1,
                5,
                1,
                Timestamp.from(Instant.parse("2023-01-01T00:00:00Z")),
                Timestamp.from(Instant.parse("2023-01-02T00:00:00Z"))
        );
    }

    public static SeasonGroupPlayer createSeasonGroupPlayer(UUID id, Long playerId) {
        return new SeasonGroupPlayer(
                id,
                GameSaveTestFactory.createGameSave(),
                createGameSaveSeason(),
                createSeasonTournament(),
                createSeasonTournamentPhase(),
                createSeasonPhaseGroup(),
                PlayerTestFactory.createGameSavePlayer(id, playerId),
                playerId,
                1,
                10,
                3,
                1,
                1,
                5,
                1,
                Timestamp.from(Instant.parse("2023-01-01T00:00:00Z")),
                Timestamp.from(Instant.parse("2023-01-02T00:00:00Z"))
        );
    }

    public static SeasonGroupPlayer createSeasonGroupPlayerWithPosition(UUID id, Long playerId, int position) {
        return new SeasonGroupPlayer(
                id,
                GameSaveTestFactory.createGameSave(),
                createGameSaveSeason(),
                createSeasonTournament(),
                createSeasonTournamentPhase(),
                createSeasonPhaseGroup(),
                PlayerTestFactory.createGameSavePlayer(id, playerId),
                playerId,
                position,
                10,
                3,
                1,
                1,
                5,
                1,
                Timestamp.from(Instant.parse("2023-01-01T00:00:00Z")),
                Timestamp.from(Instant.parse("2023-01-02T00:00:00Z"))
        );
    }

    public static SeasonGroupPlayer createSeasonGroupPlayerWithPositionAndPhaseId(UUID id, Long playerId, int phaseId, int position) {
        var tournament = createSeasonTournament();
        return new SeasonGroupPlayer(
                id,
                GameSaveTestFactory.createGameSave(),
                createGameSaveSeason(),
                tournament,
                createSeasonTournamentPhase(tournament.tournament().id(), phaseId),
                createSeasonPhaseGroup(),
                PlayerTestFactory.createGameSavePlayer(id, playerId),
                playerId,
                position,
                10,
                3,
                1,
                1,
                5,
                1,
                Timestamp.from(Instant.parse("2023-01-01T00:00:00Z")),
                Timestamp.from(Instant.parse("2023-01-02T00:00:00Z"))
        );
    }


    public static SeasonGroupPlayer createSeasonGroupPlayerWithRankingPos(UUID id, Long playerId, Integer rankingPos) {
        return new SeasonGroupPlayer(
                id,
                GameSaveTestFactory.createGameSave(),
                createGameSaveSeason(),
                createSeasonTournament(),
                createSeasonTournamentPhase(),
                createSeasonPhaseGroup(),
                PlayerTestFactory.createGameSavePlayerWithGlobalRankingPos(id, playerId, rankingPos),
                playerId,
                1,
                10,
                3,
                1,
                1,
                5,
                1,
                Timestamp.from(Instant.parse("2023-01-01T00:00:00Z")),
                Timestamp.from(Instant.parse("2023-01-02T00:00:00Z"))
        );
    }



    public static SeasonGroupPlayer createSeasonGroupPlayerWithParams(UUID id, Long playerId, Integer regionID, Integer tournamentIntId, Integer phaseIntId) {
        return new SeasonGroupPlayer(
                id,
                GameSaveTestFactory.createGameSave(),
                createGameSaveSeason(),
                createSeasonTournamentWithTournamentIntId(tournamentIntId),
                createSeasonTournamentPhaseWithTournamentIntIdAndPhaseIntId(tournamentIntId, phaseIntId),
                createSeasonPhaseGroupWithTournamentIntIdPhaseIntId(tournamentIntId, phaseIntId),
                PlayerTestFactory.createGameSavePlayerCpuWithPlayerIdAndRegionId(playerId, regionID),
                playerId,
                1,
                10,
                3,
                1,
                1,
                5,
                1,
                Timestamp.from(Instant.parse("2023-01-01T00:00:00Z")),
                Timestamp.from(Instant.parse("2023-01-02T00:00:00Z"))
        );
    }

}