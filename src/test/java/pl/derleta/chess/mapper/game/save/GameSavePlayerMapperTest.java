package pl.derleta.chess.mapper.game.save;

import org.junit.jupiter.api.Test;
import pl.derleta.chess.domain.entity.game.save.GameSavePlayerEntity;
import pl.derleta.chess.domain.model.game.save.GameSavePlayer;
import pl.derleta.chess.factory.PlayerTestFactory;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

class GameSavePlayerMapperTest {

    private final GameSavePlayerMapper mapper = new GameSavePlayerMapperImpl();

    @Test
    void toModel_validEntity_returnsModelObject() {
        // Arrange
        GameSavePlayerEntity entity = PlayerTestFactory.createGameSavePlayerCpuEntity();

        // Act
        GameSavePlayer result = mapper.toModel(entity);

        // Assert
        assertNotNull(result);
        assertEquals(entity.getId(), result.id());
        assertEquals(entity.getGameSaveId(), result.gameSaveId());
        assertEquals(entity.getPlayerId(), result.playerId());
        assertEquals(entity.getFirstName(), result.firstName());
        assertEquals(entity.getLastName(), result.lastName());
        assertEquals(entity.getNickName(), result.nickName());
        assertThat(result.nationality())
                .isNotNull()
                .satisfies(nationality -> {
                    assertEquals(entity.getNationality().getId(), nationality.id());
                    assertEquals(entity.getNationality().getName(), nationality.name());
                    assertEquals(entity.getNationality().getCode(), nationality.code());
                    assertNotNull(nationality.region());
                    assertEquals(entity.getNationality().getRegion().getId(), nationality.region().id());
                });
        assertThat(result.gender())
                .isNotNull()
                .satisfies(gender -> {
                    assertEquals(entity.getGender().getId(), gender.id());
                    assertEquals(entity.getGender().getName(), gender.name());
                });
        assertThat(result.titles())
                .isNotNull()
                .hasSize(entity.getTitles().size())
                .allSatisfy(title -> {
                    assertNotNull(title);
                    assertTrue(entity.getTitles().stream()
                            .anyMatch(t -> t.getId().equals(title.id()) &&
                                    t.getName().equals(title.name()) &&
                                    t.getCode().equals(title.code())));
                });
        assertEquals(entity.getBirthDate(), result.birthDate());
        assertEquals(entity.getGameAge(), result.gameAge());
        assertEquals(entity.getIsHuman(), result.isHuman());
        assertEquals(entity.getCreatedAt(), result.createdAt());
        assertEquals(entity.getUpdatedAt(), result.updatedAt());
    }

    @Test
    void toModel_validEntityHumanPlayer_returnsModelObject() {
        // Arrange
        GameSavePlayerEntity entity = PlayerTestFactory.createGameSavePlayerHumanEntity();

        // Act
        GameSavePlayer result = mapper.toModel(entity);

        // Assert
        assertNotNull(result);
        assertEquals(entity.getId(), result.id());
        assertEquals(true, result.isHuman());
        assertNull(result.cpu());
    }

    @Test
    void toModel_validEntityCpuPlayer_returnsModelObject() {
        // Arrange
        GameSavePlayerEntity entity = PlayerTestFactory.createGameSavePlayerCpuEntity();

        // Act
        GameSavePlayer result = mapper.toModel(entity);

        // Assert
        assertNotNull(result);
        assertEquals(entity.getId(), result.id());
        assertEquals(false, result.isHuman());
        assertThat(result.cpu())
                .isNotNull()
                .satisfies(cpu -> {
                    assertEquals(entity.getCpu().getId(), cpu.id());
                    assertEquals(entity.getCpu().getTotalPoints(), cpu.totalPoints());
                    assertEquals(entity.getCpu().getConcentration(), cpu.concentration());
                    assertEquals(entity.getCpu().getAnalyze(), cpu.analyze());
                    assertEquals(entity.getCpu().getIntelligence(), cpu.intelligence());
                    assertEquals(entity.getCpu().getReliability(), cpu.reliability());
                    assertEquals(entity.getCpu().getTiming(), cpu.timing());
                    assertEquals(entity.getCpu().getSubgroupPosition(), cpu.subgroupPosition());
                    assertThat(cpu.subgroup())
                            .isNotNull()
                            .satisfies(subgroup -> {
                                assertEquals(entity.getCpu().getSubgroup().getId(), subgroup.id());
                                assertEquals(entity.getCpu().getSubgroup().getName(), subgroup.name());
                                assertThat(subgroup.group())
                                        .isNotNull()
                                        .satisfies(group -> {
                                            assertEquals(entity.getCpu().getSubgroup().getGroup().getId(), group.id());
                                            assertEquals(entity.getCpu().getSubgroup().getGroup().getName(), group.name());
                                        });
                            });
                });
    }


