package pl.derleta.chess.factory;

import pl.derleta.chess.domain.entity.game.save.GameSavePlayerEntity;
import pl.derleta.chess.domain.entity.game.save.GameSaveRankingGlobalEntity;
import pl.derleta.chess.domain.entity.reference.ChessTitleEntity;
import pl.derleta.chess.domain.entity.reference.GenderEntity;
import pl.derleta.chess.domain.entity.reference.nationality.NationalityEntity;
import pl.derleta.chess.domain.entity.reference.player.PlayerCpuEntity;
import pl.derleta.chess.domain.entity.reference.player.PlayerCpuGroupEntity;
import pl.derleta.chess.domain.entity.reference.player.PlayerCpuSubgroupEntity;
import pl.derleta.chess.domain.model.game.save.GameSavePlayer;
import pl.derleta.chess.domain.model.game.save.GameSaveRankingGlobal;
import pl.derleta.chess.domain.model.reference.ChessTitle;
import pl.derleta.chess.domain.model.reference.Gender;
import pl.derleta.chess.domain.model.reference.nationality.Nationality;
import pl.derleta.chess.domain.model.reference.player.PlayerCpu;
import pl.derleta.chess.domain.model.reference.player.PlayerCpuGroup;
import pl.derleta.chess.domain.model.reference.player.PlayerCpuSubgroup;

