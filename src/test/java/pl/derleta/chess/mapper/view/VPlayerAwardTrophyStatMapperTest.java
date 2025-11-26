package pl.derleta.chess.mapper.view;

import org.junit.jupiter.api.Test;
import pl.derleta.chess.domain.entity.view.VPlayerAwardTrophyStatEntity;
import pl.derleta.chess.domain.model.view.VPlayerAwardTrophyStat;
import pl.derleta.chess.factory.ViewsTestFactory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class VPlayerAwardTrophyStatMapperTest {

    private final VPlayerAwardTrophyStatMapper mapper = new VPlayerAwardTrophyStatMapperImpl();

    @Test
    void toModel_validEntity_returnsModelObject() {
        // Arrange
        VPlayerAwardTrophyStatEntity entity = ViewsTestFactory.createVPlayerAwardTrophyStatEntity();

        // Act
        VPlayerAwardTrophyStat result = mapper.toModel(entity);

        // Assert
        assertNotNull(result);

        assertEquals(entity.getId().getGameSaveId(), result.gameSaveId());
        assertEquals(entity.getId().getSeasonId(), result.seasonId());
        assertEquals(entity.getId().getPlayerId(), result.playerId());
        assertEquals(entity.getTotalAwards(), result.totalAwards());
        assertEquals(entity.getSeasonAwards(), result.seasonAwards());
        assertEquals(entity.getTotalTrophies(), result.totalTrophies());
        assertEquals(entity.getSeasonTrophies(), result.seasonTrophies());
    }

}
