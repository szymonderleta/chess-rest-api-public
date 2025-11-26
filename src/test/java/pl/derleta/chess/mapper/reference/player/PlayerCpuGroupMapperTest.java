package pl.derleta.chess.mapper.reference.player;

import org.junit.jupiter.api.Test;
import pl.derleta.chess.domain.entity.reference.player.PlayerCpuGroupEntity;
import pl.derleta.chess.domain.model.reference.player.PlayerCpuGroup;
import pl.derleta.chess.factory.PlayerTestFactory;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

class PlayerCpuGroupMapperTest {

    private final PlayerCpuGroupMapper mapper = new PlayerCpuGroupMapperImpl();

    @Test
    void toModel_validEntity_returnsModelObject() {
        // Arrange
        PlayerCpuGroupEntity entity = PlayerTestFactory.createPlayerCpuGroupEntity();

        // Act
        PlayerCpuGroup result = mapper.toModel(entity);

        // Assert
        assertThat(result)
                .isNotNull()
                .satisfies(status -> {
                    assertThat(status.id()).isEqualTo(entity.getId());
                    assertThat(status.name()).isEqualTo(entity.getName());
                });
    }

}
