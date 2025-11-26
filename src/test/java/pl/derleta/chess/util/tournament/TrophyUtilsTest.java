package pl.derleta.chess.util.tournament;

import org.junit.jupiter.api.Test;
import pl.derleta.chess.domain.model.game.save.GameSaveSeason;
import pl.derleta.chess.domain.model.game.save.GameSaveTrophy;
import pl.derleta.chess.domain.model.reference.Trophy;
import pl.derleta.chess.domain.model.season.SeasonGroupPlayer;

import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;

@SuppressWarnings("preview")
class TrophyUtilsTest {

    @Test
    void trophyMap_containsAllExpectedTrophies_success() {
        // Arrange
        // Trophy IDs expected in the map
        int[] expectedIds = {1, 2, 3, 4, 12};

        // Act
        Map<Integer, Trophy> map = TrophyUtils.trophyMap;

        // Assert
        for (int id : expectedIds) {
            assertTrue(map.containsKey(id), STR."Trophy map should contain ID: \{id}");
            assertNotNull(map.get(id), STR."Trophy for ID \{id} should not be null");
        }
    }

    @Test
    void trophyMap_invalidId_returnsNull() {
        // Arrange
        int invalidId = 999;

        // Act
        Trophy trophy = TrophyUtils.trophyMap.get(invalidId);

        // Assert
        assertNull(trophy, "Trophy map should return null for invalid ID");
    }

    @Test
    @SuppressWarnings("ConstantConditions")
    void trophyMap_isUnmodifiable_modificationThrowsException() {
        // Arrange
        Map<Integer, Trophy> map = TrophyUtils.trophyMap;

        // Act & Assert
        assertThrows(UnsupportedOperationException.class, () -> map.put(99, new Trophy(99, "Test", "Test")));
    }


    @Test
    @SuppressWarnings("ConstantConditions")
    void updateGameSaveTrophy_bothNull_returnsNull() {
        // Arrange

        // Act
        GameSaveTrophy result = TrophyUtils.updateGameSaveTrophy(null, null);

        // Assert
        assertNull(result);
    }

    @Test
    void updateGameSaveTrophy_playerScoreNull_returnsCurrentTrophy() {
        // Arrange
        GameSaveTrophy currentTrophy = mock(GameSaveTrophy.class);

        // Act
        GameSaveTrophy result = TrophyUtils.updateGameSaveTrophy(null, currentTrophy);

        // Assert
        assertSame(currentTrophy, result);
    }

    @Test
    void updateGameSaveTrophy_currentTrophyNull_createsNewTrophy() {
        // Arrange
        SeasonGroupPlayer playerScore = mock(SeasonGroupPlayer.class);

        // trophy id used by TrophyUtils.createNewTrophy()
        when(playerScore.tournamentId()).thenReturn(1);
        // game save id used by TrophyUtils.createNewTrophy()
        UUID gameSaveId = UUID.randomUUID();
        when(playerScore.gameSaveId()).thenReturn(gameSaveId);

        when(playerScore.position()).thenReturn(1);
        GameSaveSeason season = mock(GameSaveSeason.class);
        when(playerScore.season()).thenReturn(season);

        // Act
        GameSaveTrophy result = TrophyUtils.updateGameSaveTrophy(playerScore, null);

        // Assert
        assertNotNull(result);
        assertNotNull(result.trophy());
        assertEquals(1, result.trophy().id());
        assertEquals(1, result.bestPlace());
        assertEquals(1, result.times());
        assertEquals(season, result.firstSeason());
        assertEquals(gameSaveId, result.gameSaveId());
    }

    @Test
    void updateGameSaveTrophy_bothNonNull_updatesCurrentTrophy() {
        // Arrange
        SeasonGroupPlayer playerScore = mock(SeasonGroupPlayer.class);
        when(playerScore.position()).thenReturn(2);
        when(playerScore.season()).thenReturn(mock(GameSaveSeason.class));

        GameSaveTrophy currentTrophy = mock(GameSaveTrophy.class);
        when(currentTrophy.bestPlace()).thenReturn(2);
        when(currentTrophy.withIncrementedTimes()).thenReturn(mock(GameSaveTrophy.class));
        when(currentTrophy.withUpdatedBestPlace(anyInt(), any())).thenReturn(mock(GameSaveTrophy.class));

        // Act
        TrophyUtils.updateGameSaveTrophy(playerScore, currentTrophy);

        // Assert
        // Since bestPlace == position, should call withIncrementedTimes
        verify(currentTrophy).withIncrementedTimes();
    }


