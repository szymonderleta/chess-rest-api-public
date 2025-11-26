package pl.derleta.chess.service.temp;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.derleta.chess.domain.entity.temp.TempTournamentPhaseEntity;
import pl.derleta.chess.domain.model.temp.TempTournamentPhase;
import pl.derleta.chess.exceptions.InvalidQueryParameterException;
import pl.derleta.chess.mapper.temp.TempTournamentPhaseMapper;
import pl.derleta.chess.repository.temp.TempTournamentPhaseRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;
import static pl.derleta.chess.exceptions.InvalidQueryParameterException.NULL_PHASE_ID;
import static pl.derleta.chess.exceptions.InvalidQueryParameterException.NULL_SEASON_TOURNAMENT_ID;


@ExtendWith(MockitoExtension.class)
class TempTournamentPhaseProviderImplTest {

    @Mock
    private TempTournamentPhaseRepository repository;
    @Mock
    private TempTournamentPhaseMapper mapper;
    @InjectMocks
    private TempTournamentPhaseProviderImpl provider;


    @Test
    void getAll_returnsMappedList() {
        // Arrange
        TempTournamentPhaseEntity entity = mock(TempTournamentPhaseEntity.class);
        TempTournamentPhase model = mock(TempTournamentPhase.class);

        when(repository.findAll()).thenReturn(List.of(entity));
        when(mapper.toModel(entity)).thenReturn(model);

        // Act
        List<TempTournamentPhase> result = provider.getAll();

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
        List<TempTournamentPhase> result = provider.getAll();

        // Assert
        assertThat(result).isEmpty();
        verify(repository).findAll();
        verifyNoInteractions(mapper);
    }

    @Test
    void findByParams_validParameters_returnsMappedModel() {
        // Arrange
        UUID tournamentId = UUID.randomUUID();
        UUID phaseId = UUID.randomUUID();
        TempTournamentPhaseEntity entity = mock(TempTournamentPhaseEntity.class);
        TempTournamentPhase model = mock(TempTournamentPhase.class);

        when(repository.findByTournamentIdAndPhaseId(tournamentId, phaseId))
                .thenReturn(java.util.Optional.of(entity));
        when(mapper.toModel(entity)).thenReturn(model);

        // Act
        TempTournamentPhase result = provider.findByParams(tournamentId, phaseId);

        // Assert
        assertThat(result).isEqualTo(model);
        verify(repository).findByTournamentIdAndPhaseId(tournamentId, phaseId);
        verify(mapper).toModel(entity);
    }

    @Test
    void findByParams_entityNotFound_returnsNull() {
        // Arrange
        UUID tournamentId = UUID.randomUUID();
        UUID phaseId = UUID.randomUUID();

        when(repository.findByTournamentIdAndPhaseId(tournamentId, phaseId))
                .thenReturn(java.util.Optional.empty());

        // Act
        TempTournamentPhase result = provider.findByParams(tournamentId, phaseId);

        // Assert
        assertThat(result).isNull();
        verify(repository).findByTournamentIdAndPhaseId(tournamentId, phaseId);
        verifyNoInteractions(mapper);
    }

    @Test
    void findByParams_nullTournamentId_throwsException() {
        // Arrange
        UUID phaseId = UUID.randomUUID();

        // Act & Assert
        assertThatThrownBy(() -> provider.findByParams(null, phaseId))
                .isInstanceOf(InvalidQueryParameterException.class)
                .hasMessage(NULL_SEASON_TOURNAMENT_ID);

        verifyNoInteractions(repository);
        verifyNoInteractions(mapper);
    }

    @Test
    void findByParams_nullPhaseId_throwsException() {
        // Arrange
        UUID tournamentId = UUID.randomUUID();

        // Act & Assert
        assertThatThrownBy(() -> provider.findByParams(tournamentId, null))
                .isInstanceOf(InvalidQueryParameterException.class)
                .hasMessage(NULL_PHASE_ID);

        verifyNoInteractions(repository);
        verifyNoInteractions(mapper);
    }

    @Test
    void findPrevious_validParameters_returnsMappedModel() {
        // Arrange
        UUID tournamentId = UUID.randomUUID();
        UUID currentPhaseId = UUID.randomUUID();
        TempTournamentPhaseEntity entity = mock(TempTournamentPhaseEntity.class);
        TempTournamentPhase model = mock(TempTournamentPhase.class);
        when(repository.findPreviousByTournamentIdAndPhaseId(tournamentId, currentPhaseId))
                .thenReturn(Optional.of(entity));
        when(mapper.toModel(entity)).thenReturn(model);

        // Act
        TempTournamentPhase result = provider.findPrevious(tournamentId, currentPhaseId);

        // Assert
        assertThat(result).isEqualTo(model);
        verify(repository).findPreviousByTournamentIdAndPhaseId(tournamentId, currentPhaseId);
        verify(mapper).toModel(entity);
    }

    @Test
    void findPrevious_entityNotFound_returnsNull() {
        // Arrange
        UUID tournamentId = UUID.randomUUID();
        UUID currentPhaseId = UUID.randomUUID();
        when(repository.findPreviousByTournamentIdAndPhaseId(tournamentId, currentPhaseId))
                .thenReturn(Optional.empty());

        // Act
        TempTournamentPhase result = provider.findPrevious(tournamentId, currentPhaseId);

        // Assert
        assertThat(result).isNull();
        verify(repository).findPreviousByTournamentIdAndPhaseId(tournamentId, currentPhaseId);
        verifyNoInteractions(mapper);
    }

    @Test
    void findPrevious_nullTournamentId_throwsException() {
        // Arrange
        UUID currentPhaseId = UUID.randomUUID();

        // Act & Assert
        assertThatThrownBy(() -> provider.findPrevious(null, currentPhaseId))
                .isInstanceOf(InvalidQueryParameterException.class)
                .hasMessage(NULL_SEASON_TOURNAMENT_ID);
        verifyNoInteractions(repository);
        verifyNoInteractions(mapper);
    }

    @Test
    void findPrevious_nullCurrentPhaseId_throwsException() {
        // Arrange
        UUID tournamentId = UUID.randomUUID();

        // Act & Assert
        assertThatThrownBy(() -> provider.findPrevious(tournamentId, null))
                .isInstanceOf(InvalidQueryParameterException.class)
                .hasMessage(NULL_PHASE_ID);
        verifyNoInteractions(repository);
        verifyNoInteractions(mapper);
    }

    @Test
    void findPrevious_validParameters_repositoryAndMapperCalledOnce() {
        // Arrange
        UUID tournamentId = UUID.randomUUID();
        UUID currentPhaseId = UUID.randomUUID();
        TempTournamentPhaseEntity entity = mock(TempTournamentPhaseEntity.class);
        TempTournamentPhase model = mock(TempTournamentPhase.class);
        when(repository.findPreviousByTournamentIdAndPhaseId(tournamentId, currentPhaseId))
                .thenReturn(Optional.of(entity));
        when(mapper.toModel(entity)).thenReturn(model);

        // Act
        provider.findPrevious(tournamentId, currentPhaseId);

        // Assert
        verify(repository, times(1)).findPreviousByTournamentIdAndPhaseId(tournamentId, currentPhaseId);
        verify(mapper, times(1)).toModel(entity);
        verifyNoMoreInteractions(repository, mapper);
    }

}