    @Test
    void toModel_validEntityRankingGlobal_returnsValidRankingData() {
        // Arrange
        GameSavePlayerEntity entity = PlayerTestFactory.createGameSavePlayerCpuEntity();

        // Act
        GameSavePlayer result = mapper.toModel(entity);


        // Assert
        assertNotNull(entity.getRankingGlobal());
        assertNotNull(result);
        assertEquals(entity.getId(), result.id());
        assertThat(result.rankingGlobal())
                .isNotNull()
                .satisfies(ranking -> {
                    assertEquals(entity.getRankingGlobal().getId(), ranking.id());
                    assertEquals(entity.getRankingGlobal().getGameSaveId(), ranking.gameSaveId());
                    assertEquals(entity.getRankingGlobal().getPosition(), ranking.position());
                    assertEquals(entity.getRankingGlobal().getDifference(), ranking.difference());
                    assertEquals(entity.getRankingGlobal().getPoints(), ranking.points());
                    assertEquals(entity.getRankingGlobal().getActualWinInRow(), ranking.actualWinInRow());
                    assertEquals(entity.getRankingGlobal().getBestWinInRow(), ranking.bestWinInRow());
                    assertEquals(entity.getRankingGlobal().getWinRatio(), ranking.winRatio());
                    assertEquals(entity.getRankingGlobal().getWins(), ranking.wins());
                    assertEquals(entity.getRankingGlobal().getDraws(), ranking.draws());
                    assertEquals(entity.getRankingGlobal().getLoses(), ranking.loses());
                    assertEquals(entity.getRankingGlobal().getCreatedAt(), ranking.createdAt());
                    assertEquals(entity.getRankingGlobal().getUpdatedAt(), ranking.updatedAt());
                });
    }

    @Test
    void toEntity_validModel_returnsEntityObject() {
        // Arrange
        GameSavePlayer model = PlayerTestFactory.createGameSavePlayerCpu();

        // Act
        GameSavePlayerEntity result = mapper.toEntity(model);

        // Assert
        assertNotNull(result);
        assertEquals(model.id(), result.getId());
        assertEquals(model.gameSaveId(), result.getGameSaveId());
        assertEquals(model.playerId(), result.getPlayerId());
        assertEquals(model.firstName(), result.getFirstName());
        assertEquals(model.lastName(), result.getLastName());
        assertEquals(model.nickName(), result.getNickName());
        assertNotNull(result.getNationality());
        assertEquals(model.nationality().id(), result.getNationality().getId());
        assertEquals(model.nationality().name(), result.getNationality().getName());
        assertEquals(model.nationality().code(), result.getNationality().getCode());
        assertNotNull(result.getNationality().getRegion());
        assertEquals(model.nationality().region().id(), result.getNationality().getRegion().getId());
        assertNotNull(result.getGender());
        assertEquals(model.gender().id(), result.getGender().getId());
        assertEquals(model.gender().name(), result.getGender().getName());
        assertNotNull(result.getTitles());
        assertEquals(model.titles().size(), result.getTitles().size());
        assertTrue(result.getTitles().stream()
                .allMatch(title -> model.titles().stream()
                        .anyMatch(t -> t.id().equals(title.getId()) &&
                                t.name().equals(title.getName()) &&
                                t.code().equals(title.getCode()))));
        assertEquals(model.birthDate(), result.getBirthDate());
        assertEquals(model.gameAge(), result.getGameAge());
        assertEquals(model.isHuman(), result.getIsHuman());
        assertEquals(model.createdAt(), result.getCreatedAt());
        assertEquals(model.updatedAt(), result.getUpdatedAt());
    }

    @Test
    void toEntity_validModelHumanPlayer_returnsEntityObject() {
        // Arrange
        GameSavePlayer model = PlayerTestFactory.createGameSavePlayerHuman();

        // Act
        GameSavePlayerEntity result = mapper.toEntity(model);

        // Assert
        assertNotNull(result);
        assertEquals(model.id(), result.getId());
        assertTrue(result.getIsHuman());
        assertNull(result.getCpu());
    }

}