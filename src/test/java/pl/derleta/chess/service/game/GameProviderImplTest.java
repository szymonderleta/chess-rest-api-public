package pl.derleta.chess.service.game;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import pl.derleta.chess.domain.entity.dbenum.game.GameResultEntity;
import pl.derleta.chess.domain.entity.dbenum.game.GameScoreTypeEntity;
import pl.derleta.chess.domain.entity.game.GameEntity;
import pl.derleta.chess.domain.entity.game.GameScoreEntity;
import pl.derleta.chess.domain.entity.game.save.GameSavePlayerEntity;
import pl.derleta.chess.domain.model.game.Game;
import pl.derleta.chess.exceptions.InvalidPaginationParametersException;
import pl.derleta.chess.exceptions.InvalidQueryParameterException;
import pl.derleta.chess.mapper.game.GameMapper;
import pl.derleta.chess.repository.game.GameRepository;
import pl.derleta.chess.util.StatusUtils;
import pl.derleta.chess.util.tournament.TournamentUtils;

import java.sql.Date;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class GameProviderImplTest {

    private static final int WIN_RESULT_ID = 1;

    @Mock
    private GameRepository repository;

    @Mock
    private GameMapper mapper;

    @InjectMocks
    private GameProviderImpl provider;


    @Test
    void findFinishedByGameSaveIdAndPlayerId_shouldCallRepositoryAndMapper() {
        UUID gameSaveId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();
        int page = 0;
        int size = 10;
        GameEntity entity = mock(GameEntity.class);
        Game model = mock(Game.class);

        Page<GameEntity> entities = new PageImpl<>(List.of(entity));
        when(repository.findGamesByGameSaveIdAndPlayerIdAndStatus(eq(gameSaveId), eq(playerId), eq(4), any(Pageable.class)))
                .thenReturn(entities);
        when(mapper.toModel(entity)).thenReturn(model);

        Page<Game> result = provider.findFinishedByGameSaveIdAndPlayerId(gameSaveId, playerId, page, size);

        assertThat(result.getContent()).containsExactly(model);

        verify(repository).findGamesByGameSaveIdAndPlayerIdAndStatus(eq(gameSaveId), eq(playerId), eq(4), any(Pageable.class));
        verify(mapper).toModel(entity);
    }

    @Test
    void findFinishedByGameSaveIdAndPlayerId_shouldThrowExceptionForInvalidParameters() {
        UUID playerId = UUID.randomUUID();
        int page = 0;
        int size = 10;

        assertThatThrownBy(() -> provider.findFinishedByGameSaveIdAndPlayerId(null, playerId, page, size))
                .isInstanceOf(InvalidQueryParameterException.class);
    }

    @Test
    void findFinishedByGameSaveIdAndPlayerId_shouldThrowExceptionForNullPlayerId() {
        UUID gameSaveId = UUID.randomUUID();
        int page = 0;
        int size = 10;

        assertThatThrownBy(() -> provider.findFinishedByGameSaveIdAndPlayerId(gameSaveId, null, page, size))
                .isInstanceOf(InvalidQueryParameterException.class);
    }

    @Test
    void findFinishedByGameSaveIdAndPlayerId_shouldThrowExceptionForNullPage() {
        UUID gameSaveId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();
        int size = 10;

        assertThatThrownBy(() -> provider.findFinishedByGameSaveIdAndPlayerId(gameSaveId, playerId, null, size))
                .isInstanceOf(InvalidPaginationParametersException.class);
    }

    @Test
    void findFinishedByGameSaveIdAndPlayerId_shouldThrowExceptionForNullSize() {
        UUID gameSaveId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();
        int page = 0;

        assertThatThrownBy(() -> provider.findFinishedByGameSaveIdAndPlayerId(gameSaveId, playerId, page, null))
                .isInstanceOf(InvalidPaginationParametersException.class);
    }

    @Test
    void findByGameSaveIdAndPlayerIdAndDateBetween_validParameters_returnsMappedGames() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();
        Date startDate = Date.valueOf("2023-01-01");
        Date endDate = Date.valueOf("2023-12-31");
        GameEntity entity = mock(GameEntity.class);
        Game model = mock(Game.class);

        when(repository.findByGameSaveIdAndPlayerIdAndDateBetween(gameSaveId, playerId, startDate, endDate))
                .thenReturn(List.of(entity));
        when(mapper.toModel(entity)).thenReturn(model);

        // Act
        List<Game> result = provider.findByGameSaveIdAndPlayerIdAndDateBetween(gameSaveId, playerId, startDate, endDate);

        // Assert
        assertThat(result).containsExactly(model);
        verify(repository).findByGameSaveIdAndPlayerIdAndDateBetween(gameSaveId, playerId, startDate, endDate);
        verify(mapper).toModel(entity);
    }

    @Test
    void findByGameSaveIdAndPlayerIdAndDateBetween_noGames_returnsEmptyList() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();
        Date startDate = Date.valueOf("2023-01-01");
        Date endDate = Date.valueOf("2023-12-31");

        when(repository.findByGameSaveIdAndPlayerIdAndDateBetween(gameSaveId, playerId, startDate, endDate))
                .thenReturn(List.of());

        // Act
        List<Game> result = provider.findByGameSaveIdAndPlayerIdAndDateBetween(gameSaveId, playerId, startDate, endDate);

        // Assert
        assertThat(result).isEmpty();
        verify(repository).findByGameSaveIdAndPlayerIdAndDateBetween(gameSaveId, playerId, startDate, endDate);
        verifyNoInteractions(mapper);
    }

    @Test
    void findByGameSaveIdAndPlayerIdAndDateBetween_invalidParameters_throwsException() {
        // Arrange
        UUID playerId = UUID.randomUUID();
        Date startDate = Date.valueOf("2023-01-01");
        Date endDate = Date.valueOf("2023-12-31");

        // Act & Assert
        assertThatThrownBy(() -> provider.findByGameSaveIdAndPlayerIdAndDateBetween(null, playerId, startDate, endDate))
                .isInstanceOf(InvalidQueryParameterException.class);
        verifyNoInteractions(repository, mapper);
    }

    @Test
    void findUnfinishedByGameSaveIdAndSeasonId_validParameters_returnsMappedGames() {
        // arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();
        GameEntity entity = mock(GameEntity.class);
        Game model = mock(Game.class);

        when(repository.findByGameSaveIdAndSeasonIdAndStatusContains(gameSaveId, seasonId, new int[]{1, 2}))
                .thenReturn(List.of(entity));
        when(mapper.toModel(entity)).thenReturn(model);

        // act
        List<Game> result = provider.findUnfinishedByGameSaveIdAndSeasonId(gameSaveId, seasonId);

        // assert
        assertThat(result).containsExactly(model);
        verify(repository).findByGameSaveIdAndSeasonIdAndStatusContains(gameSaveId, seasonId, new int[]{1, 2});
        verify(mapper).toModel(entity);
    }

    @Test
    void findUnfinishedByGameSaveIdAndSeasonId_noGames_returnsEmptyList() {
        // arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();

        when(repository.findByGameSaveIdAndSeasonIdAndStatusContains(gameSaveId, seasonId, new int[]{1, 2}))
                .thenReturn(List.of());

        // act
        List<Game> result = provider.findUnfinishedByGameSaveIdAndSeasonId(gameSaveId, seasonId);

        // assert
        assertThat(result).isEmpty();
        verify(repository).findByGameSaveIdAndSeasonIdAndStatusContains(gameSaveId, seasonId, new int[]{1, 2});
        verifyNoInteractions(mapper);
    }

    @Test
    void findUnfinishedByGameSaveIdAndSeasonId_invalidParameters_throwsException() {
        // arrange
        UUID seasonId = UUID.randomUUID();

        // act and assert
        assertThatThrownBy(() -> provider.findUnfinishedByGameSaveIdAndSeasonId(null, seasonId))
                .isInstanceOf(InvalidQueryParameterException.class);
        verifyNoInteractions(repository, mapper);
    }

    @Test
    void countGamesAgainstGrandMastersInSeason_validParams_callsRepositoryAndReturnsResult() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();
        List<Integer> grandMasterTitles = List.of(1, 5);

        when(repository.countGamesAgainstChessTitlesOwnersInSeason(gameSaveId, seasonId, playerId, grandMasterTitles))
                .thenReturn(3);

        // Act
        int result = provider.countGamesAgainstGrandMastersInSeason(gameSaveId, seasonId, playerId);

        // Assert
        assertThat(result).isEqualTo(3);
        verify(repository).countGamesAgainstChessTitlesOwnersInSeason(gameSaveId, seasonId, playerId, grandMasterTitles);
    }

    @Test
    void countGamesAgainstGrandMastersInSeason_invalidParams_throwsException() {
        // Arrange
        UUID seasonId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();

        // Act & Assert
        assertThatThrownBy(() -> provider.countGamesAgainstGrandMastersInSeason(null, seasonId, playerId))
                .isInstanceOf(InvalidQueryParameterException.class);
        verifyNoInteractions(repository);
    }

    @Test
    void countSwissWinsInSeason_validParams_callsRepositoryAndReturnsResult() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();
        int expectedCount = 4;
        when(repository.countTournamentsWinsInSeason(gameSaveId, seasonId, playerId, TournamentUtils.SWISS_TOURNAMENT_TYPE_IDS))
                .thenReturn(expectedCount);

        // Act
        int result = provider.countSwissWinsInSeason(gameSaveId, seasonId, playerId);

        // Assert
        assertThat(result).isEqualTo(expectedCount);
        verify(repository).countTournamentsWinsInSeason(gameSaveId, seasonId, playerId, TournamentUtils.SWISS_TOURNAMENT_TYPE_IDS);
    }

    @Test
    void countSwissWinsInSeason_invalidParams_throwsException() {
        // Arrange
        UUID seasonId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();

        // Act & Assert
        assertThatThrownBy(() -> provider.countSwissWinsInSeason(null, seasonId, playerId))
                .isInstanceOf(InvalidQueryParameterException.class);
        verifyNoInteractions(repository);
    }

    @Test
    void findUnfinishedByGameSaveIdAndTournamentId_validParameters_returnsMappedGames() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID tournamentId = UUID.randomUUID();
        GameEntity entity = mock(GameEntity.class);
        Game model = mock(Game.class);

        when(repository.findByGameSaveIdAndTournamentIdAndStatusContains(gameSaveId, tournamentId, StatusUtils.UNFINISHED_STATUS_IDS))
                .thenReturn(List.of(entity));
        when(mapper.toModel(entity)).thenReturn(model);

        // Act
        List<Game> result = provider.findUnfinishedByGameSaveIdAndTournamentId(gameSaveId, tournamentId);

        // Assert
        assertThat(result).containsExactly(model);
        verify(repository).findByGameSaveIdAndTournamentIdAndStatusContains(gameSaveId, tournamentId, StatusUtils.UNFINISHED_STATUS_IDS);
        verify(mapper).toModel(entity);
    }

    @Test
    void findUnfinishedByGameSaveIdAndTournamentId_noGames_returnsEmptyList() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID tournamentId = UUID.randomUUID();

        when(repository.findByGameSaveIdAndTournamentIdAndStatusContains(gameSaveId, tournamentId, StatusUtils.UNFINISHED_STATUS_IDS))
                .thenReturn(List.of());

        // Act
        List<Game> result = provider.findUnfinishedByGameSaveIdAndTournamentId(gameSaveId, tournamentId);

        // Assert
        assertThat(result).isEmpty();
        verify(repository).findByGameSaveIdAndTournamentIdAndStatusContains(gameSaveId, tournamentId, StatusUtils.UNFINISHED_STATUS_IDS);
        verifyNoInteractions(mapper);
    }

    @Test
    void findUnfinishedByGameSaveIdAndTournamentId_nullGameSaveId_throwsException() {
        // Arrange
        UUID tournamentId = UUID.randomUUID();

        // Act & Assert
        assertThatThrownBy(() -> provider.findUnfinishedByGameSaveIdAndTournamentId(null, tournamentId))
                .isInstanceOf(InvalidQueryParameterException.class);
        verifyNoInteractions(repository, mapper);
    }

    @Test
    void findUnfinishedByGameSaveIdAndTournamentId_nullTournamentId_throwsException() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();

        // Act & Assert
        assertThatThrownBy(() -> provider.findUnfinishedByGameSaveIdAndTournamentId(gameSaveId, null))
                .isInstanceOf(InvalidQueryParameterException.class);
        verifyNoInteractions(repository, mapper);
    }

    @Test
    void findUnfinishedByGameSaveIdAndTournamentId_multipleGames_returnsMappedGames() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID tournamentId = UUID.randomUUID();
        GameEntity entity1 = mock(GameEntity.class);
        GameEntity entity2 = mock(GameEntity.class);
        Game model1 = mock(Game.class);
        Game model2 = mock(Game.class);

        when(repository.findByGameSaveIdAndTournamentIdAndStatusContains(gameSaveId, tournamentId, StatusUtils.UNFINISHED_STATUS_IDS))
                .thenReturn(List.of(entity1, entity2));
        when(mapper.toModel(entity1)).thenReturn(model1);
        when(mapper.toModel(entity2)).thenReturn(model2);

        // Act
        List<Game> result = provider.findUnfinishedByGameSaveIdAndTournamentId(gameSaveId, tournamentId);

        // Assert
        assertThat(result).containsExactly(model1, model2);
        verify(repository).findByGameSaveIdAndTournamentIdAndStatusContains(gameSaveId, tournamentId, StatusUtils.UNFINISHED_STATUS_IDS);
        verify(mapper).toModel(entity1);
        verify(mapper).toModel(entity2);
    }


    @Test
    void findGamesInYearMonthFromDate_validParams_gamesFound() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        Date date = Date.valueOf("2023-01-15");
        GameEntity entity = mock(GameEntity.class);
        Game model = mock(Game.class);

        when(repository.findByGameSaveIdAndDateBetween(eq(gameSaveId), any(Date.class), any(Date.class)))
                .thenReturn(List.of(entity));
        when(mapper.toModel(entity)).thenReturn(model);

        // Act
        List<Game> result = provider.findGamesInYearMonthFromDate(gameSaveId, date);

        // Assert
        assertThat(result).containsExactly(model);
        verify(repository).findByGameSaveIdAndDateBetween(eq(gameSaveId), eq(Date.valueOf("2023-01-01")), eq(Date.valueOf("2023-01-31")));
        verify(mapper).toModel(entity);
    }

    @Test
    void findGamesInYearMonthFromDate_validParams_noGamesFound() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        Date date = Date.valueOf("2023-02-10");

        when(repository.findByGameSaveIdAndDateBetween(eq(gameSaveId), any(Date.class), any(Date.class)))
                .thenReturn(List.of());

        // Act
        List<Game> result = provider.findGamesInYearMonthFromDate(gameSaveId, date);

        // Assert
        assertThat(result).isEmpty();
        verify(repository).findByGameSaveIdAndDateBetween(eq(gameSaveId), eq(Date.valueOf("2023-02-01")), eq(Date.valueOf("2023-02-28")));
        verifyNoInteractions(mapper);
    }

    @Test
    void findGamesInYearMonthFromDate_nullGameSaveId_throwsException() {
        // Arrange
        Date date = Date.valueOf("2023-01-15");

        // Act & Assert
        assertThatThrownBy(() -> provider.findGamesInYearMonthFromDate(null, date))
                .isInstanceOf(InvalidQueryParameterException.class);
        verifyNoInteractions(repository, mapper);
    }

    @Test
    void findGamesInYearMonthFromDate_nullDate_throwsException() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();

        // Act & Assert
        assertThatThrownBy(() -> provider.findGamesInYearMonthFromDate(gameSaveId, null))
                .isInstanceOf(InvalidQueryParameterException.class);
        verifyNoInteractions(repository, mapper);
    }

    @Test
    void findMostBlackWinGamesPlayer_validParameters_returnsListOfGames() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();
        GameEntity entity1 = mock(GameEntity.class);
        GameEntity entity2 = mock(GameEntity.class);
        Game game1 = mock(Game.class);
        Game game2 = mock(Game.class);

        when(repository.findMostBlackWinsGamesPlayers(gameSaveId, seasonId))
                .thenReturn(List.of(entity1, entity2));
        when(mapper.toModel(entity1)).thenReturn(game1);
        when(mapper.toModel(entity2)).thenReturn(game2);

        // Act
        List<Game> result = provider.findMostBlackWinGamesPlayer(gameSaveId, seasonId);

        // Assert
        assertThat(result).containsExactly(game1, game2);
        verify(repository).findMostBlackWinsGamesPlayers(gameSaveId, seasonId);
        verify(mapper).toModel(entity1);
        verify(mapper).toModel(entity2);
    }

    @Test
    void findMostBlackWinGamesPlayer_noGamesFound_returnsEmptyList() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();

        when(repository.findMostBlackWinsGamesPlayers(gameSaveId, seasonId))
                .thenReturn(List.of());

        // Act
        List<Game> result = provider.findMostBlackWinGamesPlayer(gameSaveId, seasonId);

        // Assert
        assertThat(result).isEmpty();
        verify(repository).findMostBlackWinsGamesPlayers(gameSaveId, seasonId);
        verifyNoInteractions(mapper);
    }

    @Test
    void findMostBlackWinGamesPlayer_nullGameSaveId_throwsException() {
        // Arrange
        UUID seasonId = UUID.randomUUID();

        // Act & Assert
        assertThatThrownBy(() -> provider.findMostBlackWinGamesPlayer(null, seasonId))
                .isInstanceOf(InvalidQueryParameterException.class);
        verifyNoInteractions(repository, mapper);
    }

    @Test
    void findMostBlackWinGamesPlayer_nullSeasonId_throwsException() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();

        // Act & Assert
        assertThatThrownBy(() -> provider.findMostBlackWinGamesPlayer(gameSaveId, null))
                .isInstanceOf(InvalidQueryParameterException.class);
        verifyNoInteractions(repository, mapper);
    }

    @Test
    void findMostBlackWinGamesPlayer_bothParametersNull_throwsException() {
        // Act & Assert
        assertThatThrownBy(() -> provider.findMostBlackWinGamesPlayer(null, null))
                .isInstanceOf(InvalidQueryParameterException.class);
        verifyNoInteractions(repository, mapper);
    }

    @Test
    void findMostBlackWinGamesPlayer_singleGame_returnsListWithOneGame() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();
        GameEntity entity = mock(GameEntity.class);
        Game game = mock(Game.class);

        when(repository.findMostBlackWinsGamesPlayers(gameSaveId, seasonId))
                .thenReturn(List.of(entity));
        when(mapper.toModel(entity)).thenReturn(game);

        // Act
        List<Game> result = provider.findMostBlackWinGamesPlayer(gameSaveId, seasonId);

        // Assert
        assertThat(result).hasSize(1);
        assertThat(result).containsExactly(game);
        verify(repository).findMostBlackWinsGamesPlayers(gameSaveId, seasonId);
        verify(mapper).toModel(entity);
    }

    @Test
    void findMostCheckmateWinGamesPlayer_validParameters_returnsListOfGames() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();

        GameEntity entity1 = createMockGameEntityWithWhiteWin(playerId);
        GameEntity entity2 = createMockGameEntityWithWhiteWin(playerId);
        Game game1 = mock(Game.class);
        Game game2 = mock(Game.class);

        when(repository.findCheckmateWinsGames(gameSaveId, seasonId))
                .thenReturn(List.of(entity1, entity2));
        when(mapper.toModel(entity1)).thenReturn(game1);
        when(mapper.toModel(entity2)).thenReturn(game2);

        // Act
        List<Game> result = provider.findMostCheckmateWinGamesPlayer(gameSaveId, seasonId);

        // Assert
        assertThat(result).hasSize(2);
        assertThat(result).containsExactlyInAnyOrder(game1, game2);
        verify(repository).findCheckmateWinsGames(gameSaveId, seasonId);
        verify(mapper).toModel(entity1);
        verify(mapper).toModel(entity2);
    }

    @Test
    void findMostCheckmateWinGamesPlayer_noGamesFound_returnsEmptyList() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();

        when(repository.findCheckmateWinsGames(gameSaveId, seasonId))
                .thenReturn(List.of());

        // Act
        List<Game> result = provider.findMostCheckmateWinGamesPlayer(gameSaveId, seasonId);

        // Assert
        assertThat(result).isEmpty();
        verify(repository).findCheckmateWinsGames(gameSaveId, seasonId);
        verifyNoInteractions(mapper);
    }

    @Test
    void findMostCheckmateWinGamesPlayer_nullGameSaveId_throwsException() {
        // Arrange
        UUID seasonId = UUID.randomUUID();

        // Act & Assert
        assertThatThrownBy(() -> provider.findMostCheckmateWinGamesPlayer(null, seasonId))
                .isInstanceOf(InvalidQueryParameterException.class);
        verifyNoInteractions(repository, mapper);
    }

    @Test
    void findMostCheckmateWinGamesPlayer_nullSeasonId_throwsException() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();

        // Act & Assert
        assertThatThrownBy(() -> provider.findMostCheckmateWinGamesPlayer(gameSaveId, null))
                .isInstanceOf(InvalidQueryParameterException.class);
        verifyNoInteractions(repository, mapper);
    }

    @Test
    void findMostCheckmateWinGamesPlayer_bothParametersNull_throwsException() {
        // Act & Assert
        assertThatThrownBy(() -> provider.findMostCheckmateWinGamesPlayer(null, null))
                .isInstanceOf(InvalidQueryParameterException.class);
        verifyNoInteractions(repository, mapper);
    }

    @Test
    void findMostCheckmateWinGamesPlayer_singlePlayerWithMultipleWins_returnsAllPlayerGames() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();

        GameEntity entity1 = createMockGameEntityWithWhiteWin(playerId);
        GameEntity entity2 = createMockGameEntityWithWhiteWin(playerId);
        Game game1 = mock(Game.class);
        Game game2 = mock(Game.class);

        when(repository.findCheckmateWinsGames(gameSaveId, seasonId))
                .thenReturn(List.of(entity1, entity2));
        when(mapper.toModel(entity1)).thenReturn(game1);
        when(mapper.toModel(entity2)).thenReturn(game2);

        // Act
        List<Game> result = provider.findMostCheckmateWinGamesPlayer(gameSaveId, seasonId);

        // Assert
        assertThat(result).hasSize(2);
        assertThat(result).containsExactly(game1, game2);
    }

    @Test
    void findMostCheckmateWinGamesPlayer_multiplePlayersWithTiedWins_returnsAllTiedPlayerGames() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();
        UUID player1Id = UUID.randomUUID();
        UUID player2Id = UUID.randomUUID();

        GameEntity entity1 = createMockGameEntityWithWhiteWin(player1Id);
        GameEntity entity2 = createMockGameEntityWithBlackWin(player2Id);
        Game game1 = mock(Game.class);
        Game game2 = mock(Game.class);

        when(repository.findCheckmateWinsGames(gameSaveId, seasonId))
                .thenReturn(List.of(entity1, entity2));
        when(mapper.toModel(entity1)).thenReturn(game1);
        when(mapper.toModel(entity2)).thenReturn(game2);

        // Act
        List<Game> result = provider.findMostCheckmateWinGamesPlayer(gameSaveId, seasonId);

        // Assert
        assertThat(result).hasSize(2);
        assertThat(result).containsExactlyInAnyOrder(game1, game2);
    }

    @Test
    void findMostCheckmateWinGamesPlayer_onePlayerHasMoreWins_returnsOnlyTopPlayerGames() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();
        UUID topPlayerId = UUID.randomUUID();
        UUID lowerPlayerId = UUID.randomUUID();

        GameEntity topEntity1 = createMockGameEntityWithWhiteWin(topPlayerId);
        GameEntity topEntity2 = createMockGameEntityWithWhiteWin(topPlayerId);
        GameEntity lowerEntity = createMinimalMockGameEntityWithBlackWin(lowerPlayerId);
        Game topGame1 = mock(Game.class);
        Game topGame2 = mock(Game.class);

        when(repository.findCheckmateWinsGames(gameSaveId, seasonId))
                .thenReturn(List.of(topEntity1, topEntity2, lowerEntity));
        when(mapper.toModel(topEntity1)).thenReturn(topGame1);
        when(mapper.toModel(topEntity2)).thenReturn(topGame2);

        // Act
        List<Game> result = provider.findMostCheckmateWinGamesPlayer(gameSaveId, seasonId);

        // Assert
        assertThat(result).hasSize(2);
        assertThat(result).containsExactlyInAnyOrder(topGame1, topGame2);
        verify(mapper, never()).toModel(lowerEntity);
    }

    @Test
    void findMostCheckmateWinGamesPlayer_invalidGameData_throwsIllegalStateException() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();
        GameEntity invalidEntity = createMockGameEntityWithInvalidScores();

        when(repository.findCheckmateWinsGames(gameSaveId, seasonId))
                .thenReturn(List.of(invalidEntity));

        // Act & Assert
        assertThatThrownBy(() -> provider.findMostCheckmateWinGamesPlayer(gameSaveId, seasonId))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Game does not contain valid checkmate win data");
        verifyNoInteractions(mapper);
    }

    @Test
    void findMostCheckmateWinGamesPlayer_gamesOrderedByDate_returnsCorrectOrder() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();

        Date earlierDate = Date.valueOf("2023-01-01");
        Date laterDate = Date.valueOf("2023-02-01");

        GameEntity earlierEntity = createMockGameEntityWithWhiteWinAndDate(playerId, earlierDate);
        GameEntity laterEntity = createMockGameEntityWithWhiteWinAndDate(playerId, laterDate);
        Game earlierGame = mock(Game.class);
        Game laterGame = mock(Game.class);

        when(repository.findCheckmateWinsGames(gameSaveId, seasonId))
                .thenReturn(List.of(laterEntity, earlierEntity)); // Deliberately unsorted
        when(mapper.toModel(earlierEntity)).thenReturn(earlierGame);
        when(mapper.toModel(laterEntity)).thenReturn(laterGame);

        // Act
        List<Game> result = provider.findMostCheckmateWinGamesPlayer(gameSaveId, seasonId);

        // Assert
        assertThat(result).containsExactly(earlierGame, laterGame); // Should be sorted by date
    }

    @Test
    void findMostSwissWinPlayersGames_singlePlayerWithMostWins_returnsOnlyThatPlayerGames() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();
        UUID topPlayerId = UUID.randomUUID();
        UUID otherPlayerId = UUID.randomUUID();

        GameEntity topPlayerGame1 = createMockWinningGameForWhitePlayer(topPlayerId, Date.valueOf("2023-01-01"));
        GameEntity topPlayerGame2 = createMockWinningGameForWhitePlayer(topPlayerId, Date.valueOf("2023-01-02"));
        GameEntity otherPlayerGame = createMockWinningGameForWhitePlayer(otherPlayerId, Date.valueOf("2023-01-03"));

        Game mappedGame1 = mock(Game.class);
        Game mappedGame2 = mock(Game.class);

        when(repository.findAllWinningGamesInTournaments(gameSaveId, seasonId, TournamentUtils.SWISS_TOURNAMENT_TYPE_IDS))
                .thenReturn(List.of(topPlayerGame1, topPlayerGame2, otherPlayerGame));
        when(mapper.toModel(topPlayerGame1)).thenReturn(mappedGame1);
        when(mapper.toModel(topPlayerGame2)).thenReturn(mappedGame2);

        // Act
        List<Game> result = provider.findMostSwissWinPlayersGames(gameSaveId, seasonId);

        // Assert
        assertThat(result).containsExactly(mappedGame1, mappedGame2);
        verify(mapper, never()).toModel(otherPlayerGame);
    }

    @Test
    void findMostSwissWinPlayersGames_multiplePlayersTiedForMostWins_returnsAllTiedPlayerGames() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();
        UUID player1Id = UUID.randomUUID();
        UUID player2Id = UUID.randomUUID();

        GameEntity player1Game1 = createMockWinningGameForWhitePlayer(player1Id, Date.valueOf("2023-01-01"));
        GameEntity player1Game2 = createMockWinningGameForWhitePlayer(player1Id, Date.valueOf("2023-01-03"));
        GameEntity player2Game1 = createMockWinningGameForBlackPlayer(player2Id, Date.valueOf("2023-01-02"));
        GameEntity player2Game2 = createMockWinningGameForBlackPlayer(player2Id, Date.valueOf("2023-01-04"));

        Game mappedGame1 = mock(Game.class);
        Game mappedGame2 = mock(Game.class);
        Game mappedGame3 = mock(Game.class);
        Game mappedGame4 = mock(Game.class);

        when(repository.findAllWinningGamesInTournaments(gameSaveId, seasonId, TournamentUtils.SWISS_TOURNAMENT_TYPE_IDS))
                .thenReturn(List.of(player1Game1, player2Game1, player1Game2, player2Game2));
        when(mapper.toModel(player1Game1)).thenReturn(mappedGame1);
        when(mapper.toModel(player2Game1)).thenReturn(mappedGame3);
        when(mapper.toModel(player1Game2)).thenReturn(mappedGame2);
        when(mapper.toModel(player2Game2)).thenReturn(mappedGame4);

        // Act
        List<Game> result = provider.findMostSwissWinPlayersGames(gameSaveId, seasonId);

        // Assert
        assertThat(result).hasSize(4);
        assertThat(result).containsExactly(mappedGame1, mappedGame3, mappedGame2, mappedGame4);
    }

    @Test
    void findMostSwissWinPlayersGames_noGames_returnsEmptyList() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();

        when(repository.findAllWinningGamesInTournaments(gameSaveId, seasonId, TournamentUtils.SWISS_TOURNAMENT_TYPE_IDS))
                .thenReturn(List.of());

        // Act
        List<Game> result = provider.findMostSwissWinPlayersGames(gameSaveId, seasonId);

        // Assert
        assertThat(result).isEmpty();
        verifyNoInteractions(mapper);
    }

    @Test
    void findMostSwissWinPlayersGames_nullGameSaveId_throwsException() {
        // Arrange
        UUID seasonId = UUID.randomUUID();

        // Act & Assert
        assertThatThrownBy(() -> provider.findMostSwissWinPlayersGames(null, seasonId))
                .isInstanceOf(InvalidQueryParameterException.class);
        verifyNoInteractions(repository, mapper);
    }

    @Test
    void findMostSwissWinPlayersGames_nullSeasonId_throwsException() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();

        // Act & Assert
        assertThatThrownBy(() -> provider.findMostSwissWinPlayersGames(gameSaveId, null))
                .isInstanceOf(InvalidQueryParameterException.class);
        verifyNoInteractions(repository, mapper);
    }

    @Test
    void findMostSwissWinPlayersGames_playerWinsAsWhiteAndBlack_countsAllWins() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();

        GameEntity whiteWinGame = createMockWinningGameForWhitePlayer(playerId, Date.valueOf("2023-01-01"));
        GameEntity blackWinGame = createMockWinningGameForBlackPlayer(playerId, Date.valueOf("2023-01-02"));

        Game mappedGame1 = mock(Game.class);
        Game mappedGame2 = mock(Game.class);

        when(repository.findAllWinningGamesInTournaments(gameSaveId, seasonId, TournamentUtils.SWISS_TOURNAMENT_TYPE_IDS))
                .thenReturn(List.of(whiteWinGame, blackWinGame));
        when(mapper.toModel(whiteWinGame)).thenReturn(mappedGame1);
        when(mapper.toModel(blackWinGame)).thenReturn(mappedGame2);

        // Act
        List<Game> result = provider.findMostSwissWinPlayersGames(gameSaveId, seasonId);

        // Assert
        assertThat(result).containsExactly(mappedGame1, mappedGame2);
    }

    @Test
    void findMostSwissWinPlayersGames_gamesOrderedByDate_returnsCorrectOrder() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();

        GameEntity laterGame = createMockWinningGameForWhitePlayer(playerId, Date.valueOf("2023-01-03"));
        GameEntity earlierGame = createMockWinningGameForWhitePlayer(playerId, Date.valueOf("2023-01-01"));
        GameEntity middleGame = createMockWinningGameForWhitePlayer(playerId, Date.valueOf("2023-01-02"));

        Game mappedEarlierGame = mock(Game.class);
        Game mappedMiddleGame = mock(Game.class);
        Game mappedLaterGame = mock(Game.class);

        when(repository.findAllWinningGamesInTournaments(gameSaveId, seasonId, TournamentUtils.SWISS_TOURNAMENT_TYPE_IDS))
                .thenReturn(List.of(laterGame, earlierGame, middleGame));
        when(mapper.toModel(earlierGame)).thenReturn(mappedEarlierGame);
        when(mapper.toModel(middleGame)).thenReturn(mappedMiddleGame);
        when(mapper.toModel(laterGame)).thenReturn(mappedLaterGame);

        // Act
        List<Game> result = provider.findMostSwissWinPlayersGames(gameSaveId, seasonId);

        // Assert
        assertThat(result).containsExactly(mappedEarlierGame, mappedMiddleGame, mappedLaterGame);
    }

    @Test
    void findMostSwissWinPlayersGames_playerAppearsInNonWinningGames_excludesNonWinningGames() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();

        GameEntity winningGame = createMockWinningGameForWhitePlayer(playerId, Date.valueOf("2023-01-01"));
        GameEntity nonWinningGameForPlayer = createMockNonWinningGameForPlayer(playerId, Date.valueOf("2023-01-02"));

        Game mappedGame = mock(Game.class);

        when(repository.findAllWinningGamesInTournaments(gameSaveId, seasonId, TournamentUtils.SWISS_TOURNAMENT_TYPE_IDS))
                .thenReturn(List.of(winningGame, nonWinningGameForPlayer));
        when(mapper.toModel(winningGame)).thenReturn(mappedGame);

        // Act
        List<Game> result = provider.findMostSwissWinPlayersGames(gameSaveId, seasonId);

        // Assert
        assertThat(result).containsExactly(mappedGame);
        verify(mapper, never()).toModel(nonWinningGameForPlayer);
    }

    @Test
    void findMostSwissWinPlayersGames_singleGameWithOneWinner_returnsThatGame() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();

        GameEntity game = createMockWinningGameForWhitePlayer(playerId, Date.valueOf("2023-01-01"));
        Game mappedGame = mock(Game.class);

        when(repository.findAllWinningGamesInTournaments(gameSaveId, seasonId, TournamentUtils.SWISS_TOURNAMENT_TYPE_IDS))
                .thenReturn(List.of(game));
        when(mapper.toModel(game)).thenReturn(mappedGame);

        // Act
        List<Game> result = provider.findMostSwissWinPlayersGames(gameSaveId, seasonId);

        // Assert
        assertThat(result).containsExactly(mappedGame);
    }

    @Test
    void findPlayerGamesInYearMonthFromDate_validParameters_returnsMappedGames() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID gameSavePlayerId = UUID.randomUUID();
        java.sql.Date date = java.sql.Date.valueOf("2023-01-15");
        java.sql.Date startDate = java.sql.Date.valueOf("2023-01-01");
        java.sql.Date endDate = java.sql.Date.valueOf("2023-01-31");

        GameEntity entity1 = mock(GameEntity.class);
        GameEntity entity2 = mock(GameEntity.class);
        Game game1 = mock(Game.class);
        Game game2 = mock(Game.class);

        when(repository.findByPlayerAndGameSaveIdAndDateBetween(gameSaveId, gameSavePlayerId, startDate, endDate))
                .thenReturn(List.of(entity1, entity2));
        when(mapper.toModel(entity1)).thenReturn(game1);
        when(mapper.toModel(entity2)).thenReturn(game2);

        // Act
        List<Game> result = provider.findPlayerGamesInYearMonthFromDate(gameSaveId, date, gameSavePlayerId);

        // Assert
        assertThat(result).containsExactly(game1, game2);
        verify(repository).findByPlayerAndGameSaveIdAndDateBetween(gameSaveId, gameSavePlayerId, startDate, endDate);
        verify(mapper).toModel(entity1);
        verify(mapper).toModel(entity2);
    }

    @Test
    void findPlayerGamesInYearMonthFromDate_noGamesFound_returnsEmptyList() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID gameSavePlayerId = UUID.randomUUID();
        java.sql.Date date = java.sql.Date.valueOf("2023-01-15");
        java.sql.Date startDate = java.sql.Date.valueOf("2023-01-01");
        java.sql.Date endDate = java.sql.Date.valueOf("2023-01-31");

        when(repository.findByPlayerAndGameSaveIdAndDateBetween(gameSaveId, gameSavePlayerId, startDate, endDate))
                .thenReturn(List.of());

        // Act
        List<Game> result = provider.findPlayerGamesInYearMonthFromDate(gameSaveId, date, gameSavePlayerId);

        // Assert
        assertThat(result).isEmpty();
        verify(repository).findByPlayerAndGameSaveIdAndDateBetween(gameSaveId, gameSavePlayerId, startDate, endDate);
        verifyNoInteractions(mapper);
    }

    @Test
    void findPlayerGamesInYearMonthFromDate_nullGameSaveId_throwsException() {
        // Arrange
        UUID gameSavePlayerId = UUID.randomUUID();
        java.sql.Date date = java.sql.Date.valueOf("2023-01-15");

        // Act & Assert
        assertThatThrownBy(() -> provider.findPlayerGamesInYearMonthFromDate(null, date, gameSavePlayerId))
                .isInstanceOf(InvalidQueryParameterException.class);
        verifyNoInteractions(repository, mapper);
    }

    @Test
    void findPlayerGamesInYearMonthFromDate_nullDate_throwsException() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID gameSavePlayerId = UUID.randomUUID();

        // Act & Assert
        assertThatThrownBy(() -> provider.findPlayerGamesInYearMonthFromDate(gameSaveId, null, gameSavePlayerId))
                .isInstanceOf(InvalidQueryParameterException.class);
        verifyNoInteractions(repository, mapper);
    }

    @Test
    void findPlayerGamesInYearMonthFromDate_nullGameSavePlayerId_throwsException() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        java.sql.Date date = java.sql.Date.valueOf("2023-01-15");

        // Act & Assert
        assertThatThrownBy(() -> provider.findPlayerGamesInYearMonthFromDate(gameSaveId, date, null))
                .isInstanceOf(InvalidQueryParameterException.class);
        verifyNoInteractions(repository, mapper);
    }

    @Test
    void findPlayerGamesInYearMonthFromDate_allParametersNull_throwsException() {
        // Act & Assert
        assertThatThrownBy(() -> provider.findPlayerGamesInYearMonthFromDate(null, null, null))
                .isInstanceOf(InvalidQueryParameterException.class);
        verifyNoInteractions(repository, mapper);
    }

    @Test
    void findPlayerGamesInYearMonthFromDate_singleGame_returnsSingleMappedGame() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID gameSavePlayerId = UUID.randomUUID();
        java.sql.Date date = java.sql.Date.valueOf("2023-01-15");
        java.sql.Date startDate = java.sql.Date.valueOf("2023-01-01");
        java.sql.Date endDate = java.sql.Date.valueOf("2023-01-31");

        GameEntity entity = mock(GameEntity.class);
        Game game = mock(Game.class);

        when(repository.findByPlayerAndGameSaveIdAndDateBetween(gameSaveId, gameSavePlayerId, startDate, endDate))
                .thenReturn(List.of(entity));
        when(mapper.toModel(entity)).thenReturn(game);

        // Act
        List<Game> result = provider.findPlayerGamesInYearMonthFromDate(gameSaveId, date, gameSavePlayerId);

        // Assert
        assertThat(result).hasSize(1);
        assertThat(result).containsExactly(game);
        verify(repository).findByPlayerAndGameSaveIdAndDateBetween(gameSaveId, gameSavePlayerId, startDate, endDate);
        verify(mapper).toModel(entity);
    }

    @Test
    void findPlayerGamesInYearMonthFromDate_februaryLeapYear_calculatesCorrectEndDate() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID gameSavePlayerId = UUID.randomUUID();
        java.sql.Date date = java.sql.Date.valueOf("2024-02-15");
        java.sql.Date startDate = java.sql.Date.valueOf("2024-02-01");
        java.sql.Date endDate = java.sql.Date.valueOf("2024-02-29");

        GameEntity entity = mock(GameEntity.class);
        Game game = mock(Game.class);

        when(repository.findByPlayerAndGameSaveIdAndDateBetween(gameSaveId, gameSavePlayerId, startDate, endDate))
                .thenReturn(List.of(entity));
        when(mapper.toModel(entity)).thenReturn(game);

        // Act
        List<Game> result = provider.findPlayerGamesInYearMonthFromDate(gameSaveId, date, gameSavePlayerId);

        // Assert
        assertThat(result).hasSize(1);
        verify(repository).findByPlayerAndGameSaveIdAndDateBetween(gameSaveId, gameSavePlayerId, startDate, endDate);
    }

    @Test
    void findPlayerGamesInYearMonthFromDate_februaryNonLeapYear_calculatesCorrectEndDate() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID gameSavePlayerId = UUID.randomUUID();
        java.sql.Date date = java.sql.Date.valueOf("2023-02-15");
        java.sql.Date startDate = java.sql.Date.valueOf("2023-02-01");
        java.sql.Date endDate = java.sql.Date.valueOf("2023-02-28");

        GameEntity entity = mock(GameEntity.class);
        Game game = mock(Game.class);

        when(repository.findByPlayerAndGameSaveIdAndDateBetween(gameSaveId, gameSavePlayerId, startDate, endDate))
                .thenReturn(List.of(entity));
        when(mapper.toModel(entity)).thenReturn(game);

        // Act
        List<Game> result = provider.findPlayerGamesInYearMonthFromDate(gameSaveId, date, gameSavePlayerId);

        // Assert
        assertThat(result).hasSize(1);
        verify(repository).findByPlayerAndGameSaveIdAndDateBetween(gameSaveId, gameSavePlayerId, startDate, endDate);
    }

    @Test
    void findPlayerGamesInYearMonthFromDate_firstDayOfMonth_calculatesCorrectRange() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID gameSavePlayerId = UUID.randomUUID();
        java.sql.Date date = java.sql.Date.valueOf("2023-01-01");
        java.sql.Date startDate = java.sql.Date.valueOf("2023-01-01");
        java.sql.Date endDate = java.sql.Date.valueOf("2023-01-31");

        when(repository.findByPlayerAndGameSaveIdAndDateBetween(gameSaveId, gameSavePlayerId, startDate, endDate))
                .thenReturn(List.of());

        // Act
        List<Game> result = provider.findPlayerGamesInYearMonthFromDate(gameSaveId, date, gameSavePlayerId);

        // Assert
        assertThat(result).isEmpty();
        verify(repository).findByPlayerAndGameSaveIdAndDateBetween(gameSaveId, gameSavePlayerId, startDate, endDate);
    }

    @Test
    void findPlayerGamesInYearMonthFromDate_lastDayOfMonth_calculatesCorrectRange() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID gameSavePlayerId = UUID.randomUUID();
        java.sql.Date date = java.sql.Date.valueOf("2023-01-31");
        java.sql.Date startDate = java.sql.Date.valueOf("2023-01-01");
        java.sql.Date endDate = java.sql.Date.valueOf("2023-01-31");

        when(repository.findByPlayerAndGameSaveIdAndDateBetween(gameSaveId, gameSavePlayerId, startDate, endDate))
                .thenReturn(List.of());

        // Act
        List<Game> result = provider.findPlayerGamesInYearMonthFromDate(gameSaveId, date, gameSavePlayerId);

        // Assert
        assertThat(result).isEmpty();
        verify(repository).findByPlayerAndGameSaveIdAndDateBetween(gameSaveId, gameSavePlayerId, startDate, endDate);
    }






    // Helper methods
    private GameEntity createMockWinningGameForWhitePlayer(UUID playerId, java.sql.Date date) {
        GameEntity entity = mock(GameEntity.class);
        GameSavePlayerEntity whitePlayer = mock(GameSavePlayerEntity.class);
        GameScoreEntity whiteScore = mock(GameScoreEntity.class);
        GameResultEntity whiteResult = mock(GameResultEntity.class);

        when(entity.getWhitePlayer()).thenReturn(whitePlayer);
        when(whitePlayer.getId()).thenReturn(playerId);
        when(entity.getWhitePlayerScore()).thenReturn(whiteScore);
        when(whiteScore.getResult()).thenReturn(whiteResult);
        when(whiteResult.getId()).thenReturn((byte) 1);
        when(entity.getDate()).thenReturn(date);

        return entity;
    }

    private GameEntity createMockWinningGameForBlackPlayer(UUID playerId, Date date) {
        GameEntity entity = mock(GameEntity.class);
        GameSavePlayerEntity blackPlayer = mock(GameSavePlayerEntity.class);
        GameScoreEntity blackScore = mock(GameScoreEntity.class);
        GameResultEntity blackResult = mock(GameResultEntity.class);

        when(entity.getBlackPlayer()).thenReturn(blackPlayer);
        when(blackPlayer.getId()).thenReturn(playerId);
        when(entity.getBlackPlayerScore()).thenReturn(blackScore);
        when(blackScore.getResult()).thenReturn(blackResult);
        when(blackResult.getId()).thenReturn((byte) 1);
        when(entity.getDate()).thenReturn(date);

        return entity;
    }

    private GameEntity createMockNonWinningGameForPlayer(UUID playerId, Date date) {
        GameEntity entity = mock(GameEntity.class);
        var whitePlayer = mock(GameSavePlayerEntity.class);
        var blackPlayer = mock(GameSavePlayerEntity.class);
        var whiteScore = mock(GameScoreEntity.class);
        var blackScore = mock(GameScoreEntity.class);
        var whiteResult = mock(GameResultEntity.class);
        var blackResult = mock(GameResultEntity.class);

        when(entity.getWhitePlayer()).thenReturn(whitePlayer);
        when(entity.getBlackPlayer()).thenReturn(blackPlayer);
        when(whitePlayer.getId()).thenReturn(playerId);
        when(blackPlayer.getId()).thenReturn(UUID.randomUUID());
        when(entity.getWhitePlayerScore()).thenReturn(whiteScore);
        when(entity.getBlackPlayerScore()).thenReturn(blackScore);
        when(whiteScore.getResult()).thenReturn(whiteResult);
        when(blackScore.getResult()).thenReturn(blackResult);
        when(whiteResult.getId()).thenReturn((byte) 0);
        when(blackResult.getId()).thenReturn((byte) 0);
        when(entity.getDate()).thenReturn(date);

        return entity;
    }

    // Add this helper method
    private GameEntity createMinimalMockGameEntityWithBlackWin(UUID playerId) {
        GameEntity entity = mock(GameEntity.class);
        var blackPlayer = mock(GameSavePlayerEntity.class);
        var blackScore = mock(GameScoreEntity.class);
        var scoreType = mock(GameScoreTypeEntity.class);
        var whiteScore = mock(GameScoreEntity.class);

        when(entity.getBlackPlayer()).thenReturn(blackPlayer);
        when(blackPlayer.getId()).thenReturn(playerId);
        when(entity.getBlackPlayerScore()).thenReturn(blackScore);
        when(blackScore.getType()).thenReturn(scoreType);
        when(scoreType.getId()).thenReturn((byte) 2);
        when(entity.getWhitePlayerScore()).thenReturn(whiteScore);
        when(whiteScore.getType()).thenReturn(null);
        // Don't stub getDate() as it's not needed for this test

        return entity;
    }

    // Helper methods for creating mock entities
    private GameEntity createMockGameEntityWithWhiteWin(UUID playerId) {
        GameEntity entity = mock(GameEntity.class);
        var whitePlayer = mock(GameSavePlayerEntity.class);
        var whiteScore = mock(GameScoreEntity.class);
        var scoreType = mock(GameScoreTypeEntity.class);

        when(entity.getWhitePlayer()).thenReturn(whitePlayer);
        when(whitePlayer.getId()).thenReturn(playerId);
        when(entity.getWhitePlayerScore()).thenReturn(whiteScore);
        when(whiteScore.getType()).thenReturn(scoreType);
        when(scoreType.getId()).thenReturn((byte) 1); // White checkmate win
        when(entity.getBlackPlayerScore()).thenReturn(mock(GameScoreEntity.class));
        when(entity.getDate()).thenReturn(Date.valueOf("2023-01-01"));

        return entity;
    }

    private GameEntity createMockGameEntityWithBlackWin(UUID playerId) {
        GameEntity entity = mock(GameEntity.class);
        var blackPlayer = mock(GameSavePlayerEntity.class);
        var blackScore = mock(GameScoreEntity.class);
        var scoreType = mock(GameScoreTypeEntity.class);
        var whiteScore = mock(GameScoreEntity.class);

        when(entity.getBlackPlayer()).thenReturn(blackPlayer);
        when(blackPlayer.getId()).thenReturn(playerId);
        when(entity.getBlackPlayerScore()).thenReturn(blackScore);
        when(blackScore.getType()).thenReturn(scoreType);
        when(scoreType.getId()).thenReturn((byte) 2); // Black checkmate win
        when(entity.getWhitePlayerScore()).thenReturn(whiteScore);
        when(entity.getDate()).thenReturn(java.sql.Date.valueOf("2023-01-01"));

        // Make white score return null or non-matching type to ensure black win logic
        when(whiteScore.getType()).thenReturn(null);

        return entity;
    }

    private GameEntity createMockGameEntityWithWhiteWinAndDate(UUID playerId, Date date) {
        GameEntity entity = createMockGameEntityWithWhiteWin(playerId);
        when(entity.getDate()).thenReturn(date);
        return entity;
    }

    private GameEntity createMockGameEntityWithInvalidScores() {
        GameEntity entity = mock(GameEntity.class);
        var whiteScore = mock(GameScoreEntity.class);
        var blackScore = mock(GameScoreEntity.class);

        when(entity.getWhitePlayerScore()).thenReturn(whiteScore);
        when(entity.getBlackPlayerScore()).thenReturn(blackScore);
        when(whiteScore.getType()).thenReturn(null);
        when(blackScore.getType()).thenReturn(null);

        return entity;
    }

    @Test
    void findAllPlayerBlackWinGames_validParameters_returnsMappedGames() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();
        UUID gameSavePlayerId = UUID.randomUUID();
        GameEntity entity1 = mock(GameEntity.class);
        GameEntity entity2 = mock(GameEntity.class);
        Game game1 = mock(Game.class);
        Game game2 = mock(Game.class);

        when(repository.findPlayerWinsGames(gameSaveId, seasonId, gameSavePlayerId, WIN_RESULT_ID))
                .thenReturn(List.of(entity1, entity2));
        when(mapper.toModel(entity1)).thenReturn(game1);
        when(mapper.toModel(entity2)).thenReturn(game2);

        // Act
        List<Game> result = provider.findAllPlayerBlackWinGames(gameSaveId, seasonId, gameSavePlayerId);

        // Assert
        assertThat(result).containsExactly(game1, game2);
        verify(repository).findPlayerWinsGames(gameSaveId, seasonId, gameSavePlayerId, WIN_RESULT_ID);
        verify(mapper).toModel(entity1);
        verify(mapper).toModel(entity2);
    }

    @Test
    void findAllPlayerBlackWinGames_noGamesFound_returnsEmptyList() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();
        UUID gameSavePlayerId = UUID.randomUUID();

        when(repository.findPlayerWinsGames(gameSaveId, seasonId, gameSavePlayerId, WIN_RESULT_ID))
                .thenReturn(List.of());

        // Act
        List<Game> result = provider.findAllPlayerBlackWinGames(gameSaveId, seasonId, gameSavePlayerId);

        // Assert
        assertThat(result).isEmpty();
        verify(repository).findPlayerWinsGames(gameSaveId, seasonId, gameSavePlayerId, WIN_RESULT_ID);
        verifyNoInteractions(mapper);
    }

    @Test
    void findAllPlayerBlackWinGames_nullGameSaveId_throwsException() {
        // Arrange
        UUID seasonId = UUID.randomUUID();
        UUID gameSavePlayerId = UUID.randomUUID();

        // Act & Assert
        assertThatThrownBy(() -> provider.findAllPlayerBlackWinGames(null, seasonId, gameSavePlayerId))
                .isInstanceOf(InvalidQueryParameterException.class);
        verifyNoInteractions(repository, mapper);
    }

    @Test
    void findAllPlayerBlackWinGames_nullSeasonId_throwsException() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID gameSavePlayerId = UUID.randomUUID();

        // Act & Assert
        assertThatThrownBy(() -> provider.findAllPlayerBlackWinGames(gameSaveId, null, gameSavePlayerId))
                .isInstanceOf(InvalidQueryParameterException.class);
        verifyNoInteractions(repository, mapper);
    }

    @Test
    void findAllPlayerBlackWinGames_nullGameSavePlayerId_throwsException() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();

        // Act & Assert
        assertThatThrownBy(() -> provider.findAllPlayerBlackWinGames(gameSaveId, seasonId, null))
                .isInstanceOf(InvalidQueryParameterException.class);
        verifyNoInteractions(repository, mapper);
    }

    @Test
    void findAllPlayerBlackWinGames_allParametersNull_throwsException() {
        // Act & Assert
        assertThatThrownBy(() -> provider.findAllPlayerBlackWinGames(null, null, null))
                .isInstanceOf(InvalidQueryParameterException.class);
        verifyNoInteractions(repository, mapper);
    }

    @Test
    void findAllPlayerBlackWinGames_singleGame_returnsSingleMappedGame() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();
        UUID gameSavePlayerId = UUID.randomUUID();
        GameEntity entity = mock(GameEntity.class);
        Game game = mock(Game.class);

        when(repository.findPlayerWinsGames(gameSaveId, seasonId, gameSavePlayerId, WIN_RESULT_ID))
                .thenReturn(List.of(entity));
        when(mapper.toModel(entity)).thenReturn(game);

        // Act
        List<Game> result = provider.findAllPlayerBlackWinGames(gameSaveId, seasonId, gameSavePlayerId);

        // Assert
        assertThat(result).hasSize(1);
        assertThat(result).containsExactly(game);
        verify(repository).findPlayerWinsGames(gameSaveId, seasonId, gameSavePlayerId, WIN_RESULT_ID);
        verify(mapper).toModel(entity);
    }

    @Test
    void findAllPlayerCheckmateWinGames_validParameters_returnsMappedGames() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();
        UUID gameSavePlayerId = UUID.randomUUID();
        GameEntity entity1 = mock(GameEntity.class);
        GameEntity entity2 = mock(GameEntity.class);
        Game game1 = mock(Game.class);
        Game game2 = mock(Game.class);

        when(repository.findPlayerCheckmateWinsGames(gameSaveId, seasonId, gameSavePlayerId))
                .thenReturn(List.of(entity1, entity2));
        when(mapper.toModel(entity1)).thenReturn(game1);
        when(mapper.toModel(entity2)).thenReturn(game2);

        // Act
        List<Game> result = provider.findAllPlayerCheckmateWinGames(gameSaveId, seasonId, gameSavePlayerId);

        // Assert
        assertThat(result).containsExactly(game1, game2);
        verify(repository).findPlayerCheckmateWinsGames(gameSaveId, seasonId, gameSavePlayerId);
        verify(mapper).toModel(entity1);
        verify(mapper).toModel(entity2);
    }

    @Test
    void findAllPlayerCheckmateWinGames_noGamesFound_returnsEmptyList() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();
        UUID gameSavePlayerId = UUID.randomUUID();

        when(repository.findPlayerCheckmateWinsGames(gameSaveId, seasonId, gameSavePlayerId))
                .thenReturn(List.of());

        // Act
        List<Game> result = provider.findAllPlayerCheckmateWinGames(gameSaveId, seasonId, gameSavePlayerId);

        // Assert
        assertThat(result).isEmpty();
        verify(repository).findPlayerCheckmateWinsGames(gameSaveId, seasonId, gameSavePlayerId);
        verifyNoInteractions(mapper);
    }

    @Test
    void findAllPlayerCheckmateWinGames_nullGameSaveId_throwsException() {
        // Arrange
        UUID seasonId = UUID.randomUUID();
        UUID gameSavePlayerId = UUID.randomUUID();

        // Act & Assert
        assertThatThrownBy(() -> provider.findAllPlayerCheckmateWinGames(null, seasonId, gameSavePlayerId))
                .isInstanceOf(InvalidQueryParameterException.class);
        verifyNoInteractions(repository, mapper);
    }

    @Test
    void findAllPlayerCheckmateWinGames_nullSeasonId_throwsException() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID gameSavePlayerId = UUID.randomUUID();

        // Act & Assert
        assertThatThrownBy(() -> provider.findAllPlayerCheckmateWinGames(gameSaveId, null, gameSavePlayerId))
                .isInstanceOf(InvalidQueryParameterException.class);
        verifyNoInteractions(repository, mapper);
    }

    @Test
    void findAllPlayerCheckmateWinGames_nullGameSavePlayerId_throwsException() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();

        // Act & Assert
        assertThatThrownBy(() -> provider.findAllPlayerCheckmateWinGames(gameSaveId, seasonId, null))
                .isInstanceOf(InvalidQueryParameterException.class);
        verifyNoInteractions(repository, mapper);
    }

    @Test
    void findAllPlayerCheckmateWinGames_allParametersNull_throwsException() {
        // Act & Assert
        assertThatThrownBy(() -> provider.findAllPlayerCheckmateWinGames(null, null, null))
                .isInstanceOf(InvalidQueryParameterException.class);
        verifyNoInteractions(repository, mapper);
    }

    @Test
    void findAllPlayerCheckmateWinGames_singleGame_returnsSingleMappedGame() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();
        UUID gameSavePlayerId = UUID.randomUUID();
        GameEntity entity = mock(GameEntity.class);
        Game game = mock(Game.class);

        when(repository.findPlayerCheckmateWinsGames(gameSaveId, seasonId, gameSavePlayerId))
                .thenReturn(List.of(entity));
        when(mapper.toModel(entity)).thenReturn(game);

        // Act
        List<Game> result = provider.findAllPlayerCheckmateWinGames(gameSaveId, seasonId, gameSavePlayerId);

        // Assert
        assertThat(result).hasSize(1);
        assertThat(result).containsExactly(game);
        verify(repository).findPlayerCheckmateWinsGames(gameSaveId, seasonId, gameSavePlayerId);
        verify(mapper).toModel(entity);
    }

    @Test
    void findAllPlayerSwissWinGames_validParameters_returnsMappedGames() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();
        UUID gameSavePlayerId = UUID.randomUUID();
        GameEntity entity1 = mock(GameEntity.class);
        GameEntity entity2 = mock(GameEntity.class);
        Game game1 = mock(Game.class);
        Game game2 = mock(Game.class);

        when(repository.findPlayerTournamentsWinsGames(gameSaveId, seasonId, gameSavePlayerId, TournamentUtils.SWISS_TOURNAMENT_TYPE_IDS, WIN_RESULT_ID))
                .thenReturn(List.of(entity1, entity2));
        when(mapper.toModel(entity1)).thenReturn(game1);
        when(mapper.toModel(entity2)).thenReturn(game2);

        // Act
        List<Game> result = provider.findAllPlayerSwissWinGames(gameSaveId, seasonId, gameSavePlayerId);

        // Assert
        assertThat(result).containsExactly(game1, game2);
        verify(repository).findPlayerTournamentsWinsGames(gameSaveId, seasonId, gameSavePlayerId, TournamentUtils.SWISS_TOURNAMENT_TYPE_IDS, WIN_RESULT_ID);
        verify(mapper).toModel(entity1);
        verify(mapper).toModel(entity2);
    }

    @Test
    void findAllPlayerSwissWinGames_noGamesFound_returnsEmptyList() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();
        UUID gameSavePlayerId = UUID.randomUUID();

        when(repository.findPlayerTournamentsWinsGames(gameSaveId, seasonId, gameSavePlayerId, TournamentUtils.SWISS_TOURNAMENT_TYPE_IDS, WIN_RESULT_ID))
                .thenReturn(List.of());

        // Act
        List<Game> result = provider.findAllPlayerSwissWinGames(gameSaveId, seasonId, gameSavePlayerId);

        // Assert
        assertThat(result).isEmpty();
        verify(repository).findPlayerTournamentsWinsGames(gameSaveId, seasonId, gameSavePlayerId, TournamentUtils.SWISS_TOURNAMENT_TYPE_IDS, WIN_RESULT_ID);
        verifyNoInteractions(mapper);
    }

    @Test
    void findAllPlayerSwissWinGames_nullGameSaveId_throwsException() {
        // Arrange
        UUID seasonId = UUID.randomUUID();
        UUID gameSavePlayerId = UUID.randomUUID();

        // Act & Assert
        assertThatThrownBy(() -> provider.findAllPlayerSwissWinGames(null, seasonId, gameSavePlayerId))
                .isInstanceOf(InvalidQueryParameterException.class);
        verifyNoInteractions(repository, mapper);
    }

    @Test
    void findAllPlayerSwissWinGames_nullSeasonId_throwsException() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID gameSavePlayerId = UUID.randomUUID();

        // Act & Assert
        assertThatThrownBy(() -> provider.findAllPlayerSwissWinGames(gameSaveId, null, gameSavePlayerId))
                .isInstanceOf(InvalidQueryParameterException.class);
        verifyNoInteractions(repository, mapper);
    }

    @Test
    void findAllPlayerSwissWinGames_nullGameSavePlayerId_throwsException() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();

        // Act & Assert
        assertThatThrownBy(() -> provider.findAllPlayerSwissWinGames(gameSaveId, seasonId, null))
                .isInstanceOf(InvalidQueryParameterException.class);
        verifyNoInteractions(repository, mapper);
    }

    @Test
    void findAllPlayerSwissWinGames_allParametersNull_throwsException() {
        // Act & Assert
        assertThatThrownBy(() -> provider.findAllPlayerSwissWinGames(null, null, null))
                .isInstanceOf(InvalidQueryParameterException.class);
        verifyNoInteractions(repository, mapper);
    }

    @Test
    void findAllPlayerSwissWinGames_singleGame_returnsSingleMappedGame() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();
        UUID gameSavePlayerId = UUID.randomUUID();
        GameEntity entity = mock(GameEntity.class);
        Game game = mock(Game.class);

        when(repository.findPlayerTournamentsWinsGames(gameSaveId, seasonId, gameSavePlayerId, TournamentUtils.SWISS_TOURNAMENT_TYPE_IDS, WIN_RESULT_ID))
                .thenReturn(List.of(entity));
        when(mapper.toModel(entity)).thenReturn(game);

        // Act
        List<Game> result = provider.findAllPlayerSwissWinGames(gameSaveId, seasonId, gameSavePlayerId);

        // Assert
        assertThat(result).hasSize(1);
        assertThat(result).containsExactly(game);
        verify(repository).findPlayerTournamentsWinsGames(gameSaveId, seasonId, gameSavePlayerId, TournamentUtils.SWISS_TOURNAMENT_TYPE_IDS, WIN_RESULT_ID);
        verify(mapper).toModel(entity);
    }

    @Test
    void findAllPlayerSwissWinGames_multipleGames_returnsMappedGames() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();
        UUID gameSavePlayerId = UUID.randomUUID();
        GameEntity entity1 = mock(GameEntity.class);
        GameEntity entity2 = mock(GameEntity.class);
        GameEntity entity3 = mock(GameEntity.class);
        Game game1 = mock(Game.class);
        Game game2 = mock(Game.class);
        Game game3 = mock(Game.class);

        when(repository.findPlayerTournamentsWinsGames(gameSaveId, seasonId, gameSavePlayerId, TournamentUtils.SWISS_TOURNAMENT_TYPE_IDS, WIN_RESULT_ID))
                .thenReturn(List.of(entity1, entity2, entity3));
        when(mapper.toModel(entity1)).thenReturn(game1);
        when(mapper.toModel(entity2)).thenReturn(game2);
        when(mapper.toModel(entity3)).thenReturn(game3);

        // Act
        List<Game> result = provider.findAllPlayerSwissWinGames(gameSaveId, seasonId, gameSavePlayerId);

        // Assert
        assertThat(result).hasSize(3);
        assertThat(result).containsExactly(game1, game2, game3);
        verify(repository).findPlayerTournamentsWinsGames(gameSaveId, seasonId, gameSavePlayerId, TournamentUtils.SWISS_TOURNAMENT_TYPE_IDS, WIN_RESULT_ID);
        verify(mapper, times(3)).toModel(any(GameEntity.class));
    }

    @Test
    void findEventGames_validParameters_returnsMappedGames() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        Date date = Date.valueOf("2023-01-15");
        GameEntity entity1 = mock(GameEntity.class);
        GameEntity entity2 = mock(GameEntity.class);
        Game game1 = mock(Game.class);
        Game game2 = mock(Game.class);

        when(repository.findGamesByGameSaveIdAndDate(gameSaveId, date))
                .thenReturn(List.of(entity1, entity2));
        when(mapper.toModel(entity1)).thenReturn(game1);
        when(mapper.toModel(entity2)).thenReturn(game2);

        // Act
        List<Game> result = provider.findEventGames(gameSaveId, date);

        // Assert
        assertThat(result).containsExactly(game1, game2);
        verify(repository).findGamesByGameSaveIdAndDate(gameSaveId, date);
        verify(mapper).toModel(entity1);
        verify(mapper).toModel(entity2);
    }

    @Test
    void findEventGames_noGamesFound_returnsEmptyList() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        Date date = Date.valueOf("2023-01-15");

        when(repository.findGamesByGameSaveIdAndDate(gameSaveId, date))
                .thenReturn(List.of());

        // Act
        List<Game> result = provider.findEventGames(gameSaveId, date);

        // Assert
        assertThat(result).isEmpty();
        verify(repository).findGamesByGameSaveIdAndDate(gameSaveId, date);
        verifyNoInteractions(mapper);
    }

    @Test
    void findEventGames_nullGameSaveId_throwsException() {
        // Arrange
        Date date = Date.valueOf("2023-01-15");

        // Act & Assert
        assertThatThrownBy(() -> provider.findEventGames(null, date))
                .isInstanceOf(InvalidQueryParameterException.class);
        verifyNoInteractions(repository, mapper);
    }

    @Test
    void findEventGames_nullDate_throwsException() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();

        // Act & Assert
        assertThatThrownBy(() -> provider.findEventGames(gameSaveId, null))
                .isInstanceOf(InvalidQueryParameterException.class);
        verifyNoInteractions(repository, mapper);
    }

    @Test
    void findEventGames_allParametersNull_throwsException() {
        // Act & Assert
        assertThatThrownBy(() -> provider.findEventGames(null, null))
                .isInstanceOf(InvalidQueryParameterException.class);
        verifyNoInteractions(repository, mapper);
    }

    @Test
    void findEventGames_singleGame_returnsSingleMappedGame() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        Date date = Date.valueOf("2023-01-15");
        GameEntity entity = mock(GameEntity.class);
        Game game = mock(Game.class);

        when(repository.findGamesByGameSaveIdAndDate(gameSaveId, date))
                .thenReturn(List.of(entity));
        when(mapper.toModel(entity)).thenReturn(game);

        // Act
        List<Game> result = provider.findEventGames(gameSaveId, date);

        // Assert
        assertThat(result).hasSize(1);
        assertThat(result).containsExactly(game);
        verify(repository).findGamesByGameSaveIdAndDate(gameSaveId, date);
        verify(mapper).toModel(entity);
    }

    @Test
    void findEventGames_multipleGames_returnsMappedGames() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        Date date = Date.valueOf("2023-01-15");
        GameEntity entity1 = mock(GameEntity.class);
        GameEntity entity2 = mock(GameEntity.class);
        GameEntity entity3 = mock(GameEntity.class);
        Game game1 = mock(Game.class);
        Game game2 = mock(Game.class);
        Game game3 = mock(Game.class);

        when(repository.findGamesByGameSaveIdAndDate(gameSaveId, date))
                .thenReturn(List.of(entity1, entity2, entity3));
        when(mapper.toModel(entity1)).thenReturn(game1);
        when(mapper.toModel(entity2)).thenReturn(game2);
        when(mapper.toModel(entity3)).thenReturn(game3);

        // Act
        List<Game> result = provider.findEventGames(gameSaveId, date);

        // Assert
        assertThat(result).hasSize(3);
        assertThat(result).containsExactly(game1, game2, game3);
        verify(repository).findGamesByGameSaveIdAndDate(gameSaveId, date);
        verify(mapper, times(3)).toModel(any(GameEntity.class));
    }

    @Test
    void findEventGames_differentDates_callsRepositoryWithCorrectDate() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        Date date1 = Date.valueOf("2023-01-15");
        Date date2 = Date.valueOf("2023-07-26");

        when(repository.findGamesByGameSaveIdAndDate(eq(gameSaveId), any(Date.class)))
                .thenReturn(List.of());

        // Act
        provider.findEventGames(gameSaveId, date1);
        provider.findEventGames(gameSaveId, date2);

        // Assert
        verify(repository).findGamesByGameSaveIdAndDate(gameSaveId, date1);
        verify(repository).findGamesByGameSaveIdAndDate(gameSaveId, date2);
    }

    @Test
    void countPlayerWinGamesInTournament_validParameters_returnsCount() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID gameSavePlayerId = UUID.randomUUID();
        UUID tournamentId = UUID.randomUUID();
        Integer expectedCount = 5;

        when(repository.countPlayerWinGamesInTournament(gameSaveId, gameSavePlayerId, tournamentId, WIN_RESULT_ID))
                .thenReturn(expectedCount);

        // Act
        Integer result = provider.countPlayerWinGamesInTournament(gameSaveId, gameSavePlayerId, tournamentId);

        // Assert
        assertThat(result).isEqualTo(expectedCount);
        verify(repository).countPlayerWinGamesInTournament(gameSaveId, gameSavePlayerId, tournamentId, WIN_RESULT_ID);
    }

    @Test
    void countPlayerWinGamesInTournament_noWins_returnsZero() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID gameSavePlayerId = UUID.randomUUID();
        UUID tournamentId = UUID.randomUUID();

        when(repository.countPlayerWinGamesInTournament(gameSaveId, gameSavePlayerId, tournamentId, WIN_RESULT_ID))
                .thenReturn(0);

        // Act
        Integer result = provider.countPlayerWinGamesInTournament(gameSaveId, gameSavePlayerId, tournamentId);

        // Assert
        assertThat(result).isZero();
        verify(repository).countPlayerWinGamesInTournament(gameSaveId, gameSavePlayerId, tournamentId, WIN_RESULT_ID);
    }

    @Test
    void countPlayerWinGamesInTournament_nullGameSaveId_throwsException() {
        // Arrange
        UUID gameSavePlayerId = UUID.randomUUID();
        UUID tournamentId = UUID.randomUUID();

        // Act & Assert
        assertThatThrownBy(() -> provider.countPlayerWinGamesInTournament(null, gameSavePlayerId, tournamentId))
                .isInstanceOf(InvalidQueryParameterException.class);
        verifyNoInteractions(repository);
    }

    @Test
    void countPlayerWinGamesInTournament_nullGameSavePlayerId_throwsException() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID tournamentId = UUID.randomUUID();

        // Act & Assert
        assertThatThrownBy(() -> provider.countPlayerWinGamesInTournament(gameSaveId, null, tournamentId))
                .isInstanceOf(InvalidQueryParameterException.class);
        verifyNoInteractions(repository);
    }

    @Test
    void countPlayerWinGamesInTournament_nullTournamentId_throwsException() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID gameSavePlayerId = UUID.randomUUID();

        // Act & Assert
        assertThatThrownBy(() -> provider.countPlayerWinGamesInTournament(gameSaveId, gameSavePlayerId, null))
                .isInstanceOf(InvalidQueryParameterException.class);
        verifyNoInteractions(repository);
    }

    @Test
    void countPlayerWinGamesInTournament_allParametersNull_throwsException() {
        // Act & Assert
        assertThatThrownBy(() -> provider.countPlayerWinGamesInTournament(null, null, null))
                .isInstanceOf(InvalidQueryParameterException.class);
        verifyNoInteractions(repository);
    }

    @Test
    void countPlayerWinGamesInTournament_singleWin_returnsOne() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID gameSavePlayerId = UUID.randomUUID();
        UUID tournamentId = UUID.randomUUID();

        when(repository.countPlayerWinGamesInTournament(gameSaveId, gameSavePlayerId, tournamentId, WIN_RESULT_ID))
                .thenReturn(1);

        // Act
        Integer result = provider.countPlayerWinGamesInTournament(gameSaveId, gameSavePlayerId, tournamentId);

        // Assert
        assertThat(result).isEqualTo(1);
        verify(repository).countPlayerWinGamesInTournament(gameSaveId, gameSavePlayerId, tournamentId, WIN_RESULT_ID);
    }

    @Test
    void countPlayerWinGamesInTournament_multipleWins_returnsCorrectCount() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID gameSavePlayerId = UUID.randomUUID();
        UUID tournamentId = UUID.randomUUID();
        Integer expectedCount = 15;

        when(repository.countPlayerWinGamesInTournament(gameSaveId, gameSavePlayerId, tournamentId, WIN_RESULT_ID))
                .thenReturn(expectedCount);

        // Act
        Integer result = provider.countPlayerWinGamesInTournament(gameSaveId, gameSavePlayerId, tournamentId);

        // Assert
        assertThat(result).isEqualTo(expectedCount);
        verify(repository).countPlayerWinGamesInTournament(gameSaveId, gameSavePlayerId, tournamentId, WIN_RESULT_ID);
    }

    @Test
    void countPlayerWinGamesInTournament_passesCorrectWinResultId_callsRepositoryWithConstant() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID gameSavePlayerId = UUID.randomUUID();
        UUID tournamentId = UUID.randomUUID();

        when(repository.countPlayerWinGamesInTournament(gameSaveId, gameSavePlayerId, tournamentId, WIN_RESULT_ID))
                .thenReturn(3);

        // Act
        provider.countPlayerWinGamesInTournament(gameSaveId, gameSavePlayerId, tournamentId);

        // Assert
        verify(repository).countPlayerWinGamesInTournament(gameSaveId, gameSavePlayerId, tournamentId, WIN_RESULT_ID);
    }

    @Test
    void findEventGamesForPlayer_validParameters_returnsMappedGames() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();
        Date date = Date.valueOf("2023-01-15");
        GameEntity entity1 = mock(GameEntity.class);
        GameEntity entity2 = mock(GameEntity.class);
        Game game1 = mock(Game.class);
        Game game2 = mock(Game.class);

        when(repository.findGamesByDateAndPlayer(gameSaveId, playerId, date))
                .thenReturn(List.of(entity1, entity2));
        when(mapper.toModel(entity1)).thenReturn(game1);
        when(mapper.toModel(entity2)).thenReturn(game2);

        // Act
        List<Game> result = provider.findEventGamesForPlayer(gameSaveId, playerId, date);

        // Assert
        assertThat(result).hasSize(2);
        assertThat(result).containsExactly(game1, game2);
        verify(repository).findGamesByDateAndPlayer(gameSaveId, playerId, date);
        verify(mapper, times(2)).toModel(any(GameEntity.class));
    }

    @Test
    void findEventGamesForPlayer_noGamesFound_returnsEmptyList() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();
        Date date = Date.valueOf("2023-01-15");

        when(repository.findGamesByDateAndPlayer(gameSaveId, playerId, date))
                .thenReturn(List.of());

        // Act
        List<Game> result = provider.findEventGamesForPlayer(gameSaveId, playerId, date);

        // Assert
        assertThat(result).isEmpty();
        verify(repository).findGamesByDateAndPlayer(gameSaveId, playerId, date);
        verifyNoInteractions(mapper);
    }

    @Test
    void findEventGamesForPlayer_nullGameSaveId_throwsException() {
        // Arrange
        UUID playerId = UUID.randomUUID();
        Date date = Date.valueOf("2023-01-15");

        // Act & Assert
        assertThatThrownBy(() -> provider.findEventGamesForPlayer(null, playerId, date))
                .isInstanceOf(InvalidQueryParameterException.class);
        verifyNoInteractions(repository);
        verifyNoInteractions(mapper);
    }

    @Test
    void findEventGamesForPlayer_nullPlayerId_throwsException() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        Date date = Date.valueOf("2023-01-15");

        // Act & Assert
        assertThatThrownBy(() -> provider.findEventGamesForPlayer(gameSaveId, null, date))
                .isInstanceOf(InvalidQueryParameterException.class);
        verifyNoInteractions(repository);
        verifyNoInteractions(mapper);
    }

    @Test
    void findEventGamesForPlayer_nullDate_throwsException() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();

        // Act & Assert
        assertThatThrownBy(() -> provider.findEventGamesForPlayer(gameSaveId, playerId, null))
                .isInstanceOf(InvalidQueryParameterException.class);
        verifyNoInteractions(repository);
        verifyNoInteractions(mapper);
    }

    @Test
    void findEventGamesForPlayer_allParametersNull_throwsException() {
        // Act & Assert
        assertThatThrownBy(() -> provider.findEventGamesForPlayer(null, null, null))
                .isInstanceOf(InvalidQueryParameterException.class);
        verifyNoInteractions(repository);
        verifyNoInteractions(mapper);
    }

    @Test
    void findEventGamesForPlayer_singleGame_returnsSingleMappedGame() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();
        Date date = Date.valueOf("2023-01-15");
        GameEntity entity = mock(GameEntity.class);
        Game game = mock(Game.class);

        when(repository.findGamesByDateAndPlayer(gameSaveId, playerId, date))
                .thenReturn(List.of(entity));
        when(mapper.toModel(entity)).thenReturn(game);

        // Act
        List<Game> result = provider.findEventGamesForPlayer(gameSaveId, playerId, date);

        // Assert
        assertThat(result).hasSize(1);
        assertThat(result).containsExactly(game);
        verify(repository).findGamesByDateAndPlayer(gameSaveId, playerId, date);
        verify(mapper).toModel(entity);
    }

    @Test
    void findEventGamesForPlayer_multipleGames_returnsMappedGames() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();
        Date date = Date.valueOf("2023-01-15");
        GameEntity entity1 = mock(GameEntity.class);
        GameEntity entity2 = mock(GameEntity.class);
        GameEntity entity3 = mock(GameEntity.class);
        Game game1 = mock(Game.class);
        Game game2 = mock(Game.class);
        Game game3 = mock(Game.class);

        when(repository.findGamesByDateAndPlayer(gameSaveId, playerId, date))
                .thenReturn(List.of(entity1, entity2, entity3));
        when(mapper.toModel(entity1)).thenReturn(game1);
        when(mapper.toModel(entity2)).thenReturn(game2);
        when(mapper.toModel(entity3)).thenReturn(game3);

        // Act
        List<Game> result = provider.findEventGamesForPlayer(gameSaveId, playerId, date);

        // Assert
        assertThat(result).hasSize(3);
        assertThat(result).containsExactly(game1, game2, game3);
        verify(repository).findGamesByDateAndPlayer(gameSaveId, playerId, date);
        verify(mapper, times(3)).toModel(any(GameEntity.class));
    }

    @Test
    void findEventGamesForPlayer_differentDates_callsRepositoryWithCorrectDate() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();
        Date date1 = Date.valueOf("2023-01-15");
        Date date2 = Date.valueOf("2023-07-26");

        when(repository.findGamesByDateAndPlayer(eq(gameSaveId), eq(playerId), any(Date.class)))
                .thenReturn(List.of());

        // Act
        provider.findEventGamesForPlayer(gameSaveId, playerId, date1);
        provider.findEventGamesForPlayer(gameSaveId, playerId, date2);

        // Assert
        verify(repository).findGamesByDateAndPlayer(gameSaveId, playerId, date1);
        verify(repository).findGamesByDateAndPlayer(gameSaveId, playerId, date2);
    }

}
