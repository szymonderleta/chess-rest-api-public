package pl.derleta.chess.step.process.season.create;

import org.junit.jupiter.api.Test;
import pl.derleta.chess.domain.model.game.save.GameSave;
import pl.derleta.chess.domain.model.game.save.GameSavePlayer;
import pl.derleta.chess.domain.model.game.save.GameSaveSeason;
import pl.derleta.chess.domain.model.reference.Ranking;
import pl.derleta.chess.step.base.factory.StatusFactory;
import pl.derleta.chess.domain.raw.GameSaveRankingSeasonRaw;
import pl.derleta.chess.step.base.process.StepProcessor;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.service.provider.game.GameSavePlayerProcessProvider;
import pl.derleta.chess.step.service.raw.game.RawRankingSeasonProcessUpdater;

import java.sql.Date;
import java.sql.Timestamp;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;


class CreateRankingSeasonProcessorTest {

    private final RawRankingSeasonProcessUpdater updater = mock(RawRankingSeasonProcessUpdater.class);
    private final CreateRankingSeasonProcessor processor = new CreateRankingSeasonProcessor(updater);

    @Test
    void processList_validInput_returnsRawList() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        GameSave gameSave = new GameSave(
                gameSaveId, "gs", gameSaveId, 1L,
                StatusFactory.IN_PROGRESS,
                new Date(System.currentTimeMillis()), 2024, 1,
                null, 0.0f,
                new Timestamp(System.currentTimeMillis()), new Timestamp(System.currentTimeMillis())
        );
        Ranking ranking = new Ranking(2025, "R");
        GameSaveSeason season = new GameSaveSeason(UUID.randomUUID(), gameSave, "Season", StatusFactory.IN_PROGRESS, 2025, ranking,
                new Timestamp(System.currentTimeMillis()), new Timestamp(System.currentTimeMillis()));

        GameSavePlayer p1 = new GameSavePlayer(UUID.randomUUID(), gameSaveId, 10L, "A", "B", null, null, null,
                new Date(System.currentTimeMillis()), 20, true, null, List.of(), null,
                new Timestamp(System.currentTimeMillis()), new Timestamp(System.currentTimeMillis()));
        GameSavePlayer p2 = new GameSavePlayer(UUID.randomUUID(), gameSaveId, 11L, "C", "D", null, null, null,
                new Date(System.currentTimeMillis()), 21, true, null, List.of(), null,
                new Timestamp(System.currentTimeMillis()), new Timestamp(System.currentTimeMillis()));

        Map<Class<? extends DataProvider>, Object> dataMap = Map.of(
                GameSavePlayerProcessProvider.class, List.of(p1, p2)
        );
        Map<Class<? extends StepProcessor>, Object> resultMap = Map.of(
                CreateGameSeasonProcessor.class, season
        );

        // Act
        List<GameSaveRankingSeasonRaw> raws = processor.processList(dataMap, resultMap);

        // Assert
        assertEquals(2, raws.size());
        assertEquals(gameSaveId, raws.getFirst().gameSaveId());
        assertEquals(ranking.id(), raws.getFirst().rankingId());
        assertEquals(p1.id(), raws.getFirst().gameSavePlayerId());
        assertEquals(p2.id(), raws.get(1).gameSavePlayerId());
    }

    @Test
    void processList_emptyPlayers_throwsIllegalArgumentException() {
        // Arrange
        Map<Class<? extends DataProvider>, Object> dataMap = Map.of(
                GameSavePlayerProcessProvider.class, List.of()
        );
        Map<Class<? extends StepProcessor>, Object> resultMap = Map.of(
                CreateGameSeasonProcessor.class, mock(GameSaveSeason.class)
        );

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> processor.processList(dataMap, resultMap));
    }

    @Test
    void processList_nullMiddlePlayer_throwsNullPointerException() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        GameSave gameSave = new GameSave(
                gameSaveId, "gs", gameSaveId, 1L,
                StatusFactory.IN_PROGRESS,
                new Date(System.currentTimeMillis()), 2024, 1,
                null, 0.0f,
                new Timestamp(System.currentTimeMillis()), new Timestamp(System.currentTimeMillis())
        );
        Ranking ranking = new Ranking(2025, "R");
        GameSaveSeason season = new GameSaveSeason(UUID.randomUUID(), gameSave, "Season", StatusFactory.IN_PROGRESS, 2025, ranking,
                new Timestamp(System.currentTimeMillis()), new Timestamp(System.currentTimeMillis()));

        GameSavePlayer ok = new GameSavePlayer(UUID.randomUUID(), gameSaveId, 10L, "A", "B", null, null, null,
                new Date(System.currentTimeMillis()), 20, true, null, List.of(), null,
                new Timestamp(System.currentTimeMillis()), new Timestamp(System.currentTimeMillis()));

        Map<Class<? extends DataProvider>, Object> dataMap = Map.of(
                GameSavePlayerProcessProvider.class, java.util.Arrays.asList(ok, null)
        );
        Map<Class<? extends StepProcessor>, Object> resultMap = Map.of(
                CreateGameSeasonProcessor.class, season
        );

        // Act & Assert
        assertThrows(NullPointerException.class, () -> processor.processList(dataMap, resultMap));
    }

    @Test
    void processList_missingGameSaveSeasonResult_throwsIllegalArgumentException() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        GameSavePlayer p = new GameSavePlayer(UUID.randomUUID(), gameSaveId, 10L, "A", "B", null, null, null,
                new Date(System.currentTimeMillis()), 20, true, null, List.of(), null,
                new Timestamp(System.currentTimeMillis()), new Timestamp(System.currentTimeMillis()));

        Map<Class<? extends DataProvider>, Object> dataMap = Map.of(
                GameSavePlayerProcessProvider.class, List.of(p)
        );
        Map<Class<? extends StepProcessor>, Object> resultMap = Map.of();

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> processor.processList(dataMap, resultMap));
    }
}
