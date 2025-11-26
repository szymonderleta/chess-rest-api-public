package pl.derleta.chess.mapper.reference.player;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import pl.derleta.chess.domain.entity.reference.player.PlayerCpuEntity;
import pl.derleta.chess.domain.model.reference.player.PlayerCpu;
import pl.derleta.chess.factory.PlayerTestFactory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class PlayerCpuMapperTest {

    private final PlayerCpuMapper mapper = new PlayerCpuMapperImpl();

    @Test
    void toModel_validEntity_returnsModelObject() {
        // Arrange
        PlayerCpuEntity entity = PlayerTestFactory.createPlayerCpuEntity();

        // Act
        PlayerCpu result = mapper.toModel(entity);

        // Assert
        assertNotNull(result);
        assertEquals(entity.getId(), result.id());
        assertEquals(entity.getTotalPoints(), result.totalPoints());
        assertEquals(entity.getConcentration(), result.concentration());
        assertEquals(entity.getAnalyze(), result.analyze());
        assertEquals(entity.getIntelligence(), result.intelligence());
        assertEquals(entity.getConcentration(), result.concentration());
        assertEquals(entity.getReliability(), result.reliability());
        assertEquals(entity.getTiming(), result.timing());
        assertEquals(entity.getSubgroupPosition(), result.subgroupPosition());
        Assertions.assertThat(result.subgroup())
                .isNotNull()
                .satisfies(subgroup -> {
                    assertEquals(entity.getSubgroup().getId(), subgroup.id());
                    assertEquals(entity.getSubgroup().getName(), subgroup.name());
                });
    }

}
