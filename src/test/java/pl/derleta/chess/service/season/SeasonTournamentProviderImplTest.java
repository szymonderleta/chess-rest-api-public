package pl.derleta.chess.service.season;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.derleta.chess.domain.entity.season.SeasonTournamentEntity;
import pl.derleta.chess.domain.model.season.SeasonTournament;
import pl.derleta.chess.exceptions.InvalidQueryParameterException;
import pl.derleta.chess.mapper.season.SeasonTournamentMapper;
import pl.derleta.chess.repository.season.SeasonTournamentRepository;
import pl.derleta.chess.util.StatusUtils;
import pl.derleta.chess.util.tournament.TournamentUtils;

import java.time.Month;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;
import static pl.derleta.chess.exceptions.InvalidQueryParameterException.NULL_SEASON_TOURNAMENT_ID;


@ExtendWith(MockitoExtension.class)
class SeasonTournamentProviderImplTest {

    @Mock
    private SeasonTournamentRepository repository;

    @Mock
    private SeasonTournamentMapper mapper;

    @InjectMocks
    private SeasonTournamentProviderImpl provider;

    @Test
    void findBySeasonId_returnsMappedList_whenEntitiesExist() {
        // Arrange
        UUID seasonId = UUID.randomUUID();
        SeasonTournamentEntity entity = mock(SeasonTournamentEntity.class);
        SeasonTournament model = mock(SeasonTournament.class);
        when(repository.findBySeasonId(seasonId)).thenReturn(List.of(entity));
        when(mapper.toModel(entity)).thenReturn(model);

        // Act
        List<SeasonTournament> result = provider.findBySeasonId(seasonId);

        // Assert
        assertThat(result).containsExactly(model);
        verify(repository).findBySeasonId(seasonId);
        verify(mapper).toModel(entity);
    }

    @Test
    void findBySeasonId_returnsNull_whenNoEntities() {
        // Arrange
        UUID seasonId = UUID.randomUUID();
        when(repository.findBySeasonId(seasonId)).thenReturn(List.of());

        // Act
        List<SeasonTournament> result = provider.findBySeasonId(seasonId);

        // Assert
        assertThat(result).isNull();
    }

    @Test
    void findBySeasonId_throwsException_whenSeasonIdIdIsNull() {
        // Act & Assert
        assertThatThrownBy(() -> provider.findBySeasonId(null))
                .isInstanceOf(RuntimeException.class);
    }

    @Test
    void findUnfinishedByGameSaveIdAndSeasonId_returnsMappedList_whenEntitiesExist() {
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();
        SeasonTournamentEntity entity = mock(SeasonTournamentEntity.class);
        SeasonTournament model = mock(SeasonTournament.class);

        when(repository.findByGameSaveIdAndSeasonIdAndStatusContains(gameSaveId, seasonId, StatusUtils.UNFINISHED_STATUS_IDS))
                .thenReturn(List.of(entity));
        when(mapper.toModel(entity)).thenReturn(model);

        List<SeasonTournament> result = provider.findUnfinishedByGameSaveIdAndSeasonId(gameSaveId, seasonId);

        assertThat(result).containsExactly(model);
        verify(repository).findByGameSaveIdAndSeasonIdAndStatusContains(gameSaveId, seasonId, StatusUtils.UNFINISHED_STATUS_IDS);
        verify(mapper).toModel(entity);
    }

    @Test
    void findUnfinishedByGameSaveIdAndSeasonId_returnsEmptyList_whenNoEntities() {
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();

        when(repository.findByGameSaveIdAndSeasonIdAndStatusContains(gameSaveId, seasonId, StatusUtils.UNFINISHED_STATUS_IDS))
                .thenReturn(List.of());

        List<SeasonTournament> result = provider.findUnfinishedByGameSaveIdAndSeasonId(gameSaveId, seasonId);

        assertThat(result).isEmpty();
    }

    @Test
    void findUnfinishedByGameSaveIdAndSeasonId_throwsException_whenParamsAreNull() {
        assertThatThrownBy(() -> provider.findUnfinishedByGameSaveIdAndSeasonId(null, null))
                .isInstanceOf(RuntimeException.class);
    }

    @Test
    void findByGameSaveIdAndSeasonId_returnsMappedList_whenEntitiesExist() {
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();
        SeasonTournamentEntity entity = mock(SeasonTournamentEntity.class);
        SeasonTournament model = mock(SeasonTournament.class);

        when(repository.findByGameSaveIdAndSeasonId(gameSaveId, seasonId)).thenReturn(List.of(entity));
        when(mapper.toModel(entity)).thenReturn(model);

        List<SeasonTournament> result = provider.findByGameSaveIdAndSeasonId(gameSaveId, seasonId);

        assertThat(result).containsExactly(model);
        verify(repository).findByGameSaveIdAndSeasonId(gameSaveId, seasonId);
        verify(mapper).toModel(entity);
    }

