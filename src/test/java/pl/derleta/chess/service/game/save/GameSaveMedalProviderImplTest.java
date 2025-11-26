package pl.derleta.chess.service.game.save;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.derleta.chess.domain.entity.game.save.GameSaveMedalEntity;
import pl.derleta.chess.domain.model.game.save.GameSaveMedal;
import pl.derleta.chess.exceptions.InvalidQueryParameterException;
import pl.derleta.chess.mapper.game.save.GameSaveMedalMapper;
import pl.derleta.chess.repository.game.save.GameSaveMedalRepository;
import pl.derleta.chess.util.tournament.MedalUtils;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;
import static pl.derleta.chess.exceptions.InvalidQueryParameterException.NULL_GAME_SAVE_PLAYER_ID;


@ExtendWith(MockitoExtension.class)
class GameSaveMedalProviderImplTest {

    @Mock
    private GameSaveMedalRepository repository;

    @Mock
    private GameSaveMedalMapper mapper;

    @InjectMocks
    private GameSaveMedalProviderImpl provider;

    private UUID gameSaveId;
    private UUID seasonId;
    private UUID gameSavePlayerId;
    private GameSaveMedalEntity entity;
    private GameSaveMedal model;

    @BeforeEach
    void setUp() {
        gameSaveId = UUID.randomUUID();
        seasonId = UUID.randomUUID();
        gameSavePlayerId = UUID.randomUUID();
        entity = mock(GameSaveMedalEntity.class);
        model = mock(GameSaveMedal.class);
    }

    @Test
    void findByGameSaveIdAndSeasonIdAndGameSavePlayerId_dataExists_shouldReturnMappedList() {
        when(repository.findByGameSaveIdAndSeasonIdAndPlayerId(gameSaveId, seasonId, gameSavePlayerId))
                .thenReturn(List.of(entity));
        when(mapper.toModel(entity)).thenReturn(model);

        List<GameSaveMedal> result = provider.findByGameSaveIdAndSeasonIdAndGameSavePlayerId(gameSaveId, seasonId, gameSavePlayerId);

        assertThat(result).containsExactly(model);
        verify(repository).findByGameSaveIdAndSeasonIdAndPlayerId(gameSaveId, seasonId, gameSavePlayerId);
        verify(mapper).toModel(entity);
    }

    @Test
    void findByGameSaveIdAndSeasonIdAndGameSavePlayerId_noDataExists_shouldReturnEmptyList() {
        when(repository.findByGameSaveIdAndSeasonIdAndPlayerId(gameSaveId, seasonId, gameSavePlayerId))
                .thenReturn(List.of());

        List<GameSaveMedal> result = provider.findByGameSaveIdAndSeasonIdAndGameSavePlayerId(gameSaveId, seasonId, gameSavePlayerId);

        assertThat(result).isEmpty();
        verify(repository).findByGameSaveIdAndSeasonIdAndPlayerId(gameSaveId, seasonId, gameSavePlayerId);
        verifyNoInteractions(mapper);
    }

    @Test
    void findByGameSaveIdAndSeasonIdAndGameSavePlayerId_gameSavePlayerIdIsNull_shouldThrowException() {
        InvalidQueryParameterException exception = assertThrows(
                InvalidQueryParameterException.class,
                () -> provider.findByGameSaveIdAndSeasonIdAndGameSavePlayerId(gameSaveId, seasonId, null)
        );
        assertThat(exception).hasMessage(NULL_GAME_SAVE_PLAYER_ID);
        verifyNoInteractions(repository, mapper);
    }


