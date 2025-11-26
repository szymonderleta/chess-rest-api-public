package pl.derleta.chess.step.service.provider.game;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.derleta.chess.domain.model.game.save.GameSaveSeason;
import pl.derleta.chess.service.game.save.GameSaveSeasonProvider;
import pl.derleta.chess.step.base.domain.StepDataResult;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class GameSaveSeasonProcessProviderTest {

    @Mock
    private GameSaveSeasonProvider seasonProvider;

    @InjectMocks
    private GameSaveSeasonProcessProvider sut;

    @Test
    void getDataForProcessor_whenLastSeasonExists_returnsWrappedSeason() {
        // Arrange
        UUID id = UUID.randomUUID();
        GameSaveSeason model = new GameSaveSeason(
                id,
                null,
                "Season 1",
                null,
                2025,
                null,
                null,
                null
        );
        when(seasonProvider.findLastByGameSaveId(id)).thenReturn(model);

        // Act
        StepDataResult<?> result = sut.getDataForProcessor(id);

        // Assert
        assertNotNull(result);
        assertFalse(result.isList());
        assertSame(model, result.getSingle());
        verify(seasonProvider, times(1)).findLastByGameSaveId(id);
        verifyNoMoreInteractions(seasonProvider);
    }

}
