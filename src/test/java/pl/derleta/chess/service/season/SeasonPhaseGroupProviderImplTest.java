package pl.derleta.chess.service.season;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.derleta.chess.domain.entity.season.SeasonPhaseGroupEntity;
import pl.derleta.chess.domain.model.season.SeasonPhaseGroup;
import pl.derleta.chess.mapper.season.SeasonPhaseGroupMapper;
import pl.derleta.chess.repository.season.SeasonPhaseGroupRepository;

import java.time.Month;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class SeasonPhaseGroupProviderImplTest {
    @Mock
    private SeasonPhaseGroupRepository repository;

    @Mock
    private SeasonPhaseGroupMapper mapper;

    @InjectMocks
    private SeasonPhaseGroupProviderImpl provider;

    @Test
    void findByPhaseId_returnsMappedList_whenEntitiesExist() {
        // Arrange
        UUID seasonId = UUID.randomUUID();
        SeasonPhaseGroupEntity entity = mock(SeasonPhaseGroupEntity.class);
        SeasonPhaseGroup model = mock(SeasonPhaseGroup.class);
        when(repository.findByPhaseId(seasonId)).thenReturn(List.of(entity));
        when(mapper.toModel(entity)).thenReturn(model);

        // Act
        List<SeasonPhaseGroup> result = provider.findByPhaseId(seasonId);

        // Assert
        assertThat(result).containsExactly(model);
        verify(repository).findByPhaseId(seasonId);
        verify(mapper).toModel(entity);
    }

    @Test
    void findByPhaseId_returnsNull_whenNoEntities() {
        // Arrange
        UUID seasonId = UUID.randomUUID();
        when(repository.findByPhaseId(seasonId)).thenReturn(List.of());

        // Act
        List<SeasonPhaseGroup> result = provider.findByPhaseId(seasonId);

        // Assert
        assertThat(result).isNull();
    }

    @Test
    void findByPhaseId_throwsException_whenSeasonIdIsNull() {
        // Act & Assert
        assertThatThrownBy(() -> provider.findByPhaseId(null))
                .isInstanceOf(RuntimeException.class);
    }

    @Test
    void findUnfinishedByGameSaveIdAndSeasonId_returnsMappedList_whenEntitiesExist() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();
        SeasonPhaseGroupEntity entity = mock(SeasonPhaseGroupEntity.class);
        SeasonPhaseGroup model = mock(SeasonPhaseGroup.class);
        when(repository.findByGameSaveIdAndSeasonIdAndStatusContains(eq(gameSaveId), eq(seasonId), any(int[].class)))
                .thenReturn(List.of(entity));
        when(mapper.toModel(entity)).thenReturn(model);

        // Act
        List<SeasonPhaseGroup> result = provider.findUnfinishedByGameSaveIdAndSeasonId(gameSaveId, seasonId);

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
        List<SeasonPhaseGroup> result = provider.findUnfinishedByGameSaveIdAndSeasonId(gameSaveId, seasonId);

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
    void findGroupsStartsInMonth_validParams_returnsMappedList() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();
        Month month = Month.JANUARY;
        SeasonPhaseGroupEntity entity = mock(SeasonPhaseGroupEntity.class);
        SeasonPhaseGroup model = mock(SeasonPhaseGroup.class);
        when(repository.findGroupsStartsInMonth(gameSaveId, seasonId, month.getValue())).thenReturn(List.of(entity));
        when(mapper.toModel(entity)).thenReturn(model);

        // Act
        List<SeasonPhaseGroup> result = provider.findGroupsStartsInMonth(gameSaveId, seasonId, month);

        // Assert
        assertThat(result).containsExactly(model);
        verify(repository).findGroupsStartsInMonth(gameSaveId, seasonId, month.getValue());
        verify(mapper).toModel(entity);
    }

    @Test
    void findGroupsStartsInMonth_noResults_returnsEmptyList() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();
        Month month = Month.FEBRUARY;
        when(repository.findGroupsStartsInMonth(gameSaveId, seasonId, month.getValue())).thenReturn(List.of());

        // Act
        List<SeasonPhaseGroup> result = provider.findGroupsStartsInMonth(gameSaveId, seasonId, month);

        // Assert
        assertThat(result).isEmpty();
        verify(repository).findGroupsStartsInMonth(gameSaveId, seasonId, month.getValue());
        verifyNoInteractions(mapper);
    }

    @Test
    void findGroupsStartsInMonth_nullGameSaveId_throwsException() {
        // Arrange
        UUID seasonId = UUID.randomUUID();
        Month month = Month.MARCH;

        // Act & Assert
        assertThatThrownBy(() -> provider.findGroupsStartsInMonth(null, seasonId, month))
                .isInstanceOf(RuntimeException.class);
        verifyNoInteractions(repository, mapper);
    }

    @Test
    void findGroupsStartsInMonth_nullSeasonId_throwsException() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        Month month = Month.APRIL;

        // Act & Assert
        assertThatThrownBy(() -> provider.findGroupsStartsInMonth(gameSaveId, null, month))
                .isInstanceOf(RuntimeException.class);
        verifyNoInteractions(repository, mapper);
    }

    @Test
    void findGroupsStartsInMonth_nullMonth_throwsException() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();

        // Act & Assert
        assertThatThrownBy(() -> provider.findGroupsStartsInMonth(gameSaveId, seasonId, null))
                .isInstanceOf(RuntimeException.class);
        verifyNoInteractions(repository, mapper);
    }

    @Test
    void findUnfinishedByGameSaveIdAndTournamentId_validParams_returnsMappedList() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID tournamentId = UUID.randomUUID();
        SeasonPhaseGroupEntity entity = mock(SeasonPhaseGroupEntity.class);
        SeasonPhaseGroup model = mock(SeasonPhaseGroup.class);
        when(repository.findByGameSaveIdAndTournamentIdAndStatusContains(eq(gameSaveId), eq(tournamentId), any(int[].class)))
                .thenReturn(List.of(entity));
        when(mapper.toModel(entity)).thenReturn(model);

        // Act
        List<SeasonPhaseGroup> result = provider.findUnfinishedByGameSaveIdAndTournamentId(gameSaveId, tournamentId);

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
        List<SeasonPhaseGroup> result = provider.findUnfinishedByGameSaveIdAndTournamentId(gameSaveId, tournamentId);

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
        SeasonPhaseGroupEntity entity1 = mock(SeasonPhaseGroupEntity.class);
        SeasonPhaseGroupEntity entity2 = mock(SeasonPhaseGroupEntity.class);
        SeasonPhaseGroup model1 = mock(SeasonPhaseGroup.class);
        SeasonPhaseGroup model2 = mock(SeasonPhaseGroup.class);
        when(repository.findByGameSaveIdAndTournamentIdAndStatusContains(eq(gameSaveId), eq(tournamentId), any(int[].class)))
                .thenReturn(List.of(entity1, entity2));
        when(mapper.toModel(entity1)).thenReturn(model1);
        when(mapper.toModel(entity2)).thenReturn(model2);

        // Act
        List<SeasonPhaseGroup> result = provider.findUnfinishedByGameSaveIdAndTournamentId(gameSaveId, tournamentId);

        // Assert
        assertThat(result).containsExactly(model1, model2);
        verify(repository).findByGameSaveIdAndTournamentIdAndStatusContains(eq(gameSaveId), eq(tournamentId), any(int[].class));
        verify(mapper).toModel(entity1);
        verify(mapper).toModel(entity2);
    }

}
