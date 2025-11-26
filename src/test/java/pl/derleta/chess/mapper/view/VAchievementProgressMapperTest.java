package pl.derleta.chess.mapper.view;

import org.junit.jupiter.api.Test;
import pl.derleta.chess.domain.entity.view.VAchievementProgressEntity;
import pl.derleta.chess.domain.model.view.VAchievementProgress;
import pl.derleta.chess.domain.response.view.VAchievementProgressResponse;
import pl.derleta.chess.factory.AchievementTestFactory;

import static org.junit.jupiter.api.Assertions.*;

class VAchievementProgressMapperTest {

    private final VAchievementProgressMapper mapper = new VAchievementProgressMapperImpl();

    @Test
    void toModel_validEntity_returnsModelObject() {
        // Arrange
        VAchievementProgressEntity entity = AchievementTestFactory.createVAchievementProgressEntity();

        // Act
        VAchievementProgress result = mapper.toModel(entity);

        // Assert
        assertNotNull(result);

        assertEquals(entity.getGameSaveId(), result.gameSaveId());
        assertEquals(entity.getTotalPoints(), result.totalPoints());
        assertEquals(entity.getTotalAchievements(), result.totalAchievements());
        assertEquals(entity.getCalculatedProgress(), result.calculatedProgress());
    }

    @Test
    void toResponse_validEntity_returnsModelObject() {
        // Arrange
        VAchievementProgress model = AchievementTestFactory.createVAchievementProgress();

        // Act
        VAchievementProgressResponse result = mapper.toResponse(model);

        // Assert
        assertNotNull(result);

        assertEquals(model.gameSaveId(), result.getGameSaveId());
        assertEquals(model.totalPoints(), result.getTotalPoints());
        assertEquals(model.totalAchievements(), result.getTotalAchievements());
        assertEquals(model.calculatedProgress(), result.getCalculatedProgress());
    }

}
