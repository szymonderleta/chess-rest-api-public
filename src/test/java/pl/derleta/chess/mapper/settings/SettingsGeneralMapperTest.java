package pl.derleta.chess.mapper.settings;

import org.junit.jupiter.api.Test;
import pl.derleta.chess.domain.entity.settings.SettingsGeneralEntity;
import pl.derleta.chess.domain.model.settings.SettingsGeneral;
import pl.derleta.chess.domain.request.settings.SettingsGeneralRequest;
import pl.derleta.chess.factory.SettingsTestFactory;

import java.util.UUID;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

class SettingsGeneralMapperTest {

    private final SettingsGeneralMapper mapper = new SettingsGeneralMapperImpl();

    @Test
    void toModel_validEntity_returnsModelObject() {
        // Arrange
        SettingsGeneralEntity entity = SettingsTestFactory.createSettingsGeneralEntity();

        // Act
        SettingsGeneral result = mapper.toModel(entity);

        // Assert
        assertThat(result)
                .isNotNull()
                .satisfies(item -> {
                    assertThat(item.id()).isEqualTo(entity.getId());
                    assertThat(item.autoPromotionQueen()).isEqualTo(entity.getAutoPromotionQueen());
                    assertThat(item.difficulty())
                            .isNotNull()
                            .satisfies(difficulty -> {
                                assertThat(difficulty.id()).isEqualTo(entity.getDifficulty().getId());
                                assertThat(difficulty.name()).isEqualTo(entity.getDifficulty().getName());
                                assertThat(difficulty.description()).isEqualTo(entity.getDifficulty().getDescription());
                                assertThat(difficulty.bestMoveRequests()).isEqualTo(entity.getDifficulty().getBestMoveRequests());
                                assertThat(difficulty.statsMultiplier()).isEqualTo(entity.getDifficulty().getStatsMultiplier());
                            });
                    assertThat(item.bonusContent()).isEqualTo(entity.getBonusContent());
                    assertThat(item.createdAt()).isEqualTo(entity.getCreatedAt());
                    assertThat(item.updatedAt()).isEqualTo(entity.getUpdatedAt());
                });
    }

    @Test
    void toEntity_setsGameSaveIdCorrectly() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        SettingsGeneralRequest request = SettingsTestFactory.createSettingsGeneralRequest();

        // Act
        SettingsGeneralEntity entity = mapper.toEntity(request, gameSaveId);

        // Assert
        assertThat(entity).isNotNull();
        assertThat(entity.getId()).isEqualTo(gameSaveId);
        assertThat(entity.getAutoPromotionQueen()).isEqualTo(request.getAutoPromotionQueen());
        assertThat(entity.getDifficulty()).isNotNull()
                .satisfies(difficulty -> {
                    assertThat(difficulty.getId()).isEqualTo(request.getDifficulty().id());
                    assertThat(difficulty.getName()).isEqualTo(request.getDifficulty().name());
                    assertThat(difficulty.getDescription()).isEqualTo(request.getDifficulty().description());
                    assertThat(difficulty.getBestMoveRequests()).isEqualTo(request.getDifficulty().bestMoveRequests());
                    assertThat(difficulty.getStatsMultiplier()).isEqualTo(request.getDifficulty().statsMultiplier());
                });
        assertThat(entity.getBonusContent()).isEqualTo(request.getBonusContent());
        assertThat(entity.getUpdatedAt()).isNull(); // should be set to null or current timestamp by the database
        assertThat(entity.getCreatedAt()).isNull();
    }

}
