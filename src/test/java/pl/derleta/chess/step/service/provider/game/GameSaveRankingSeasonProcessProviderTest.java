package pl.derleta.chess.step.service.provider.game;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.derleta.chess.domain.model.game.save.GameSaveRankingSeason;
import pl.derleta.chess.service.game.save.GameSaveRankingSeasonProvider;
import pl.derleta.chess.step.base.domain.StepDataResult;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class GameSaveRankingSeasonProcessProviderTest {

    @Mock
    private GameSaveRankingSeasonProvider provider;

    @InjectMocks
    private GameSaveRankingSeasonProcessProvider sut;

    @Test
    void getDataForProcessor_validGameSaveId_returnsWrappedList() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        GameSaveRankingSeason r1 = mock(GameSaveRankingSeason.class);
        GameSaveRankingSeason r2 = mock(GameSaveRankingSeason.class);
        List<GameSaveRankingSeason> list = List.of(r1, r2);
        when(provider.findAllByGameSaveId(eq(gameSaveId))).thenReturn(list);

        // Act
        StepDataResult<?> result = sut.getDataForProcessor(gameSaveId);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.isList()).isTrue();
        assertThat(result.getList()).isSameAs(list);
        verify(provider, times(1)).findAllByGameSaveId(eq(gameSaveId));
        verifyNoMoreInteractions(provider);
    }

    @Test
    void getDataForProcessor_noEntries_returnsEmptyWrappedList() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        when(provider.findAllByGameSaveId(eq(gameSaveId))).thenReturn(List.of());

        // Act
        StepDataResult<?> result = sut.getDataForProcessor(gameSaveId);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.isList()).isTrue();
        assertThat(result.getList()).isEmpty();
        verify(provider, times(1)).findAllByGameSaveId(eq(gameSaveId));
        verifyNoMoreInteractions(provider);
    }

    @Test
    void getDataForProcessor_nullGameSaveId_throwsNullPointerException() {
        // Arrange

        // Act & Assert
        NullPointerException ex = assertThrows(NullPointerException.class, () -> sut.getDataForProcessor(null));
        assertThat(ex).hasMessage("gameSaveId must not be null");
        verifyNoInteractions(provider);
    }

    @Test
    void getDataForProcessor_providerReturnsNull_returnsResultWithNullList() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        when(provider.findAllByGameSaveId(eq(gameSaveId))).thenReturn(null);

        // Act
        StepDataResult<?> result = sut.getDataForProcessor(gameSaveId);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getList()).isNull();
        verify(provider, times(1)).findAllByGameSaveId(eq(gameSaveId));
        verifyNoMoreInteractions(provider);
    }

}