    @Test
    void updateCurrentTrophy_trophyPositionBetterThanCurrent_returnsCurrentTrophy() {
        // Arrange
        SeasonGroupPlayer playerScore = mock(SeasonGroupPlayer.class);
        when(playerScore.position()).thenReturn(1); // Ensure non-null

        GameSaveTrophy currentTrophy = mock(GameSaveTrophy.class);
        when(currentTrophy.bestPlace()).thenReturn(2); // Ensure non-null

        when(currentTrophy.withIncrementedTimes()).thenReturn(currentTrophy);
        when(currentTrophy.withUpdatedBestPlace(anyInt(), any())).thenReturn(currentTrophy);

        // Act
        GameSaveTrophy result = TrophyUtils.updateCurrentTrophy(playerScore, currentTrophy);

        // Assert
        assertNotNull(result);
        assertSame(currentTrophy, result);
    }

    @Test
    void updateCurrentTrophy_trophyPositionEqualsCurrent_incrementsTimes() {
        // Arrange
        SeasonGroupPlayer playerScore = mock(SeasonGroupPlayer.class);
        when(playerScore.position()).thenReturn(2);

        GameSaveTrophy currentTrophy = mock(GameSaveTrophy.class);
        when(currentTrophy.bestPlace()).thenReturn(2);
        GameSaveTrophy incremented = mock(GameSaveTrophy.class);
        when(currentTrophy.withIncrementedTimes()).thenReturn(incremented);

        // Act
        GameSaveTrophy result = TrophyUtils.updateCurrentTrophy(playerScore, currentTrophy);

        // Assert
        assertSame(incremented, result);
        verify(currentTrophy).withIncrementedTimes();
    }

    @Test
    void updateCurrentTrophy_trophyPositionWorseThanCurrent_updatesBestPlace() {
        // Arrange
        SeasonGroupPlayer playerScore = mock(SeasonGroupPlayer.class);
        when(playerScore.position()).thenReturn(1);
        GameSaveSeason season = mock(GameSaveSeason.class);
        when(playerScore.season()).thenReturn(season);

        GameSaveTrophy currentTrophy = mock(GameSaveTrophy.class);
        when(currentTrophy.bestPlace()).thenReturn(2);
        GameSaveTrophy updated = mock(GameSaveTrophy.class);
        when(currentTrophy.withUpdatedBestPlace(1, season)).thenReturn(updated);

        // Act
        GameSaveTrophy result = TrophyUtils.updateCurrentTrophy(playerScore, currentTrophy);

        // Assert
        assertSame(updated, result);
        verify(currentTrophy).withUpdatedBestPlace(1, season);
    }

    @Test
    @SuppressWarnings("ConstantConditions")
    void updateCurrentTrophy_nullPlayerScore_throwsException() {
        // Arrange
        GameSaveTrophy currentTrophy = mock(GameSaveTrophy.class);

        // Act & Assert
        assertThrows(NullPointerException.class, () -> TrophyUtils.updateCurrentTrophy(null, currentTrophy));
    }

    @Test
    @SuppressWarnings("ConstantConditions")
    void updateCurrentTrophy_nullCurrentTrophy_throwsException() {
        // Arrange
        SeasonGroupPlayer playerScore = mock(SeasonGroupPlayer.class);

        // Act & Assert
        assertThrows(NullPointerException.class, () -> TrophyUtils.updateCurrentTrophy(playerScore, null));
    }

    @Test
    void updateCurrentTrophy_trophyPositionBetterThanPlayer_returnsCurrentTrophyUnchanged() {
        // Arrange
        SeasonGroupPlayer playerScore = mock(SeasonGroupPlayer.class);
        when(playerScore.position()).thenReturn(3); // worse result

        GameSaveTrophy currentTrophy = mock(GameSaveTrophy.class);
        when(currentTrophy.bestPlace()).thenReturn(1); // better (smaller) place

        // Act
        GameSaveTrophy result = TrophyUtils.updateCurrentTrophy(playerScore, currentTrophy);

        // Assert
        assertSame(currentTrophy, result);
        // ensure no updates are triggered
        verify(currentTrophy, never()).withIncrementedTimes();
        verify(currentTrophy, never()).withUpdatedBestPlace(anyInt(), any());
    }

}