    @Test
    void findByGameSaveIdAndSeasonIdAndTournamentIds_ValidData_ReturnsMappedList() {
        // Arrange
        List<Integer> tournamentIds = List.of(1, 2);
        when(repository.findByGameSaveIdAndSeasonIdAndTournamentIds(gameSaveId, seasonId, tournamentIds))
                .thenReturn(List.of(entity));
        when(mapper.toModel(entity)).thenReturn(model);

        // Act
        List<GameSaveMedal> result = provider.findByGameSaveIdAndSeasonIdAndTournamentIds(gameSaveId, seasonId, tournamentIds);

        // Assert
        assertThat(result).containsExactly(model);
        verify(repository).findByGameSaveIdAndSeasonIdAndTournamentIds(gameSaveId, seasonId, tournamentIds);
        verify(mapper).toModel(entity);
    }

    @Test
    void findByGameSaveIdAndSeasonIdAndTournamentIds_EmptyTournamentIds_ReturnsEmptyList() {
        // Arrange
        List<Integer> tournamentIds = List.of();

        // Act
        List<GameSaveMedal> result = provider.findByGameSaveIdAndSeasonIdAndTournamentIds(gameSaveId, seasonId, tournamentIds);

        // Assert
        assertThat(result).isEmpty();
        verifyNoInteractions(repository, mapper);
    }

    @Test
    void findByGameSaveIdAndSeasonIdAndTournamentIds_NoData_ReturnsEmptyList() {
        // Arrange
        List<Integer> tournamentIds = List.of(1, 2);
        when(repository.findByGameSaveIdAndSeasonIdAndTournamentIds(gameSaveId, seasonId, tournamentIds))
                .thenReturn(List.of());

        // Act
        List<GameSaveMedal> result = provider.findByGameSaveIdAndSeasonIdAndTournamentIds(gameSaveId, seasonId, tournamentIds);

        // Assert
        assertThat(result).isEmpty();
        verify(repository).findByGameSaveIdAndSeasonIdAndTournamentIds(gameSaveId, seasonId, tournamentIds);
        verifyNoInteractions(mapper);
    }

    @Test
    void findByGameSaveIdAndSeasonIdAndTournamentIds_NullGameSaveId_ThrowsException() {
        // Arrange
        List<Integer> tournamentIds = List.of(1);

        // Act & Assert
        assertThrows(InvalidQueryParameterException.class,
                () -> provider.findByGameSaveIdAndSeasonIdAndTournamentIds(null, seasonId, tournamentIds));
        verifyNoInteractions(repository, mapper);
    }

    @Test
    void findByGameSaveIdAndSeasonIdAndTournamentIds_NullSeasonId_ThrowsException() {
        // Arrange
        List<Integer> tournamentIds = List.of(1);

        // Act & Assert
        assertThrows(InvalidQueryParameterException.class,
                () -> provider.findByGameSaveIdAndSeasonIdAndTournamentIds(gameSaveId, null, tournamentIds));
        verifyNoInteractions(repository, mapper);
    }


    @Test
    void findByGameSaveIdAndPlayerIdAndYear_validParams_returnsMappedList() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();
        int year = 2024;
        GameSaveMedalEntity entity = mock(GameSaveMedalEntity.class);
        GameSaveMedal model = mock(GameSaveMedal.class);
        when(repository.findByGameSaveIdAndPlayerIdAndYear(gameSaveId, playerId, year)).thenReturn(List.of(entity));
        when(mapper.toModel(entity)).thenReturn(model);

        // Act
        List<GameSaveMedal> result = provider.findByGameSaveIdAndPlayerIdAndYear(gameSaveId, playerId, year);