import java.sql.Date;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public class PlayerTestFactory {

    private static List<ChessTitleEntity> createChessTitleEntities() {
        return List.of(
                createChessTitleEntity(1, "Grandmaster", "GM"),
                createChessTitleEntity(2, "International Master", "IM"),
                createChessTitleEntity(3, "FIDE Master", "FM"),
                createChessTitleEntity(4, "Candidate Master", "CM")
        );
    }


    public static ChessTitleEntity createChessTitleEntity() {
        return createChessTitleEntity(1, "Test Title Grandmaster", "TGM");
    }

    public static ChessTitleEntity createChessTitleEntity(int id, String name, String code) {
        ChessTitleEntity entity = new ChessTitleEntity();
        entity.setId(id);
        entity.setName(name);
        entity.setCode(code);
        return entity;
    }

    public static List<ChessTitle> createChessTitleList() {
        return List.of(
                createChessTitle(1, "Grandmaster", "GM", "Added at the end of season to male players in top 10 of season ranking"),
                createChessTitle(2, "International Master", "IM", "Added at the end of season to male players in top 25 of season ranking"),
                createChessTitle(3, "FIDE Master", "FM", "Added at the end of season to male players in top 50 of season ranking"),
                createChessTitle(4, "Candidate Master", "CM", "Added at the end of season to male players in top 100 of season ranking")
        );
    }

    public static ChessTitle createChessTitle() {
        return createChessTitle(1, "Test Title Grandmaster", "TGM", "Added at the end of season to male players in top 10 of season ranking");
    }

    public static ChessTitle createChessTitle(int id, String name, String code, String description) {
        return new ChessTitle(
                id,
                name,
                code,
                description
        );
    }

    public static PlayerCpuGroupEntity createPlayerCpuGroupEntity() {
        PlayerCpuGroupEntity entity = new PlayerCpuGroupEntity();
        entity.setId(1);
        entity.setName("Test Player CPU Group");
        return entity;
    }

    public static PlayerCpuSubgroupEntity createPlayerCpuSubgroupEntity() {
        PlayerCpuGroupEntity group = createPlayerCpuGroupEntity();
        PlayerCpuSubgroupEntity entity = new PlayerCpuSubgroupEntity();
        entity.setId(1);
        entity.setName("Test Player CPU Subgroup");
        entity.setGroup(group);
        return entity;
    }

    public static PlayerCpuEntity createPlayerCpuEntity() {
        PlayerCpuSubgroupEntity subgroup = createPlayerCpuSubgroupEntity();
        PlayerCpuEntity entity = new PlayerCpuEntity();
        entity.setId(1L);
        entity.setTotalPoints(1000);
        entity.setConcentration(50);
        entity.setAnalyze(60);
        entity.setIntelligence(70);
        entity.setReliability(80);
        entity.setTiming(90);
        entity.setSubgroupPosition(1);
        entity.setSubgroup(subgroup);
        return entity;
    }

    public static PlayerCpuGroup createPlayerCpuGroup() {
        return new PlayerCpuGroup(
                1,
                "Test Player CPU Group"
        );
    }

    public static PlayerCpuSubgroup createPlayerCpuSubgroup() {
        PlayerCpuGroup group = createPlayerCpuGroup();
        return new PlayerCpuSubgroup(
                1,
                "Test Player CPU Subgroup",
                group
        );
    }

    public static PlayerCpu createPlayerCpu() {
        PlayerCpuSubgroup subgroup = createPlayerCpuSubgroup();
        return new PlayerCpu(
                1L,
                1000,
                50,
                60,
                70,
                80,
                90,
                subgroup,
                1
        );
    }

    public static GenderEntity createGenderEntity() {
        GenderEntity entity = new GenderEntity();
        entity.setId(1);
        entity.setName("Test Gender");
        return entity;
    }

    public static Gender createGender() {
        return new Gender(
                1,
                "Test Gender"
        );
    }

    public static Gender createGenderMale() {
        return new Gender(
                2,
                "Male"
        );
    }

    public static Gender createGenderFemale() {
        return new Gender(
                1,
                "Female"
        );
    }

    public static GameSaveRankingGlobalEntity createGameSaveRankingGlobalEntity(UUID id, UUID gameSaveId) {
        GameSaveRankingGlobalEntity entity = new GameSaveRankingGlobalEntity();
        entity.setId(id);
        entity.setGameSaveId(gameSaveId);
        entity.setGameSavePlayer(null);
        entity.setPosition(1);
        entity.setDifference(10);
        entity.setPoints(1000);
        entity.setActualWinInRow(5);
        entity.setBestWinInRow(10);
        entity.setWinRatio(0.75f);
        entity.setWins(20);
        entity.setDraws(5);
        entity.setLoses(15);
        entity.setCreatedAt(Timestamp.from(Instant.parse("2023-01-01T00:00:00Z")));
        entity.setUpdatedAt(Timestamp.from(Instant.parse("2023-01-02T00:00:00Z")));
        return entity;

    }


    public static GameSavePlayerEntity createGameSavePlayerCpuEntity() {
        PlayerCpuEntity cpuEntity = createPlayerCpuEntity();
        return createGameSavePlayerEntity(false, cpuEntity);
    }


    public static GameSavePlayerEntity createGameSavePlayerHumanEntity() {
        return createGameSavePlayerEntity(true, null);
    }

    public static GameSavePlayerEntity createGameSavePlayerEntity(boolean isHuman, PlayerCpuEntity cpuEntity) {
        GenderEntity genderEntity = createGenderEntity();
        NationalityEntity nationalityEntity = NationalityTestFactory.createNationalityEntity();
        List<ChessTitleEntity> titles = createChessTitleEntities();

        UUID id = UUID.randomUUID();
        UUID gameSaveId = UUID.randomUUID();

        GameSaveRankingGlobalEntity rankingGlobalEntity = createGameSaveRankingGlobalEntity(id, gameSaveId);

        GameSavePlayerEntity entity = new GameSavePlayerEntity();
        entity.setId(id);
        entity.setGameSaveId(gameSaveId);
        entity.setPlayerId(200L);
        entity.setFirstName("Test First Name");
        entity.setLastName("Test Last Name");
        entity.setNickName("Test Nickname");
        entity.setGender(genderEntity);
        entity.setNationality(nationalityEntity);
        entity.setBirthDate(Date.valueOf("1993-01-01"));
        entity.setGameAge(2025 - 1993);
        entity.setIsHuman(isHuman);
        if (cpuEntity != null) {
            entity.setCpu(cpuEntity);
        }
        entity.setTitles(titles);
        entity.setRankingGlobal(rankingGlobalEntity);
        entity.setCreatedAt(Timestamp.from(Instant.parse("2023-01-01T00:00:00Z")));
        entity.setUpdatedAt(Timestamp.from(Instant.parse("2023-01-02T00:00:00Z")));
        return entity;
    }


    public static GameSavePlayer createGameSavePlayerCpu() {
        PlayerCpu cpuEntity = createPlayerCpu();
        return createGameSavePlayer(false, cpuEntity);
    }


    public static GameSavePlayer createGameSavePlayerHuman() {
        return createGameSavePlayer(true, null);
    }

    public static GameSavePlayer createGameSavePlayerHumanMale() {
        return createGameSavePlayer(true, null, true);
    }

    public static GameSavePlayer createGameSavePlayerHumanFemale() {
        return createGameSavePlayer(true, null, false);
    }

    public static GameSavePlayer createGameSavePlayer(boolean isHuman, PlayerCpu cpu, boolean genderMale) {
        Gender gender = createGenderMale();
        if (!genderMale) {
            gender = createGenderFemale();
        }
        Nationality nationality = NationalityTestFactory.createNationality();
        UUID id = UUID.randomUUID();
        UUID gameSaveId = UUID.randomUUID();

        return new GameSavePlayer(
                id,
                gameSaveId,
                200L,
                "Test First Name",
                "Test Last Name",
                "Test Nickname",
                gender,
                nationality,
                Date.valueOf("1993-01-01"),
                2025 - 1993,
                isHuman,
                cpu,
                createChessTitleList(),
                null,
                Timestamp.from(Instant.parse("2023-01-01T00:00:00Z")),
                Timestamp.from(Instant.parse("2023-01-01T00:00:00Z"))
        );
    }

    public static GameSavePlayer createGameSavePlayerWithIdsAndRegionId(UUID id, Long playerId, Integer regionId) {
        Gender gender = createGenderMale();
        Nationality nationality = NationalityTestFactory.createNationalityWithRegionId(regionId);
        UUID gameSaveId = UUID.randomUUID();

        return new GameSavePlayer(
                id,
                gameSaveId,
                playerId,
                "Test First Name",
                "Test Last Name",
                "Test Nickname",
                gender,
                nationality,
                Date.valueOf("1993-01-01"),
                2025 - 1993,
                false,
                null,
                createChessTitleList(),
                null,
                Timestamp.from(Instant.parse("2023-01-01T00:00:00Z")),
                Timestamp.from(Instant.parse("2023-01-01T00:00:00Z"))
        );
    }


    public static GameSavePlayer createGameSavePlayer(boolean isHuman, PlayerCpu cpu) {
        Gender gender = createGender();
        Nationality nationality = NationalityTestFactory.createNationality();
        UUID id = UUID.randomUUID();
        UUID gameSaveId = UUID.randomUUID();

        return new GameSavePlayer(
                id,
                gameSaveId,
                200L,
                "Test First Name",
                "Test Last Name",
                "Test Nickname",
                gender,
                nationality,
                Date.valueOf("1993-01-01"),
                2025 - 1993,
                isHuman,
                cpu,
                createChessTitleList(),
                null,
                Timestamp.from(Instant.parse("2023-01-01T00:00:00Z")),
                Timestamp.from(Instant.parse("2023-01-01T00:00:00Z"))
        );
    }

    public static GameSavePlayerEntity createGameSavePlayerEntityWhite(boolean isHuman, PlayerCpuEntity cpuEntity) {
        GenderEntity genderEntity = createGenderEntity();
        NationalityEntity nationalityEntity = NationalityTestFactory.createNationalityEntity();
        List<ChessTitleEntity> titles = createChessTitleEntities();

        UUID id = UUID.randomUUID();
        UUID gameSaveId = UUID.randomUUID();

        GameSaveRankingGlobalEntity rankingGlobalEntity = createGameSaveRankingGlobalEntity(id, gameSaveId);

        GameSavePlayerEntity entity = new GameSavePlayerEntity();
        entity.setId(id);
        entity.setGameSaveId(gameSaveId);
        entity.setPlayerId(111L);
        entity.setFirstName("Test White First Name");
        entity.setLastName("Test White Last Name");
        entity.setNickName("Test White Nickname");
        entity.setGender(genderEntity);
        entity.setNationality(nationalityEntity);
        entity.setBirthDate(Date.valueOf("1993-01-01"));
        entity.setGameAge(2025 - 1993);
        entity.setIsHuman(isHuman);
        if (cpuEntity != null) {
            entity.setCpu(cpuEntity);
        }
        entity.setTitles(titles);
        entity.setRankingGlobal(rankingGlobalEntity);
        entity.setCreatedAt(Timestamp.from(Instant.parse("2023-01-01T00:00:00Z")));
        entity.setUpdatedAt(Timestamp.from(Instant.parse("2023-01-02T00:00:00Z")));
        return entity;
    }

    public static GameSavePlayerEntity createGameSavePlayerEntityBlack(boolean isHuman, PlayerCpuEntity cpuEntity) {
        GenderEntity genderEntity = createGenderEntity();
        NationalityEntity nationalityEntity = NationalityTestFactory.createNationalityEntity();
        List<ChessTitleEntity> titles = createChessTitleEntities();

        UUID id = UUID.randomUUID();
        UUID gameSaveId = UUID.randomUUID();

        GameSaveRankingGlobalEntity rankingGlobalEntity = createGameSaveRankingGlobalEntity(id, gameSaveId);

        GameSavePlayerEntity entity = new GameSavePlayerEntity();
        entity.setId(id);
        entity.setGameSaveId(gameSaveId);
        entity.setPlayerId(333L);
        entity.setFirstName("Test Black First Name");
        entity.setLastName("Test Black Last Name");
        entity.setNickName("Test Black Nickname");
        entity.setGender(genderEntity);
        entity.setNationality(nationalityEntity);
        entity.setBirthDate(Date.valueOf("1993-01-01"));
        entity.setGameAge(2025 - 1993);
        entity.setIsHuman(isHuman);
        if (cpuEntity != null) {
            entity.setCpu(cpuEntity);
        }
        entity.setTitles(titles);
        entity.setRankingGlobal(rankingGlobalEntity);
        entity.setCreatedAt(Timestamp.from(Instant.parse("2023-01-01T00:00:00Z")));
        entity.setUpdatedAt(Timestamp.from(Instant.parse("2023-01-02T00:00:00Z")));
        return entity;
    }

    public static GameSavePlayer createGameSavePlayerWhite(boolean isHuman, PlayerCpu cpu) {
        Gender gender = createGender();
        Nationality nationality = NationalityTestFactory.createNationality();
        UUID id = UUID.randomUUID();
        UUID gameSaveId = UUID.randomUUID();

        return new GameSavePlayer(
                id,
                gameSaveId,
                111L,
                "Test White First Name",
                "Test White Last Name",
                "Test White Nickname",
                gender,
                nationality,
                Date.valueOf("1993-01-01"),
                2025 - 1993,
                isHuman,
                cpu,
                createChessTitleList(),
                null,
                Timestamp.from(Instant.parse("2023-01-01T00:00:00Z")),
                Timestamp.from(Instant.parse("2023-01-01T00:00:00Z"))
        );
    }

    public static GameSavePlayer createGameSavePlayerBlack(boolean isHuman, PlayerCpu cpu) {
        Gender gender = createGender();
        Nationality nationality = NationalityTestFactory.createNationality();
        UUID id = UUID.randomUUID();
        UUID gameSaveId = UUID.randomUUID();

        return new GameSavePlayer(
                id,
                gameSaveId,
                333L,
                "Test Black First Name",
                "Test Black Last Name",
                "Test Black Nickname",
                gender,
                nationality,
                Date.valueOf("1993-01-01"),
                2025 - 1993,
                isHuman,
                cpu,
                createChessTitleList(),
                null,
                Timestamp.from(Instant.parse("2023-01-01T00:00:00Z")),
                Timestamp.from(Instant.parse("2023-01-01T00:00:00Z"))
        );
    }

    public static GameSavePlayer createGameSavePlayer(UUID id, Long playerId) {
        Gender gender = createGender();
        Nationality nationality = NationalityTestFactory.createNationality();
        UUID gameSaveId = UUID.randomUUID();
        return new GameSavePlayer(
                id,
                gameSaveId,
                playerId,
                "Test Black First Name",
                "Test Black Last Name",
                "Test Black Nickname",
                gender,
                nationality,
                Date.valueOf("1993-01-01"),
                2025 - 1993,
                false,
                null,
                createChessTitleList(),
                null,
                Timestamp.from(Instant.parse("2023-01-01T00:00:00Z")),
                Timestamp.from(Instant.parse("2023-01-01T00:00:00Z"))
        );
    }

    public static GameSavePlayer createGameSavePlayerWithRanking(UUID id, Long playerId, Integer ranking) {
        Gender gender = createGender();
        Nationality nationality = NationalityTestFactory.createNationality();
        UUID gameSaveId = UUID.randomUUID();
        return new GameSavePlayer(
                id,
                gameSaveId,
                playerId,
                "Test Black First Name",
                "Test Black Last Name",
                "Test Black Nickname",
                gender,
                nationality,
                Date.valueOf("1993-01-01"),
                2025 - 1993,
                false,
                null,
                createChessTitleList(),
                RankingTestFactory.createGameSaveRankingGlobal(playerId, nationality.region().id(), ranking),
                Timestamp.from(Instant.parse("2023-01-01T00:00:00Z")),
                Timestamp.from(Instant.parse("2023-01-01T00:00:00Z"))
        );
    }

    public static GameSavePlayer createGameSavePlayerCpuWithPlayerIdAndRegionId(Long playerId, Integer regionId) {
        Gender gender = createGender();
        Nationality nationality = NationalityTestFactory.createNationalityWithRegionId(regionId);
        UUID gameSaveId = UUID.randomUUID();
        return new GameSavePlayer(
                UUID.randomUUID(),
                gameSaveId,
                playerId,
                "Test Black First Name",
                "Test Black Last Name",
                "Test Black Nickname",
                gender,
                nationality,
                Date.valueOf("1993-01-01"),
                2025 - 1993,
                false,
                null,
                createChessTitleList(),
                null,
                Timestamp.from(Instant.parse("2023-01-01T00:00:00Z")),
                Timestamp.from(Instant.parse("2023-01-01T00:00:00Z"))
        );
    }

    public static GameSavePlayer createGameSavePlayerWithGlobalRankingPos(UUID id, Long playerId, Integer rankingPos) {
        Gender gender = createGender();
        Nationality nationality = NationalityTestFactory.createNationality();
        GameSaveRankingGlobal rankingGlobal = RankingTestFactory.createGameSaveRankingGlobal(playerId, nationality.region().id(), rankingPos);
        UUID gameSaveId = UUID.randomUUID();
        return new GameSavePlayer(
                id,
                gameSaveId,
                playerId,
                "Test Black First Name",
                "Test Black Last Name",
                "Test Black Nickname",
                gender,
                nationality,
                Date.valueOf("1993-01-01"),
                2025 - 1993,
                false,
                null,
                createChessTitleList(),
                rankingGlobal,
                Timestamp.from(Instant.parse("2023-01-01T00:00:00Z")),
                Timestamp.from(Instant.parse("2023-01-01T00:00:00Z"))
        );
    }
}