package pl.derleta.chess.step.service.provider.reference;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.derleta.chess.domain.model.ModelData;
import pl.derleta.chess.domain.model.reference.tournament.Tournament;
import pl.derleta.chess.service.reference.TournamentProvider;
import pl.derleta.chess.step.base.domain.StepDataResult;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class TournamentProcessProviderTest {

    @Test
    void getDataForProcessor_singleItem_returnsSingle() {
        // Arrange
        TournamentProvider tournamentProvider = mock(TournamentProvider.class);
        TournamentProcessProvider provider = new TournamentProcessProvider(tournamentProvider);
        Tournament item = mock(Tournament.class);
        when(tournamentProvider.getAll()).thenReturn(List.of(item));

        // Act
        StepDataResult<? extends ModelData> result = provider.getDataForProcessor(UUID.randomUUID());

        // Assert
        assertNotNull(result);
        assertFalse(result.isList());
        assertSame(item, result.getSingle());
        verify(tournamentProvider).getAll();
        verifyNoMoreInteractions(tournamentProvider);
    }

    @Test
    void getDataForProcessor_noItems_returnsEmptyList() {
        // Arrange
        TournamentProvider tournamentProvider = mock(TournamentProvider.class);
        TournamentProcessProvider provider = new TournamentProcessProvider(tournamentProvider);
        when(tournamentProvider.getAll()).thenReturn(List.of());

        // Act
        StepDataResult<? extends ModelData> result = provider.getDataForProcessor(UUID.randomUUID());

        // Assert
        assertNotNull(result);
        assertTrue(result.isList());
        assertNotNull(result.getList());
        assertTrue(result.getList().isEmpty());
        verify(tournamentProvider).getAll();
        verifyNoMoreInteractions(tournamentProvider);
    }

    @Test
    void getDataForProcessor_multipleItems_returnsList() {
        // Arrange
        TournamentProvider tournamentProvider = mock(TournamentProvider.class);
        TournamentProcessProvider provider = new TournamentProcessProvider(tournamentProvider);
        Tournament item1 = mock(Tournament.class);
        Tournament item2 = mock(Tournament.class);
        when(tournamentProvider.getAll()).thenReturn(List.of(item1, item2));

        // Act
        StepDataResult<? extends ModelData> result = provider.getDataForProcessor(UUID.randomUUID());

        // Assert
        assertNotNull(result);
        assertTrue(result.isList());
        assertEquals(2, result.getList().size());
        // check elements individually to avoid generics capture issues
        assertTrue(result.getList().contains(item1));
        assertTrue(result.getList().contains(item2));
        verify(tournamentProvider).getAll();
        verifyNoMoreInteractions(tournamentProvider);
    }
}
