package pl.derleta.chess.step.process.season.close;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import pl.derleta.chess.domain.entity.game.save.GameSaveChessTitleEntity;
import pl.derleta.chess.domain.model.ModelData;
import pl.derleta.chess.domain.model.game.save.GameSaveChessTitle;
import pl.derleta.chess.domain.model.game.save.GameSaveRankingSeason;
import pl.derleta.chess.mapper.game.save.GameSaveChessTitleMapper;
import pl.derleta.chess.step.base.ProcessingContext;
import pl.derleta.chess.step.base.process.StepProcessor;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.service.provider.game.ChessTitleCandidatesFromSeasonRankingProcessProvider;
import pl.derleta.chess.step.service.updater.game.GameSaveChessTitleProcessUpdater;
import pl.derleta.chess.util.ChessTitlesUtil;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;


class AddSeasonChessTitlesProcessorTest {

    private final GameSaveChessTitleMapper mapper = mock(GameSaveChessTitleMapper.class);
    private final GameSaveChessTitleProcessUpdater updater = mock(GameSaveChessTitleProcessUpdater.class);

    private final AddSeasonChessTitlesProcessor processor =
            new AddSeasonChessTitlesProcessor(updater, mapper);

    @Test
    void processList_validCandidates_returnsMappedEntities() {
        // Arrange
        GameSaveRankingSeason candidate = mock(GameSaveRankingSeason.class);
        List<GameSaveRankingSeason> candidates = List.of(candidate);
        Map<Class<? extends DataProvider>, Object> dataMap = Map.of(
                ChessTitleCandidatesFromSeasonRankingProcessProvider.class, candidates
        );
        Map<Class<? extends StepProcessor>, Object> resultMap = Map.of();

        GameSaveChessTitle model = mock(GameSaveChessTitle.class);
        GameSaveChessTitleEntity entity = mock(GameSaveChessTitleEntity.class);

        try (var utilities = Mockito.mockStatic(ChessTitlesUtil.class)) {
            utilities.when(() -> ChessTitlesUtil.getNewSeasonChessTitles(candidates))
                    .thenReturn(List.of(model));
            when(mapper.toEntity(model)).thenReturn(entity);

            // Act
            List<GameSaveChessTitleEntity> result = processor.processList(dataMap, resultMap);

            // Assert
            assertEquals(1, result.size());
            assertSame(entity, result.getFirst());
            verify(mapper, times(1)).toEntity(model);
        }
    }

    @Test
    void processList_missingCandidates_throwsIllegalArgumentException() {
        // Arrange
        Map<Class<? extends DataProvider>, Object> dataMap = Map.of();
        Map<Class<? extends StepProcessor>, Object> resultMap = Map.of();

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> processor.processList(dataMap, resultMap));
    }

    @Test
    void process_updatesContext_savesAndStoresResults() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        Map<Class<? extends DataProvider>, Object> dataMap = new HashMap<>();
        Map<Class<? extends StepProcessor>, Boolean> flags = new HashMap<>();

        GameSaveRankingSeason candidate = mock(GameSaveRankingSeason.class);
        List<GameSaveRankingSeason> candidates = List.of(candidate);
        dataMap.put(ChessTitleCandidatesFromSeasonRankingProcessProvider.class, candidates);

        ProcessingContext context = ProcessingContext.builder()
                .gameSaveId(gameSaveId)
                .data(dataMap)
                .processFlags(flags)
                .build();

        GameSaveChessTitle model = mock(GameSaveChessTitle.class);
        GameSaveChessTitleEntity entity = mock(GameSaveChessTitleEntity.class);

        try (var utilities = Mockito.mockStatic(ChessTitlesUtil.class)) {
            utilities.when(() -> ChessTitlesUtil.getNewSeasonChessTitles(candidates))
                    .thenReturn(List.of(model));
            when(mapper.toEntity(model)).thenReturn(entity);

            // Ensure that save returns a non-empty list of ModelData
            when(updater.save(any())).thenReturn(List.of(mock(ModelData.class)));

            // Act
            processor.process(context);

            // Assert
            assertTrue(context.getProcessFlags().getOrDefault(AddSeasonChessTitlesProcessor.class, false));
            assertNotNull(context.getResults().get(AddSeasonChessTitlesProcessor.class));
            verify(updater, times(1)).save(any());
        }
    }
}
