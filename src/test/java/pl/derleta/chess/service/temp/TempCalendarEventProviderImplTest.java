package pl.derleta.chess.service.temp;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.derleta.chess.domain.entity.temp.TempCalendarEventEntity;
import pl.derleta.chess.domain.model.temp.TempCalendarEvent;
import pl.derleta.chess.exceptions.InvalidQueryParameterException;
import pl.derleta.chess.mapper.temp.TempCalendarEventMapper;
import pl.derleta.chess.repository.temp.TempCalendarEventRepository;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;
import static pl.derleta.chess.exceptions.InvalidQueryParameterException.NULL_PHASE_ID;
import static pl.derleta.chess.exceptions.InvalidQueryParameterException.NULL_SEASON_TOURNAMENT_ID;


@ExtendWith(MockitoExtension.class)
class TempCalendarEventProviderImplTest {

    @Mock
    private TempCalendarEventRepository repository;
    @Mock
    private TempCalendarEventMapper mapper;
    @InjectMocks
    private TempCalendarEventProviderImpl provider;


    @Test
    void getAll_returnsMappedList() {
        // Arrange
        TempCalendarEventEntity entity = mock(TempCalendarEventEntity.class);
        TempCalendarEvent model = mock(TempCalendarEvent.class);

        when(repository.findAll()).thenReturn(List.of(entity));
        when(mapper.toModel(entity)).thenReturn(model);

        // Act
        List<TempCalendarEvent> result = provider.getAll();

        // Assert
        assertThat(result).containsExactly(model);
        verify(repository).findAll();
        verify(mapper).toModel(entity);
    }

    @Test
    void getAll_withEmptyList_returnsEmptyList() {
        // Arrange
        when(repository.findAll()).thenReturn(List.of());

        // Act
        List<TempCalendarEvent> result = provider.getAll();

        // Assert
        assertThat(result).isEmpty();
        verify(repository).findAll();
        verifyNoInteractions(mapper);
    }


    @Test
    void findByParams_withValidIds_returnsMappedList() {
        // Arrange
        UUID tournamentId = UUID.randomUUID();
        UUID phaseId = UUID.randomUUID();
        TempCalendarEventEntity entity = mock(TempCalendarEventEntity.class);
        TempCalendarEvent model = mock(TempCalendarEvent.class);

        when(repository.findByUUIDs(tournamentId, phaseId)).thenReturn(List.of(entity));
        when(mapper.toModel(entity)).thenReturn(model);

        // Act
        List<TempCalendarEvent> result = provider.findByParams(tournamentId, phaseId);

        // Assert
        assertThat(result).containsExactly(model);
        verify(repository).findByUUIDs(tournamentId, phaseId);
        verify(mapper).toModel(entity);
    }

    @Test
    void findByParams_whenRepositoryReturnsEmptyList_returnsEmptyList() {
        // Arrange
        UUID tournamentId = UUID.randomUUID();
        UUID phaseId = UUID.randomUUID();
        when(repository.findByUUIDs(tournamentId, phaseId)).thenReturn(List.of());

        // Act
        List<TempCalendarEvent> result = provider.findByParams(tournamentId, phaseId);

        // Assert
        assertThat(result).isEmpty();
        verify(repository).findByUUIDs(tournamentId, phaseId);
        verifyNoInteractions(mapper);
    }

    @Test
    void findByParams_withNullTournamentId_throwsException() {
        // Arrange
        UUID phaseId = UUID.randomUUID();

        // Act & Assert
        assertThatThrownBy(() -> provider.findByParams(null, phaseId))
                .isInstanceOf(InvalidQueryParameterException.class)
                .hasMessage(NULL_SEASON_TOURNAMENT_ID);

        verifyNoInteractions(repository, mapper);
    }

    @Test
    void findByParams_withNullPhaseId_throwsException() {
        // Arrange
        UUID tournamentId = UUID.randomUUID();

        // Act & Assert
        // This test will fail due to a bug in the implementation.
        // The implementation validates tournamentId twice instead of tournamentId and phaseId.
        assertThatThrownBy(() -> provider.findByParams(tournamentId, null))
                .isInstanceOf(InvalidQueryParameterException.class)
                .hasMessage(NULL_PHASE_ID);

        verifyNoInteractions(repository, mapper);
    }

}
