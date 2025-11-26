package pl.derleta.chess.service.season;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.derleta.chess.domain.entity.season.SeasonTournamentPhaseEntity;
import pl.derleta.chess.domain.model.season.SeasonTournamentPhase;
import pl.derleta.chess.mapper.season.SeasonTournamentPhaseMapper;
import pl.derleta.chess.repository.season.SeasonTournamentPhaseRepository;

import java.time.Month;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class SeasonTournamentPhaseProviderImplTest {

    @Mock
    private SeasonTournamentPhaseRepository repository;

    @Mock
    private SeasonTournamentPhaseMapper mapper;

    @InjectMocks
    private SeasonTournamentPhaseProviderImpl provider;

    @Test
    void findById_validId_returnsMappedModel() {
        // Arrange
        UUID id = UUID.randomUUID();
        SeasonTournamentPhaseEntity entity = mock(SeasonTournamentPhaseEntity.class);
        SeasonTournamentPhase model = mock(SeasonTournamentPhase.class);
        when(repository.findById(id)).thenReturn(java.util.Optional.of(entity));
        when(mapper.toModel(entity)).thenReturn(model);

        // Act
        SeasonTournamentPhase result = provider.findById(id);

        // Assert
        assertThat(result).isEqualTo(model);
        verify(repository).findById(id);
        verify(mapper).toModel(entity);
    }

    @Test
    void findById_entityNotFound_returnsNull() {
        // Arrange
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(java.util.Optional.empty());

        // Act
        SeasonTournamentPhase result = provider.findById(id);

        // Assert
        assertThat(result).isNull();
        verify(repository).findById(id);
        verifyNoInteractions(mapper);
    }

    @Test
    void findById_nullId_throwsException() {
        // Act & Assert
        assertThatThrownBy(() -> provider.findById(null))
                .isInstanceOf(RuntimeException.class);
        verifyNoInteractions(repository, mapper);
    }

    @Test
    void findByTournamentId_returnsMappedList_whenEntitiesExist() {
        // Arrange
        UUID seasonId = UUID.randomUUID();
        SeasonTournamentPhaseEntity entity = mock(SeasonTournamentPhaseEntity.class);
        SeasonTournamentPhase model = mock(SeasonTournamentPhase.class);
        when(repository.findByTournamentId(seasonId)).thenReturn(List.of(entity));
        when(mapper.toModel(entity)).thenReturn(model);

        // Act
        List<SeasonTournamentPhase> result = provider.findByTournamentId(seasonId);

        // Assert
        assertThat(result).containsExactly(model);
        verify(repository).findByTournamentId(seasonId);
        verify(mapper).toModel(entity);
    }

    @Test
    void findByTournamentId_returnsNull_whenNoEntities() {
        // Arrange
        UUID seasonId = UUID.randomUUID();
        when(repository.findByTournamentId(seasonId)).thenReturn(List.of());

        // Act
        List<SeasonTournamentPhase> result = provider.findByTournamentId(seasonId);

        // Assert
        assertThat(result).isNull();
    }

    @Test
    void findByTournamentId_throwsException_whenSeasonIdIsNull() {
        // Act & Assert
        assertThatThrownBy(() -> provider.findByTournamentId(null))
                .isInstanceOf(RuntimeException.class);
    }

    @Test
    void findUnfinishedByGameSaveIdAndSeasonId_returnsMappedList_whenEntitiesExist() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();
        SeasonTournamentPhaseEntity entity = mock(SeasonTournamentPhaseEntity.class);
        SeasonTournamentPhase model = mock(SeasonTournamentPhase.class);
        when(repository.findByGameSaveIdAndSeasonIdAndStatusContains(eq(gameSaveId), eq(seasonId), any(int[].class)))
                .thenReturn(List.of(entity));
        when(mapper.toModel(entity)).thenReturn(model);

        // Act
        List<SeasonTournamentPhase> result = provider.findUnfinishedByGameSaveIdAndSeasonId(gameSaveId, seasonId);

        // Assert
        assertThat(result).containsExactly(model);
        verify(repository).findByGameSaveIdAndSeasonIdAndStatusContains(eq(gameSaveId), eq(seasonId), any(int[].class));
        verify(mapper).toModel(entity);
    }

    @Test
    void findUnfinishedByGameSaveIdAndSeasonId_returnsEmptyList_whenNoEntities() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();
        when(repository.findByGameSaveIdAndSeasonIdAndStatusContains(eq(gameSaveId), eq(seasonId), any(int[].class)))
                .thenReturn(List.of());

        // Act
        List<SeasonTournamentPhase> result = provider.findUnfinishedByGameSaveIdAndSeasonId(gameSaveId, seasonId);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    void findUnfinishedByGameSaveIdAndSeasonId_throwsException_whenParamsAreInvalid() {
        // Act & Assert
        assertThatThrownBy(() -> provider.findUnfinishedByGameSaveIdAndSeasonId(null, UUID.randomUUID()))
                .isInstanceOf(RuntimeException.class);
        assertThatThrownBy(() -> provider.findUnfinishedByGameSaveIdAndSeasonId(UUID.randomUUID(), null))
                .isInstanceOf(RuntimeException.class);
    }

    @Test
    void findByGameSaveIdAndSeasonId_returnsMappedList_whenEntitiesExist() {
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();
        SeasonTournamentPhaseEntity entity = mock(SeasonTournamentPhaseEntity.class);
        SeasonTournamentPhase model = mock(SeasonTournamentPhase.class);

        when(repository.findByGameSaveIdAndSeasonId(gameSaveId, seasonId)).thenReturn(List.of(entity));
        when(mapper.toModel(entity)).thenReturn(model);

        List<SeasonTournamentPhase> result = provider.findByGameSaveIdAndSeasonId(gameSaveId, seasonId);

        assertThat(result).containsExactly(model);
        verify(repository).findByGameSaveIdAndSeasonId(gameSaveId, seasonId);
        verify(mapper).toModel(entity);
    }

    @Test
    void findByGameSaveIdAndSeasonId_returnsEmptyList_whenNoEntities() {
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();

        when(repository.findByGameSaveIdAndSeasonId(gameSaveId, seasonId)).thenReturn(List.of());

        List<SeasonTournamentPhase> result = provider.findByGameSaveIdAndSeasonId(gameSaveId, seasonId);

        assertThat(result).isEmpty();
    }

    @Test
    void findByGameSaveIdAndSeasonId_throwsException_whenParamsAreNull() {
        assertThatThrownBy(() -> provider.findByGameSaveIdAndSeasonId(null, null))
                .isInstanceOf(RuntimeException.class);
        assertThatThrownBy(() -> provider.findByGameSaveIdAndSeasonId(UUID.randomUUID(), null))
                .isInstanceOf(RuntimeException.class);
        assertThatThrownBy(() -> provider.findByGameSaveIdAndSeasonId(null, UUID.randomUUID()))
                .isInstanceOf(RuntimeException.class);
    }

    @Test
    void findPhasesStartsInMonth_validParams_returnsMappedList() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();
        Month month = Month.JANUARY;
        SeasonTournamentPhaseEntity entity = mock(SeasonTournamentPhaseEntity.class);
        SeasonTournamentPhase model = mock(SeasonTournamentPhase.class);
        when(repository.findPhasesStartsInMonth(gameSaveId, seasonId, month.getValue())).thenReturn(List.of(entity));
        when(mapper.toModel(entity)).thenReturn(model);

        // Act
        List<SeasonTournamentPhase> result = provider.findPhasesStartsInMonth(gameSaveId, seasonId, month);

        // Assert
        assertThat(result).containsExactly(model);
        verify(repository).findPhasesStartsInMonth(gameSaveId, seasonId, month.getValue());
        verify(mapper).toModel(entity);
    }

    @Test
    void findPhasesStartsInMonth_noEntities_returnsEmptyList() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();
        Month month = Month.FEBRUARY;
        when(repository.findPhasesStartsInMonth(gameSaveId, seasonId, month.getValue())).thenReturn(List.of());

        // Act
        List<SeasonTournamentPhase> result = provider.findPhasesStartsInMonth(gameSaveId, seasonId, month);

        // Assert
        assertThat(result).isEmpty();
        verify(repository).findPhasesStartsInMonth(gameSaveId, seasonId, month.getValue());
        verifyNoInteractions(mapper);
    }

    @Test
    void findPhasesStartsInMonth_nullMonth_throwsException() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();

        // Act & Assert
        assertThatThrownBy(() -> provider.findPhasesStartsInMonth(gameSaveId, seasonId, null))
                .isInstanceOf(RuntimeException.class);
        verifyNoInteractions(repository, mapper);
    }

    @Test
    void findPhasesStartsInMonth_nullGameSaveId_throwsException() {
        // Arrange
        UUID seasonId = UUID.randomUUID();
        Month month = Month.MARCH;

        // Act & Assert
        assertThatThrownBy(() -> provider.findPhasesStartsInMonth(null, seasonId, month))
                .isInstanceOf(RuntimeException.class);
        verifyNoInteractions(repository, mapper);
    }

    @Test
    void findPhasesStartsInMonth_nullSeasonId_throwsException() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        Month month = Month.APRIL;

        // Act & Assert
        assertThatThrownBy(() -> provider.findPhasesStartsInMonth(gameSaveId, null, month))
                .isInstanceOf(RuntimeException.class);
        verifyNoInteractions(repository, mapper);
    }

    @Test
    void findPreviousPhase_validId_returnsMappedModel() {
        // Arrange
        UUID currentPhaseId = UUID.randomUUID();
        SeasonTournamentPhaseEntity entity = mock(SeasonTournamentPhaseEntity.class);
        SeasonTournamentPhase model = mock(SeasonTournamentPhase.class);
        when(repository.findPreviousPhase(currentPhaseId)).thenReturn(Optional.of(entity));
        when(mapper.toModel(entity)).thenReturn(model);

        // Act
        SeasonTournamentPhase result = provider.findPreviousPhase(currentPhaseId);

        // Assert
        assertThat(result).isEqualTo(model);
        verify(repository).findPreviousPhase(currentPhaseId);
        verify(mapper).toModel(entity);
    }

    @Test
    void findPreviousPhase_repositoryReturnsEmpty_returnsNull() {
        // Arrange
        UUID currentPhaseId = UUID.randomUUID();
        when(repository.findPreviousPhase(currentPhaseId)).thenReturn(Optional.empty());

        // Act
        SeasonTournamentPhase result = provider.findPreviousPhase(currentPhaseId);

        // Assert
        assertThat(result).isNull();
        verify(repository).findPreviousPhase(currentPhaseId);
        verifyNoInteractions(mapper);
    }

    @Test
    void findPreviousPhase_nullId_throwsException() {
        // Arrange
        // no stubbing, validation should fail fast

        // Act & Assert
        assertThatThrownBy(() -> provider.findPreviousPhase(null))
                .isInstanceOf(RuntimeException.class);
        verifyNoInteractions(repository, mapper);
    }

    @Test
    void findPreviousPhase_mapperReturnsNull_returnsNull() {
        // Arrange
        UUID currentPhaseId = UUID.randomUUID();
        SeasonTournamentPhaseEntity entity = mock(SeasonTournamentPhaseEntity.class);
        when(repository.findPreviousPhase(currentPhaseId)).thenReturn(Optional.of(entity));
        when(mapper.toModel(entity)).thenReturn(null);

        // Act
        SeasonTournamentPhase result = provider.findPreviousPhase(currentPhaseId);

        // Assert
        assertThat(result).isNull();
        verify(repository).findPreviousPhase(currentPhaseId);
        verify(mapper).toModel(entity);
    }

    @Test
    void findUnfinishedByGameSaveIdAndTournamentId_validParams_returnsMappedList() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID tournamentId = UUID.randomUUID();
        SeasonTournamentPhaseEntity entity = mock(SeasonTournamentPhaseEntity.class);
        SeasonTournamentPhase model = mock(SeasonTournamentPhase.class);
        when(repository.findByGameSaveIdAndTournamentIdAndStatusContains(eq(gameSaveId), eq(tournamentId), any(int[].class)))
                .thenReturn(List.of(entity));
        when(mapper.toModel(entity)).thenReturn(model);

        // Act
        List<SeasonTournamentPhase> result = provider.findUnfinishedByGameSaveIdAndTournamentId(gameSaveId, tournamentId);

        // Assert
        assertThat(result).containsExactly(model);
        verify(repository).findByGameSaveIdAndTournamentIdAndStatusContains(eq(gameSaveId), eq(tournamentId), any(int[].class));
        verify(mapper).toModel(entity);
    }

    @Test
    void findUnfinishedByGameSaveIdAndTournamentId_noEntities_returnsEmptyList() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID tournamentId = UUID.randomUUID();
        when(repository.findByGameSaveIdAndTournamentIdAndStatusContains(eq(gameSaveId), eq(tournamentId), any(int[].class)))
                .thenReturn(List.of());

        // Act
        List<SeasonTournamentPhase> result = provider.findUnfinishedByGameSaveIdAndTournamentId(gameSaveId, tournamentId);

        // Assert
        assertThat(result).isEmpty();
        verify(repository).findByGameSaveIdAndTournamentIdAndStatusContains(eq(gameSaveId), eq(tournamentId), any(int[].class));
        verifyNoInteractions(mapper);
    }

    @Test
    void findUnfinishedByGameSaveIdAndTournamentId_nullGameSaveId_throwsException() {
        // Arrange
        UUID tournamentId = UUID.randomUUID();

        // Act & Assert
        assertThatThrownBy(() -> provider.findUnfinishedByGameSaveIdAndTournamentId(null, tournamentId))
                .isInstanceOf(RuntimeException.class);
        verifyNoInteractions(repository, mapper);
    }

    @Test
    void findUnfinishedByGameSaveIdAndTournamentId_nullTournamentId_throwsException() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();

        // Act & Assert
        assertThatThrownBy(() -> provider.findUnfinishedByGameSaveIdAndTournamentId(gameSaveId, null))
                .isInstanceOf(RuntimeException.class);
        verifyNoInteractions(repository, mapper);
    }

    @Test
    void findUnfinishedByGameSaveIdAndTournamentId_bothParamsNull_throwsException() {
        // Act & Assert
        assertThatThrownBy(() -> provider.findUnfinishedByGameSaveIdAndTournamentId(null, null))
                .isInstanceOf(RuntimeException.class);
        verifyNoInteractions(repository, mapper);
    }

    @Test
    void findUnfinishedByGameSaveIdAndTournamentId_multipleEntities_returnsMappedList() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID tournamentId = UUID.randomUUID();
        SeasonTournamentPhaseEntity entity1 = mock(SeasonTournamentPhaseEntity.class);
        SeasonTournamentPhaseEntity entity2 = mock(SeasonTournamentPhaseEntity.class);
        SeasonTournamentPhase model1 = mock(SeasonTournamentPhase.class);
        SeasonTournamentPhase model2 = mock(SeasonTournamentPhase.class);
        when(repository.findByGameSaveIdAndTournamentIdAndStatusContains(eq(gameSaveId), eq(tournamentId), any(int[].class)))
                .thenReturn(List.of(entity1, entity2));
        when(mapper.toModel(entity1)).thenReturn(model1);
        when(mapper.toModel(entity2)).thenReturn(model2);

        // Act
        List<SeasonTournamentPhase> result = provider.findUnfinishedByGameSaveIdAndTournamentId(gameSaveId, tournamentId);

        // Assert
        assertThat(result).containsExactly(model1, model2);
        verify(repository).findByGameSaveIdAndTournamentIdAndStatusContains(eq(gameSaveId), eq(tournamentId), any(int[].class));
        verify(mapper).toModel(entity1);
        verify(mapper).toModel(entity2);
    }

}