    @Test
    void findByGameSaveIdAndSeasonId_returnsEmptyList_whenNoEntities() {
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();

        when(repository.findByGameSaveIdAndSeasonId(gameSaveId, seasonId)).thenReturn(List.of());

        List<SeasonTournament> result = provider.findByGameSaveIdAndSeasonId(gameSaveId, seasonId);

        assertThat(result).isEmpty();
    }

    @Test
    void findByGameSaveIdAndSeasonId_throwsException_whenParamsAreNull() {
        assertThatThrownBy(() -> provider.findByGameSaveIdAndSeasonId(null, null))
                .isInstanceOf(RuntimeException.class);
    }

    @Test
    void findTournamentsStartsInMonth_monthNotInMap_returnsEmptyList() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();
        // Use a month that is not present in the map
        Month month = Month.APRIL;

        // Act
        List<SeasonTournament> result = provider.findTournamentsStartsInMonth(gameSaveId, seasonId, month);

        // Assert
        assertThat(result).isEmpty();
        // The repository should not be called if there are no tournament IDs for the month
        verifyNoInteractions(repository);
    }

    @Test
    void findTournamentsStartsInMonth_emptyIds_returnsEmptyList() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();
        Month month = Month.FEBRUARY;
        try (var mocked = mockStatic(TournamentUtils.class)) {
            mocked.when(() -> TournamentUtils.MONTHS_TO_TOURNAMENTS_STARTS.get(month)).thenReturn(List.of());

            // Act
            List<SeasonTournament> result = provider.findTournamentsStartsInMonth(gameSaveId, seasonId, month);

            // Assert
            assertThat(result).isEmpty();
        }
    }

    @Test
    void findTournamentsStartsInMonth_monthWithIds_returnsMappedList() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();
        Month month = Month.JANUARY;
        List<Integer> ids = TournamentUtils.MONTHS_TO_TOURNAMENTS_STARTS.get(month);
        int[] arrayIds = ids.stream().mapToInt(Integer::intValue).toArray();
        SeasonTournamentEntity entity = mock(SeasonTournamentEntity.class);
        SeasonTournament model = mock(SeasonTournament.class);

        when(repository.findBySeasonIdAndTournamentId(gameSaveId, seasonId, arrayIds)).thenReturn(List.of(entity));
        when(mapper.toModel(entity)).thenReturn(model);

        // Act
        List<SeasonTournament> result = provider.findTournamentsStartsInMonth(gameSaveId, seasonId, month);

        // Assert
        assertThat(result).containsExactly(model);
        verify(repository).findBySeasonIdAndTournamentId(gameSaveId, seasonId, arrayIds);
        verify(mapper).toModel(entity);
    }

    @Test
    void findTournamentsStartsInMonth_nullMonth_throwsException() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();

        // Act & Assert
        assertThatThrownBy(() -> provider.findTournamentsStartsInMonth(gameSaveId, seasonId, null))
                .isInstanceOf(RuntimeException.class);
    }

    @Test
    void findTournamentsStartsInMonth_nullGameSaveIdOrSeasonId_throwsException() {
        // Act & Assert
        assertThatThrownBy(() -> provider.findTournamentsStartsInMonth(null, null, Month.JANUARY))
                .isInstanceOf(RuntimeException.class);
    }


    @Test
    void findById_withValidIdAndEntityExists_returnsMappedModel() {
        // Arrange
        UUID id = UUID.randomUUID();
        SeasonTournamentEntity entity = mock(SeasonTournamentEntity.class);
        SeasonTournament model = mock(SeasonTournament.class);

        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(mapper.toModel(entity)).thenReturn(model);

        // Act
        SeasonTournament result = provider.findById(id);

        // Assert
        assertThat(result).isEqualTo(model);
        verify(repository).findById(id);
        verify(mapper).toModel(entity);
    }

    @Test
    void findById_withValidIdAndEntityDoesNotExist_returnsNull() {
        // Arrange
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.empty());

        // Act
        SeasonTournament result = provider.findById(id);

        // Assert
        assertThat(result).isNull();
        verify(repository).findById(id);
        verifyNoInteractions(mapper);
    }

    @Test
    void findById_withNullId_throwsException() {
        // Arrange
        // No arrangement needed

        // Act & Assert
        assertThatThrownBy(() -> provider.findById(null))
                .isInstanceOf(InvalidQueryParameterException.class)
                .hasMessage(NULL_SEASON_TOURNAMENT_ID);

        verifyNoInteractions(repository, mapper);
    }

}
