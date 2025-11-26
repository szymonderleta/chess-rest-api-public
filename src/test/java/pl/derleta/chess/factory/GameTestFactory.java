package pl.derleta.chess.factory;

import pl.derleta.chess.domain.entity.dbenum.game.GameResultEntity;
import pl.derleta.chess.domain.entity.dbenum.game.GameScoreTypeEntity;
import pl.derleta.chess.domain.entity.game.GameEntity;
import pl.derleta.chess.domain.entity.game.GameScoreEntity;
import pl.derleta.chess.domain.entity.game.id.GameScoreId;
import pl.derleta.chess.domain.entity.reference.BoardThemeEntity;
import pl.derleta.chess.domain.entity.reference.GameTypeEntity;
import pl.derleta.chess.domain.model.dbenum.game.GameResult;
import pl.derleta.chess.domain.model.dbenum.game.GameScoreType;
import pl.derleta.chess.domain.model.game.Game;
import pl.derleta.chess.domain.model.game.GameScore;
import pl.derleta.chess.domain.model.game.save.GameSavePlayer;
import pl.derleta.chess.domain.model.reference.GameType;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.mockito.Answers.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class GameTestFactory {

    public static final GameScore WIN_SCORE = createWinScore();
    public static final GameScore DRAW_SCORE = createDrawScore();
    public static final GameScore LOSE_SCORE = createLoseScore();

    public static GameTypeEntity createGameTypeEntity() {
        Integer id = 1;
        BoardThemeEntity boardThemeEntity = BoardThemeTestFactory.createBoardThemeEntity();
        GameTypeEntity entity = new GameTypeEntity();
        entity.setId(id);
        entity.setName("Standard");
        entity.setBoardTheme(boardThemeEntity);
        return entity;
    }


    public static GameScoreEntity createGameScoreEntityWin(UUID gameId, UUID playerId) {
        GameScoreId id = new GameScoreId();
        id.setGameId(gameId);
        id.setPlayerId(playerId);

        GameScoreEntity entity = new GameScoreEntity();
        entity.setId(id);
        entity.setIsWhite(true);
        entity.setType(createGameScoreTypeWinEntity());
        entity.setResult(createGameResultWinEntity());
        entity.setPoints(BigDecimal.valueOf(1.0));
        entity.setCreatedAt(Timestamp.valueOf(LocalDateTime.now()));

        return entity;
    }

    public static GameScoreEntity createGameScoreEntityLose(UUID gameId, UUID playerId) {
        GameScoreId id = new GameScoreId();
        id.setGameId(gameId);
        id.setPlayerId(playerId);

        GameScoreEntity entity = new GameScoreEntity();
        entity.setId(id);
        entity.setIsWhite(false);
        entity.setType(createGameScoreTypeWinEntity());
        entity.setResult(createGameResultLoseEntity());
        entity.setPoints(BigDecimal.valueOf(0.0));
        entity.setCreatedAt(Timestamp.valueOf(LocalDateTime.now()));

        return entity;
    }

    public static GameEntity createGameEntity() {
        UUID id = UUID.randomUUID();
        UUID gameSaveId = UUID.randomUUID();
        UUID sessionId = UUID.randomUUID();

        GameEntity entity = new GameEntity();
        entity.setId(id);
        entity.setName("Test Game");
        entity.setGameSaveId(gameSaveId);
        entity.setSeasonId(sessionId);
        entity.setWhitePlayer(PlayerTestFactory.createGameSavePlayerEntityWhite(true, null));
        entity.setBlackPlayer(PlayerTestFactory.createGameSavePlayerEntityBlack(true, null));
        entity.setStatus(StatusTestFactory.createStatusEntityInProgress());
        entity.setRules(RulesTestFactory.createRulesEntity());
        entity.setGameType(GameTestFactory.createGameTypeEntity());
        entity.setTournament(TournamentTestFactory.createTournamentEntity());

        entity.setPhaseId(1);
        entity.setGroupId(1);
        entity.setDate(Date.valueOf("2023-10-01"));

        entity.setWhitePlayerScore(createGameScoreEntityWin(id, entity.getWhitePlayer().getId()));
        entity.setBlackPlayerScore(createGameScoreEntityLose(id, entity.getBlackPlayer().getId()));

        entity.setUpdatedAt(Timestamp.valueOf(LocalDateTime.now()));
        entity.setCreatedAt(Timestamp.valueOf(LocalDateTime.now()));

        return entity;
    }


    public static GameType createGameType() {
        return new GameType(
                1,
                "Standard",
                BoardThemeTestFactory.createBoardTheme()
        );
    }

    public static Game createGame() {
        UUID id = UUID.randomUUID();
        UUID gameSaveId = UUID.randomUUID();
        UUID sessionId = UUID.randomUUID();

        GameSavePlayer gameSavePlayerWhite = PlayerTestFactory.createGameSavePlayerWhite(true, null);
        GameSavePlayer gameSavePlayerBlack = PlayerTestFactory.createGameSavePlayerBlack(true, null);

        return new Game(
                id,
                "Test Game",
                gameSaveId,
                sessionId,
                gameSavePlayerWhite,
                gameSavePlayerBlack,
                StatusTestFactory.createStatusCompleted(),
                RulesTestFactory.createRules(),
                GameTestFactory.createGameType(),
                TournamentTestFactory.createTournament(),
                1,
                1,
                1,
                Date.valueOf("2023-10-01"),
                createGameScoreWin(id, gameSavePlayerWhite.id()),
                createGameScoreLose(id, gameSavePlayerBlack.id()),
                Timestamp.valueOf(LocalDateTime.now()),
                Timestamp.valueOf(LocalDateTime.now())
        );
    }

    public static Game createGameWithTournamentId(UUID gameSavePlayerId, int tournamentId) {
        UUID id = UUID.randomUUID();
        UUID gameSaveId = UUID.randomUUID();
        UUID sessionId = UUID.randomUUID();

        GameSavePlayer gameSavePlayerWhite = PlayerTestFactory.createGameSavePlayer(gameSavePlayerId, 123L);
        GameSavePlayer gameSavePlayerBlack = PlayerTestFactory.createGameSavePlayerBlack(true, null);

        return new Game(
                id,
                "Test Game",
                gameSaveId,
                sessionId,
                gameSavePlayerWhite,
                gameSavePlayerBlack,
                StatusTestFactory.createStatusCompleted(),
                RulesTestFactory.createRules(),
                GameTestFactory.createGameType(),
                TournamentTestFactory.createTournament(tournamentId),
                1,
                1,
                1,
                Date.valueOf("2023-10-01"),
                createGameScoreWin(id, gameSavePlayerWhite.id()),
                createGameScoreLose(id, gameSavePlayerBlack.id()),
                Timestamp.valueOf(LocalDateTime.now()),
                Timestamp.valueOf(LocalDateTime.now())
        );
    }

    public static Game createWinCheckmateGameAsWhite(UUID gameSavePlayerId) {
        UUID id = UUID.randomUUID();
        UUID gameSaveId = UUID.randomUUID();
        UUID sessionId = UUID.randomUUID();

        GameSavePlayer gameSavePlayerWhite = PlayerTestFactory.createGameSavePlayer(gameSavePlayerId, 123L);
        GameSavePlayer gameSavePlayerBlack = PlayerTestFactory.createGameSavePlayerBlack(true, null);

        return new Game(
                id,
                "Test Game",
                gameSaveId,
                sessionId,
                gameSavePlayerWhite,
                gameSavePlayerBlack,
                StatusTestFactory.createStatusCompleted(),
                RulesTestFactory.createRules(),
                GameTestFactory.createGameType(),
                TournamentTestFactory.createTournament(),
                1,
                1,
                1,
                Date.valueOf("2023-10-01"),
                createGameScoreWinByCheckmate(id, gameSavePlayerWhite.id()),
                createGameScoreLose(id, gameSavePlayerBlack.id()),
                Timestamp.valueOf(LocalDateTime.now()),
                Timestamp.valueOf(LocalDateTime.now())
        );
    }

    public static Game createGameAsBlackAndWin(UUID gameSavePlayerId) {
        UUID id = UUID.randomUUID();
        UUID gameSaveId = UUID.randomUUID();
        UUID sessionId = UUID.randomUUID();

        GameSavePlayer gameSavePlayerWhite = PlayerTestFactory.createGameSavePlayerWhite(true, null);
        GameSavePlayer gameSavePlayerBlack = PlayerTestFactory.createGameSavePlayer(gameSavePlayerId, 123L);

        return new Game(
                id,
                "Test Game",
                gameSaveId,
                sessionId,
                gameSavePlayerWhite,
                gameSavePlayerBlack,
                StatusTestFactory.createStatusCompleted(),
                RulesTestFactory.createRules(),
                GameTestFactory.createGameType(),
                TournamentTestFactory.createTournament(),
                1,
                1,
                1,
                Date.valueOf("2023-10-01"),
                createGameScoreLose(id, gameSavePlayerWhite.id()),
                createGameScoreWin(id, gameSavePlayerBlack.id()),
                Timestamp.valueOf(LocalDateTime.now()),
                Timestamp.valueOf(LocalDateTime.now())
        );
    }

    public static Game createGameAsBlack(UUID gameSavePlayerId) {
        UUID id = UUID.randomUUID();
        UUID gameSaveId = UUID.randomUUID();
        UUID sessionId = UUID.randomUUID();

        GameSavePlayer gameSavePlayerWhite = PlayerTestFactory.createGameSavePlayerWhite(true, null);
        GameSavePlayer gameSavePlayerBlack = PlayerTestFactory.createGameSavePlayer(gameSavePlayerId, 123L);

        return new Game(
                id,
                "Test Game",
                gameSaveId,
                sessionId,
                gameSavePlayerWhite,
                gameSavePlayerBlack,
                StatusTestFactory.createStatusCompleted(),
                RulesTestFactory.createRules(),
                GameTestFactory.createGameType(),
                TournamentTestFactory.createTournament(),
                1,
                1,
                1,
                Date.valueOf("2023-10-01"),
                createGameScoreWin(id, gameSavePlayerWhite.id()),
                createGameScoreLose(id, gameSavePlayerBlack.id()),
                Timestamp.valueOf(LocalDateTime.now()),
                Timestamp.valueOf(LocalDateTime.now())
        );
    }

    public static Game createGame(UUID gameSavePlayerId, GameResult gameResult) {
        UUID id = UUID.randomUUID();
        UUID gameSaveId = UUID.randomUUID();
        UUID sessionId = UUID.randomUUID();

        GameSavePlayer gameSavePlayerWhite = PlayerTestFactory.createGameSavePlayerWhite(true, null);
        GameSavePlayer gameSavePlayerBlack = PlayerTestFactory.createGameSavePlayerBlack(true, null);

        return new Game(
                id,
                "Test Game",
                gameSaveId,
                sessionId,
                gameSavePlayerWhite,
                gameSavePlayerBlack,
                StatusTestFactory.createStatusCompleted(),
                RulesTestFactory.createRules(),
                GameTestFactory.createGameType(),
                TournamentTestFactory.createTournament(),
                1,
                1,
                1,
                Date.valueOf("2023-10-01"),
                createGameScore(id, gameSavePlayerId, gameResult),
                createGameScoreLose(id, gameSavePlayerBlack.id()),
                Timestamp.valueOf(LocalDateTime.now()),
                Timestamp.valueOf(LocalDateTime.now())
        );
    }

    public static GameScoreTypeEntity createGameScoreTypeWinEntity() {
        GameScoreTypeEntity entity = new GameScoreTypeEntity();
        entity.setId((byte) 1);
        entity.setCode("WHITE_WIN_CHECKMATE");
        entity.setName("White Win Checkmate");
        entity.setDescription("White wins by checkmate");
        entity.setPointsWhite(BigDecimal.valueOf(1.0));
        entity.setPointsBlack(BigDecimal.valueOf(0.0));
        entity.setSortOrder((byte) 10);
        entity.setIsActive(true);
        entity.setCreatedAt(Timestamp.valueOf(LocalDateTime.now()));

        return entity;
    }

    public static GameResultEntity createGameResultWinEntity() {
        GameResultEntity entity = new GameResultEntity();
        entity.setId((byte) 1);
        entity.setCode("WIN");
        entity.setName("Win");
        entity.setPoints(BigDecimal.valueOf(1.0));
        entity.setSortOrder((byte) 10);
        entity.setIsActive(true);
        entity.setCreatedAt(Timestamp.valueOf(LocalDateTime.now()));

        return entity;
    }

    public static GameResultEntity createGameResultLoseEntity() {
        GameResultEntity entity = new GameResultEntity();
        entity.setId((byte) 2);
        entity.setCode("LOSS");
        entity.setName("Lose");
        entity.setPoints(BigDecimal.valueOf(0.0));
        entity.setSortOrder((byte) 20);
        entity.setIsActive(true);
        entity.setCreatedAt(Timestamp.valueOf(LocalDateTime.now()));

        return entity;
    }

    public static GameScoreEntity createGameScoreWinEntity() {
        GameScoreId id = new GameScoreId();
        id.setGameId(UUID.randomUUID());
        id.setPlayerId(UUID.randomUUID());

        GameScoreEntity entity = new GameScoreEntity();
        entity.setId(id);
        entity.setIsWhite(true);
        entity.setType(createGameScoreTypeWinEntity());
        entity.setResult(createGameResultWinEntity());
        entity.setPoints(BigDecimal.valueOf(1.0));
        entity.setCreatedAt(Timestamp.valueOf(LocalDateTime.now()));

        return entity;
    }

    public static GameResult createGameResultWin() {
        return new GameResult(
                (byte) 1,
                "WIN",
                "Win",
                BigDecimal.valueOf(1.0),
                (byte) 10,
                true,
                Timestamp.valueOf(LocalDateTime.now())
        );
    }

    public static GameResult createGameResultLose() {
        return new GameResult(
                (byte) 3,
                "LOSS",
                "Lose",
                BigDecimal.valueOf(0.0),
                (byte) 30,
                true,
                Timestamp.valueOf(LocalDateTime.now())
        );
    }

    public static GameResult createGameResultDraw() {
        return new GameResult(
                (byte) 2,
                "DRAW",
                "Draw",
                BigDecimal.valueOf(0.5),
                (byte) 20,
                true,
                Timestamp.valueOf(LocalDateTime.now())
        );
    }

    public static GameScoreType createGameScoreTypeWin() {
        return new GameScoreType(
                (byte) 1,
                "WHITE_WIN_CHECKMATE",
                "White wins by checkmate",
                "Victory by white through checkmate",
                BigDecimal.valueOf(1.0),
                BigDecimal.valueOf(0.0),
                (byte) 10,
                true,
                Timestamp.valueOf(LocalDateTime.now())
        );
    }

    public static GameScoreType createGameScoreTypeWinCheckmate() {
        return new GameScoreType(
                (byte) 1,
                "WHITE_WIN_CHECKMATE",
                "White wins by checkmate",
                "Victory by white through checkmate",
                BigDecimal.valueOf(1.0),
                BigDecimal.valueOf(0.0),
                (byte) 10,
                true,
                Timestamp.valueOf(LocalDateTime.now())
        );
    }

    public static GameScore createGameScoreWin(UUID gameId, UUID playerId) {
        return new GameScore(
                gameId,
                playerId,
                true,
                createGameScoreTypeWin(),
                createGameResultWin(),
                BigDecimal.valueOf(1.0),
                Timestamp.valueOf(LocalDateTime.now())
        );
    }

    public static GameScore createGameScoreWinByCheckmate(UUID gameId, UUID playerId) {
        return new GameScore(
                gameId,
                playerId,
                true,
                createGameScoreTypeWinCheckmate(),
                createGameResultWin(),
                BigDecimal.valueOf(1.0),
                Timestamp.valueOf(LocalDateTime.now())
        );
    }

    public static GameScore createGameScoreLose(UUID gameId, UUID playerId) {
        return new GameScore(
                gameId,
                playerId,
                true,
                createGameScoreTypeWin(),
                createGameResultLose(),
                BigDecimal.valueOf(0.0),
                Timestamp.valueOf(LocalDateTime.now())
        );
    }

    public static GameScore createGameScore(UUID gameId, UUID playerId, GameResult gameResult) {
        return new GameScore(
                gameId,
                playerId,
                true,
                createGameScoreTypeWin(),
                gameResult,
                BigDecimal.valueOf(0.0),
                Timestamp.valueOf(LocalDateTime.now())
        );
    }

    public static Game createGameWithoutScores(UUID playerId) {
        return new Game(
                UUID.randomUUID(),
                "Test Game No Scores",
                UUID.randomUUID(),
                UUID.randomUUID(),
                PlayerTestFactory.createGameSavePlayer(playerId, 123L),
                PlayerTestFactory.createGameSavePlayerBlack(true, null),
                StatusTestFactory.createStatusNotStarted(),
                null,
                null,
                TournamentTestFactory.createTournament(),
                1,
                1,
                1,
                Date.valueOf("2023-10-01"),
                null,
                null,
                Timestamp.valueOf(LocalDateTime.now()),
                Timestamp.valueOf(LocalDateTime.now())
        );
    }

    private static GameScore createWinScore() {
        GameScore score = mock(GameScore.class, RETURNS_DEEP_STUBS);
        when(score.isWinScore()).thenReturn(true);
        when(score.isDrawScore()).thenReturn(false);
        when(score.isLoseScore()).thenReturn(false);
        return score;
    }

    private static GameScore createDrawScore() {
        GameScore score = mock(GameScore.class, RETURNS_DEEP_STUBS);
        when(score.isWinScore()).thenReturn(false);
        when(score.isDrawScore()).thenReturn(true);
        when(score.isLoseScore()).thenReturn(false);
        return score;
    }

    private static GameScore createLoseScore() {
        GameScore score = mock(GameScore.class, RETURNS_DEEP_STUBS);
        when(score.isWinScore()).thenReturn(false);
        when(score.isDrawScore()).thenReturn(false);
        when(score.isLoseScore()).thenReturn(true);
        return score;
    }

}
