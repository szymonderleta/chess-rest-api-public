package pl.derleta.chess.service.season;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.derleta.chess.domain.entity.season.SeasonGroupPlayerEntity;
import pl.derleta.chess.domain.model.season.SeasonGroupPlayer;
import pl.derleta.chess.exceptions.InvalidQueryParameterException;
import pl.derleta.chess.mapper.season.SeasonGroupPlayerMapper;
import pl.derleta.chess.repository.season.SeasonGroupPlayerRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class SeasonGroupPlayerProviderImplTest {

    @Mock
    private SeasonGroupPlayerRepository repository;

    @Mock
    private SeasonGroupPlayerMapper mapper;

    @InjectMocks
    private SeasonGroupPlayerProviderImpl provider;

    @Test
    void findByGroupId_returnsMappedList_whenEntitiesExist() {
        // Arrange
        UUID seasonId = UUID.randomUUID();
        SeasonGroupPlayerEntity entity = mock(SeasonGroupPlayerEntity.class);
        SeasonGroupPlayer model = mock(SeasonGroupPlayer.class);
        when(repository.findByGroupId(seasonId)).thenReturn(List.of(entity));
        when(mapper.toModel(entity)).thenReturn(model);

        // Act
        List<SeasonGroupPlayer> result = provider.findByGroupId(seasonId);

        // Assert
        assertThat(result).containsExactly(model);
        verify(repository).findByGroupId(seasonId);
        verify(mapper).toModel(entity);
    }

    @Test
    void findByGroupId_returnsNull_whenNoEntities() {
        // Arrange
        UUID seasonId = UUID.randomUUID();
        when(repository.findByGroupId(seasonId)).thenReturn(List.of());

        // Act
        List<SeasonGroupPlayer> result = provider.findByGroupId(seasonId);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    void findByGroupId_throwsException_whenSeasonIdIsNull() {
        // Act & Assert
        assertThatThrownBy(() -> provider.findByGroupId(null))
                .isInstanceOf(RuntimeException.class);
    }

    @Test
    void findAllByGameSaveIdAndSeasonIdAndTournamentId_entitiesExist_returnsMappedList() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();
        Integer tournamentId = 1;
        SeasonGroupPlayerEntity entity = mock(SeasonGroupPlayerEntity.class);
        SeasonGroupPlayer model = mock(SeasonGroupPlayer.class);
        when(repository.findAllByGameSaveIdAndSeasonIdAndTournamentId(gameSaveId, seasonId, tournamentId))
                .thenReturn(List.of(entity));
        when(mapper.toModel(entity)).thenReturn(model);

        // Act
        List<SeasonGroupPlayer> result = provider.findAllByGameSaveIdAndSeasonIdAndTournamentId(gameSaveId, seasonId, tournamentId);

        // Assert
        assertThat(result).containsExactly(model);
        verify(repository).findAllByGameSaveIdAndSeasonIdAndTournamentId(gameSaveId, seasonId, tournamentId);
        verify(mapper).toModel(entity);
    }

    @Test
    void findAllByGameSaveIdAndSeasonIdAndTournamentId_noEntities_returnsNull() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();
        Integer tournamentId = 1;
        when(repository.findAllByGameSaveIdAndSeasonIdAndTournamentId(gameSaveId, seasonId, tournamentId))
                .thenReturn(List.of());

        // Act
        List<SeasonGroupPlayer> result = provider.findAllByGameSaveIdAndSeasonIdAndTournamentId(gameSaveId, seasonId, tournamentId);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    void findAllByGameSaveIdAndSeasonIdAndTournamentId_invalidParameters_throwsException() {
        // Arrange

        // Act & Assert
        assertThatThrownBy(() -> provider.findAllByGameSaveIdAndSeasonIdAndTournamentId(null, null, null))
                .isInstanceOf(RuntimeException.class);
    }

    @Test
    void findAllByParamsWithPhaseIds_entitiesExist_returnsMappedList() {
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();
        Integer tournamentId = 1;
        List<Integer> phaseIds = List.of(10, 20);

        var entity = mock(pl.derleta.chess.domain.entity.season.SeasonGroupPlayerEntity.class);
        var model = mock(SeasonGroupPlayer.class);

        when(repository.findAllByParamsWithPhaseIds(gameSaveId, seasonId, tournamentId, phaseIds))
                .thenReturn(List.of(entity));
        when(mapper.toModel(entity)).thenReturn(model);

        var result = provider.findAllByParamsWithPhaseIds(gameSaveId, seasonId, tournamentId, phaseIds);

        assertThat(result).containsExactly(model);
        verify(repository).findAllByParamsWithPhaseIds(gameSaveId, seasonId, tournamentId, phaseIds);
        verify(mapper).toModel(entity);
    }

    @Test
    void findAllByParamsWithPhaseIds_noEntities_returnsNull() {
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();
        Integer tournamentId = 1;
        List<Integer> phaseIds = List.of(10, 20);

        when(repository.findAllByParamsWithPhaseIds(gameSaveId, seasonId, tournamentId, phaseIds))
                .thenReturn(List.of());

        var result = provider.findAllByParamsWithPhaseIds(gameSaveId, seasonId, tournamentId, phaseIds);

        assertThat(result).isEmpty();
        verify(repository).findAllByParamsWithPhaseIds(gameSaveId, seasonId, tournamentId, phaseIds);
        verifyNoInteractions(mapper);
    }

    @Test
    void findAllByPhaseId_validId_returnsMappedList() {
        // Arrange
        UUID phaseId = UUID.randomUUID();
        SeasonGroupPlayerEntity e1 = mock(SeasonGroupPlayerEntity.class);
        SeasonGroupPlayerEntity e2 = mock(SeasonGroupPlayerEntity.class);
        SeasonGroupPlayer m1 = mock(SeasonGroupPlayer.class);
        SeasonGroupPlayer m2 = mock(SeasonGroupPlayer.class);

        when(repository.findAllByPhaseId(phaseId)).thenReturn(List.of(e1, e2));
        when(mapper.toModel(e1)).thenReturn(m1);
        when(mapper.toModel(e2)).thenReturn(m2);

        // Act
        List<SeasonGroupPlayer> result = provider.findAllByPhaseId(phaseId);

        // Assert
        assertThat(result).containsExactly(m1, m2);
        verify(repository).findAllByPhaseId(phaseId);
        InOrder inOrder = inOrder(mapper);
        inOrder.verify(mapper).toModel(e1);
        inOrder.verify(mapper).toModel(e2);
        verifyNoMoreInteractions(repository, mapper);
    }

    @Test
    void findAllByPhaseId_repositoryReturnsEmpty_returnsEmptyList() {
        // Arrange
        UUID phaseId = UUID.randomUUID();
        when(repository.findAllByPhaseId(phaseId)).thenReturn(List.of());

        // Act
        List<SeasonGroupPlayer> result = provider.findAllByPhaseId(phaseId);

        // Assert
        assertThat(result).isEmpty();
        verify(repository).findAllByPhaseId(phaseId);
        verifyNoInteractions(mapper);
    }

    @Test
    void findAllByPhaseId_nullPhaseId_throwsInvalidQueryParameterException() {
        // Arrange
        // nothing to stub; validation should fail fast

        // Act & Assert
        assertThatThrownBy(() -> provider.findAllByPhaseId(null))
                .isInstanceOf(InvalidQueryParameterException.class);
        verifyNoInteractions(repository, mapper);
    }

    @Test
    void findAllByPhaseId_mapperReturnsNull_returnsListWithNullElement() {
        // Arrange
        UUID phaseId = UUID.randomUUID();
        SeasonGroupPlayerEntity e1 = mock(SeasonGroupPlayerEntity.class);
        when(repository.findAllByPhaseId(phaseId)).thenReturn(List.of(e1));
        when(mapper.toModel(e1)).thenReturn(null);

        // Act
        List<SeasonGroupPlayer> result = provider.findAllByPhaseId(phaseId);

        // Assert
        assertThat(result).hasSize(1);
        assertThat(result.getFirst()).isNull();
        verify(repository).findAllByPhaseId(phaseId);
        verify(mapper).toModel(e1);
        verifyNoMoreInteractions(repository, mapper);
    }

    @Test
    void findByTournamentIdAndContainsPhases_validTournamentAndPhaseIds_returnsMappedList() {
        // Arrange
        UUID tournamentId = UUID.randomUUID();
        List<Integer> phaseIds = List.of(1, 2, 3);
        SeasonGroupPlayerEntity entity = mock(SeasonGroupPlayerEntity.class);
        SeasonGroupPlayer model = mock(SeasonGroupPlayer.class);
        when(repository.findByTournamentIdAndContainsPhaseIds(eq(tournamentId), any(int[].class)))
                .thenReturn(List.of(entity));
        when(mapper.toModel(entity)).thenReturn(model);

        // Act
        List<SeasonGroupPlayer> result = provider.findByTournamentIdAndContainsPhases(tournamentId, phaseIds);

        // Assert
        assertThat(result).containsExactly(model);
        verify(repository).findByTournamentIdAndContainsPhaseIds(eq(tournamentId), any(int[].class));
        verify(mapper).toModel(entity);
    }

    @Test
    void findByTournamentIdAndContainsPhases_noEntities_returnsEmptyList() {
        // Arrange
        UUID tournamentId = UUID.randomUUID();
        List<Integer> phaseIds = List.of(1, 2, 3);
        when(repository.findByTournamentIdAndContainsPhaseIds(eq(tournamentId), any(int[].class)))
                .thenReturn(List.of());

        // Act
        List<SeasonGroupPlayer> result = provider.findByTournamentIdAndContainsPhases(tournamentId, phaseIds);

        // Assert
        assertThat(result).isEmpty();
        verify(repository).findByTournamentIdAndContainsPhaseIds(eq(tournamentId), any(int[].class));
        verifyNoInteractions(mapper);
    }

    @Test
    void findByTournamentIdAndContainsPhases_nullTournamentId_throwsInvalidQueryParameterException() {
        // Arrange
        List<Integer> phaseIds = List.of(1, 2, 3);

        // Act & Assert
        assertThatThrownBy(() -> provider.findByTournamentIdAndContainsPhases(null, phaseIds))
                .isInstanceOf(InvalidQueryParameterException.class);
        verifyNoInteractions(repository, mapper);
    }

    @Test
    void findByTournamentIdAndContainsPhases_nullPhaseIds_throwsInvalidQueryParameterException() {
        // Arrange
        UUID tournamentId = UUID.randomUUID();

        // Act & Assert
        assertThatThrownBy(() -> provider.findByTournamentIdAndContainsPhases(tournamentId, null))
                .isInstanceOf(InvalidQueryParameterException.class);
        verifyNoInteractions(repository, mapper);
    }

    @Test
    void findByTournamentIdAndContainsPhases_emptyPhaseIds_throwsInvalidQueryParameterException() {
        // Arrange
        UUID tournamentId = UUID.randomUUID();
        List<Integer> phaseIds = List.of();

        // Act & Assert
        assertThatThrownBy(() -> provider.findByTournamentIdAndContainsPhases(tournamentId, phaseIds))
                .isInstanceOf(InvalidQueryParameterException.class);
        verifyNoInteractions(repository, mapper);
    }

    @Test
    void findTournamentResultForPlayer_validIds_returnsMappedEntity() {
        // Arrange
        UUID seasonTournamentId = UUID.randomUUID();
        UUID gameSavePlayerId = UUID.randomUUID();
        SeasonGroupPlayerEntity entity = mock(SeasonGroupPlayerEntity.class);
        SeasonGroupPlayer model = mock(SeasonGroupPlayer.class);
        when(repository.findTournamentResultForPlayer(seasonTournamentId, gameSavePlayerId)).thenReturn(Optional.of(entity));
        when(mapper.toModel(entity)).thenReturn(model);

        // Act
        SeasonGroupPlayer result = provider.findTournamentResultForPlayer(seasonTournamentId, gameSavePlayerId);

        // Assert
        assertThat(result).isEqualTo(model);
        verify(repository).findTournamentResultForPlayer(seasonTournamentId, gameSavePlayerId);
        verify(mapper).toModel(entity);
    }

    @Test
    void findTournamentResultForPlayer_noEntityFound_returnsNull() {
        // Arrange
        UUID seasonTournamentId = UUID.randomUUID();
        UUID gameSavePlayerId = UUID.randomUUID();
        when(repository.findTournamentResultForPlayer(seasonTournamentId, gameSavePlayerId)).thenReturn(Optional.empty());

        // Act
        SeasonGroupPlayer result = provider.findTournamentResultForPlayer(seasonTournamentId, gameSavePlayerId);

        // Assert
        assertThat(result).isNull();
        verify(repository).findTournamentResultForPlayer(seasonTournamentId, gameSavePlayerId);
        verifyNoInteractions(mapper);
    }

    @Test
    void findTournamentResultForPlayer_nullSeasonTournamentId_throwsInvalidQueryParameterException() {
        // Arrange
        UUID gameSavePlayerId = UUID.randomUUID();

        // Act & Assert
        assertThatThrownBy(() -> provider.findTournamentResultForPlayer(null, gameSavePlayerId))
                .isInstanceOf(InvalidQueryParameterException.class);
        verifyNoInteractions(repository, mapper);
    }

    @Test
    void findTournamentResultForPlayer_nullGameSavePlayerId_throwsInvalidQueryParameterException() {
        // Arrange
        UUID seasonTournamentId = UUID.randomUUID();

        // Act & Assert
        assertThatThrownBy(() -> provider.findTournamentResultForPlayer(seasonTournamentId, null))
                .isInstanceOf(InvalidQueryParameterException.class);
        verifyNoInteractions(repository, mapper);
    }

    @Test
    void findAllByTournamentId_validId_returnsMappedList() {
        // Arrange
        UUID tournamentId = UUID.randomUUID();
        SeasonGroupPlayerEntity entity = mock(SeasonGroupPlayerEntity.class);
        SeasonGroupPlayer model = mock(SeasonGroupPlayer.class);
        when(repository.findAllByTournamentId(tournamentId)).thenReturn(List.of(entity));
        when(mapper.toModel(entity)).thenReturn(model);

        // Act
        List<SeasonGroupPlayer> result = provider.findAllByTournamentId(tournamentId);

        // Assert
        assertThat(result).containsExactly(model);
        verify(repository).findAllByTournamentId(tournamentId);
        verify(mapper).toModel(entity);
    }

    @Test
    void findAllByTournamentId_noEntities_returnsEmptyList() {
        // Arrange
        UUID tournamentId = UUID.randomUUID();
        when(repository.findAllByTournamentId(tournamentId)).thenReturn(List.of());

        // Act
        List<SeasonGroupPlayer> result = provider.findAllByTournamentId(tournamentId);

        // Assert
        assertThat(result).isEmpty();
        verify(repository).findAllByTournamentId(tournamentId);
        verifyNoInteractions(mapper);
    }

    @Test
    void findAllByTournamentId_nullTournamentId_throwsInvalidQueryParameterException() {
        // Act & Assert
        assertThatThrownBy(() -> provider.findAllByTournamentId(null))
                .isInstanceOf(InvalidQueryParameterException.class);
        verifyNoInteractions(repository, mapper);
    }

    @Test
    void findSwissWinners_validTournamentId_returnsMappedList() {
        // Arrange
        UUID tournamentId = UUID.randomUUID();
        SeasonGroupPlayerEntity entity = mock(SeasonGroupPlayerEntity.class);
        SeasonGroupPlayer model = mock(SeasonGroupPlayer.class);
        when(repository.findSwissWinners(tournamentId)).thenReturn(List.of(entity));
        when(mapper.toModel(entity)).thenReturn(model);

        // Act
        List<SeasonGroupPlayer> result = provider.findSwissWinners(tournamentId);

        // Assert
        assertThat(result).containsExactly(model);
        verify(repository).findSwissWinners(tournamentId);
        verify(mapper).toModel(entity);
    }

    @Test
    void findSwissWinners_validTournamentId_noEntities_returnsEmptyList() {
        // Arrange
        UUID tournamentId = UUID.randomUUID();
        when(repository.findSwissWinners(tournamentId)).thenReturn(List.of());

        // Act
        List<SeasonGroupPlayer> result = provider.findSwissWinners(tournamentId);

        // Assert
        assertThat(result).isEmpty();
        verify(repository).findSwissWinners(tournamentId);
        verifyNoInteractions(mapper);
    }

    @Test
    void findSwissWinners_nullTournamentId_throwsInvalidQueryParameterException() {
        // Act & Assert
        assertThatThrownBy(() -> provider.findSwissWinners(null))
                .isInstanceOf(InvalidQueryParameterException.class);
        verifyNoInteractions(repository, mapper);
    }

    @Test
    void findTopPlayer_validTournamentId_returnsMappedList() {
        UUID tournamentId = UUID.randomUUID();
        SeasonGroupPlayerEntity entity = mock(SeasonGroupPlayerEntity.class);
        SeasonGroupPlayer model = mock(SeasonGroupPlayer.class);
        when(repository.findTopPlayerWithHighestPhase(tournamentId)).thenReturn(List.of(entity));
        when(mapper.toModel(entity)).thenReturn(model);

        List<SeasonGroupPlayer> result = provider.findTopPlayer(tournamentId);

        assertThat(result).containsExactly(model);
        verify(repository).findTopPlayerWithHighestPhase(tournamentId);
        verify(mapper).toModel(entity);
    }

    @Test
    void findTopPlayer_noEntities_returnsEmptyList() {
        UUID tournamentId = UUID.randomUUID();
        when(repository.findTopPlayerWithHighestPhase(tournamentId)).thenReturn(List.of());

        List<SeasonGroupPlayer> result = provider.findTopPlayer(tournamentId);

        assertThat(result).isEmpty();
        verify(repository).findTopPlayerWithHighestPhase(tournamentId);
        verifyNoInteractions(mapper);
    }

    @Test
    void findTopPlayer_nullTournamentId_throwsInvalidQueryParameterException() {
        assertThatThrownBy(() -> provider.findTopPlayer(null))
                .isInstanceOf(InvalidQueryParameterException.class);
        verifyNoInteractions(repository, mapper);
    }

}
