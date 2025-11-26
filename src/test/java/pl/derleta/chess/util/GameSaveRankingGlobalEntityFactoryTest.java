package pl.derleta.chess.util;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pl.derleta.chess.domain.entity.game.save.GameSavePlayerEntity;
import pl.derleta.chess.domain.entity.game.save.GameSaveRankingGlobalEntity;
import pl.derleta.chess.domain.entity.temp.TempGlobalRankingEntity;
import pl.derleta.chess.domain.model.game.save.GameSavePlayer;
import pl.derleta.chess.mapper.game.save.GameSavePlayerMapper;
import pl.derleta.chess.util.factory.GameSaveRankingGlobalEntityFactory;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;


class GameSaveRankingGlobalEntityFactoryTest {

    private GameSavePlayerMapper playerMapper;
    private GameSavePlayer gameSavePlayer;
    private GameSavePlayerEntity gameSavePlayerEntity;

    @BeforeEach
    void setUp() {
        playerMapper = mock(GameSavePlayerMapper.class);
        gameSavePlayer = mock(GameSavePlayer.class);
        gameSavePlayerEntity = mock(GameSavePlayerEntity.class);
        when(playerMapper.toEntity(gameSavePlayer)).thenReturn(gameSavePlayerEntity);
        when(gameSavePlayer.gameSaveId()).thenReturn(UUID.randomUUID());
    }

    @Test
    void fromTemp_shouldMapAllFieldsFromTempGlobalRanking() {
        // Arrange
        TempGlobalRankingEntity temp = mock(TempGlobalRankingEntity.class);
        UUID id = UUID.randomUUID();
        when(temp.getPosition()).thenReturn(2);
        when(temp.getPoints()).thenReturn(150);
        when(temp.getActualWinInRow()).thenReturn(3);
        when(temp.getBestWinInRow()).thenReturn(5);
        when(temp.getWinRatio()).thenReturn(0.75f);
        when(temp.getWins()).thenReturn(10);
        when(temp.getDraws()).thenReturn(2);
        when(temp.getLoses()).thenReturn(1);

        // Act
        GameSaveRankingGlobalEntity entity = GameSaveRankingGlobalEntityFactory.fromTemp(
                gameSavePlayer, temp, id, playerMapper);

        // Assert
        assertEquals(id, entity.getId());
        assertEquals(gameSavePlayer.gameSaveId(), entity.getGameSaveId());
        assertEquals(gameSavePlayerEntity, entity.getGameSavePlayer());
        assertEquals(2, entity.getPosition());
        assertEquals(0, entity.getDifference());
        assertEquals(150, entity.getPoints());
        assertEquals(3, entity.getActualWinInRow());
        assertEquals(5, entity.getBestWinInRow());
        assertEquals(0.75f, entity.getWinRatio());
        assertEquals(10, entity.getWins());
        assertEquals(2, entity.getDraws());
        assertEquals(1, entity.getLoses());
        assertNotNull(entity.getCreatedAt());
        assertNotNull(entity.getUpdatedAt());
    }

    @Test
    void forHuman_shouldSetDefaultValues() {
        // Arrange
        UUID id = UUID.randomUUID();
        int position = 1;

        // Act
        GameSaveRankingGlobalEntity entity = GameSaveRankingGlobalEntityFactory.forHuman(
                gameSavePlayer, id, position, playerMapper);

        // Assert
        assertEquals(id, entity.getId());
        assertEquals(gameSavePlayer.gameSaveId(), entity.getGameSaveId());
        assertEquals(gameSavePlayerEntity, entity.getGameSavePlayer());
        assertEquals(position, entity.getPosition());
        assertEquals(0, entity.getDifference());
        assertEquals(100, entity.getPoints());
        assertEquals(0, entity.getActualWinInRow());
        assertEquals(0, entity.getBestWinInRow());
        assertEquals(0f, entity.getWinRatio());
        assertEquals(0, entity.getWins());
        assertEquals(0, entity.getDraws());
        assertEquals(0, entity.getLoses());
        assertNotNull(entity.getCreatedAt());
        assertNotNull(entity.getUpdatedAt());
    }

}