        // Assert
        assertThat(result).containsExactly(model);
        verify(repository).findByGameSaveIdAndPlayerIdAndYear(gameSaveId, playerId, year);
        verify(mapper).toModel(entity);
    }

    @Test
    void findByGameSaveIdAndPlayerIdAndYear_noData_returnsEmptyList() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();
        int year = 2024;
        when(repository.findByGameSaveIdAndPlayerIdAndYear(gameSaveId, playerId, year)).thenReturn(List.of());

        // Act
        List<GameSaveMedal> result = provider.findByGameSaveIdAndPlayerIdAndYear(gameSaveId, playerId, year);

        // Assert
        assertThat(result).isEmpty();
        verify(repository).findByGameSaveIdAndPlayerIdAndYear(gameSaveId, playerId, year);
        verifyNoInteractions(mapper);
    }

    @Test
    void findByGameSaveIdAndPlayerIdAndYear_nullGameSaveId_throwsException() {
        // Act & Assert
        UUID playerId = UUID.randomUUID();
        int year = 2024;
        assertThrows(InvalidQueryParameterException.class,
                () -> provider.findByGameSaveIdAndPlayerIdAndYear(null, playerId, year));
        verifyNoInteractions(repository, mapper);
    }

    @Test
    void findByGameSaveIdAndPlayerIdAndYear_nullPlayerId_throwsException() {
        // Act & Assert
        UUID gameSaveId = UUID.randomUUID();
        int year = 2024;
        assertThrows(InvalidQueryParameterException.class,
                () -> provider.findByGameSaveIdAndPlayerIdAndYear(gameSaveId, null, year));
        verifyNoInteractions(repository, mapper);
    }

    @Test
    void getAchievementCandidates_validParameters_returnsMappedList() {
        // Arrange
        when(repository.findAllMedalsFromTopMedalOwnersInSeason(gameSaveId, seasonId, MedalUtils.GOLD_TROPHY_ID))
                .thenReturn(List.of(entity));
        when(mapper.toModel(entity)).thenReturn(model);

        // Act
        List<GameSaveMedal> result = provider.getAchievementCandidates(gameSaveId, seasonId);

        // Assert
        assertThat(result).containsExactly(model);
        verify(repository).findAllMedalsFromTopMedalOwnersInSeason(gameSaveId, seasonId, MedalUtils.GOLD_TROPHY_ID);
        verify(mapper).toModel(entity);
    }

    @Test
    void getAchievementCandidates_noDataExists_returnsEmptyList() {
        // Arrange
        when(repository.findAllMedalsFromTopMedalOwnersInSeason(gameSaveId, seasonId, MedalUtils.GOLD_TROPHY_ID))
                .thenReturn(List.of());

        // Act
        List<GameSaveMedal> result = provider.getAchievementCandidates(gameSaveId, seasonId);

        // Assert
        assertThat(result).isEmpty();
        verify(repository).findAllMedalsFromTopMedalOwnersInSeason(gameSaveId, seasonId, MedalUtils.GOLD_TROPHY_ID);
        verifyNoInteractions(mapper);
    }

    @Test
    void getAchievementCandidates_nullGameSaveId_throwsException() {
        // Act & Assert
        assertThrows(InvalidQueryParameterException.class,
                () -> provider.getAchievementCandidates(null, seasonId));
        verifyNoInteractions(repository, mapper);
    }

    @Test
    void getAchievementCandidates_nullSeasonId_throwsException() {
        // Act & Assert
        assertThrows(InvalidQueryParameterException.class,
                () -> provider.getAchievementCandidates(gameSaveId, null));
        verifyNoInteractions(repository, mapper);
    }

    @Test
    void getAchievementCandidates_multipleEntities_returnsMappedList() {
        // Arrange
        GameSaveMedalEntity entity2 = mock(GameSaveMedalEntity.class);
        GameSaveMedal model2 = mock(GameSaveMedal.class);
        when(repository.findAllMedalsFromTopMedalOwnersInSeason(gameSaveId, seasonId, MedalUtils.GOLD_TROPHY_ID))
                .thenReturn(List.of(entity, entity2));
        when(mapper.toModel(entity)).thenReturn(model);
        when(mapper.toModel(entity2)).thenReturn(model2);

        // Act
        List<GameSaveMedal> result = provider.getAchievementCandidates(gameSaveId, seasonId);

        // Assert
        assertThat(result).containsExactly(model, model2);
        verify(repository).findAllMedalsFromTopMedalOwnersInSeason(gameSaveId, seasonId, MedalUtils.GOLD_TROPHY_ID);
        verify(mapper).toModel(entity);
        verify(mapper).toModel(entity2);
    }
}
