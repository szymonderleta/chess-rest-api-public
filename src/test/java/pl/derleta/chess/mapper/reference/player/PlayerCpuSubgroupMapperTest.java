package pl.derleta.chess.mapper.reference.player;

import org.junit.jupiter.api.Test;
import pl.derleta.chess.domain.entity.reference.player.PlayerCpuSubgroupEntity;
import pl.derleta.chess.domain.model.reference.player.PlayerCpuSubgroup;
import pl.derleta.chess.factory.PlayerTestFactory;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;


class PlayerCpuSubgroupMapperTest {

    private final PlayerCpuSubgroupMapper mapper = new PlayerCpuSubgroupMapperImpl();

    @Test
    void toModel_validEntity_returnsModelObject() {
        // Arrange
        PlayerCpuSubgroupEntity entity = PlayerTestFactory.createPlayerCpuSubgroupEntity();

        // Act
        PlayerCpuSubgroup result = mapper.toModel(entity);

        // Assert
        assertNotNull(result);
        assertEquals(entity.getId(), result.id());
        assertEquals(entity.getName(), result.name());
        assertThat(result.group())
                .isNotNull()
                .satisfies(group -> {
                    assertEquals(entity.getGroup().getId(), group.id());
                    assertEquals(entity.getGroup().getName(), group.name());
                });
    }

}
