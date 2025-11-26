package pl.derleta.chess.step.process.phase.create;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import pl.derleta.chess.domain.entity.season.SeasonGroupPlayerEntity;
import pl.derleta.chess.domain.model.season.SeasonGroupPlayer;
import pl.derleta.chess.domain.model.season.SeasonPhaseGroup;
import pl.derleta.chess.mapper.season.SeasonGroupPlayerMapper;
import pl.derleta.chess.step.base.domain.model.PreviousSeasonGroupPlayerModel;
import pl.derleta.chess.step.service.provider.model.PreSeasonGroupPlayerProcessProvider;
import pl.derleta.chess.step.service.raw.season.RawSeasonGroupPlayerProcessUpdater;
import pl.derleta.chess.util.tournament.GroupPlayerUtils;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;


class CreatePreSeasonGroupPlayersProcessorTest {


    private final SeasonGroupPlayerMapper mapper = mock(SeasonGroupPlayerMapper.class);
    private final RawSeasonGroupPlayerProcessUpdater updater = mock(RawSeasonGroupPlayerProcessUpdater.class);

    private final CreatePreSeasonGroupPlayersProcessor processor =
            new CreatePreSeasonGroupPlayersProcessor(updater, mapper);

    @Test
    void processList_mapsResultCorrectly() {
        // Arrange
        PreviousSeasonGroupPlayerModel preModel = mock(PreviousSeasonGroupPlayerModel.class);
        SeasonGroupPlayer model = mock(SeasonGroupPlayer.class);
        SeasonPhaseGroup group = mock(SeasonPhaseGroup.class);
        SeasonGroupPlayerEntity entity = mock(SeasonGroupPlayerEntity.class);

        Map<Class<? extends pl.derleta.chess.step.base.service.provider.DataProvider>, Object> dataMap =
                Map.of(PreSeasonGroupPlayerProcessProvider.class, preModel);
        Map<Class<? extends pl.derleta.chess.step.base.process.StepProcessor>, Object> resultMap =
                Map.of(CreateSeasonPhasesProcessor.class, List.of(group));

        // Mock util
        try (var utilities = Mockito.mockStatic(GroupPlayerUtils.class)) {
            utilities.when(() -> GroupPlayerUtils.buildPreSeasonPhaseGroups(preModel, List.of(group)))
                    .thenReturn(List.of(model));
            when(mapper.toEntity(model)).thenReturn(entity);

            // Act
            List<SeasonGroupPlayerEntity> result = processor.processList(dataMap, resultMap);

            // Assert
            assertEquals(1, result.size());
            assertEquals(entity, result.getFirst());
        }
    }

    @Test
    void processList_nullPreSeasonGroupPlayerData_throwsException() {
        Map<Class<? extends pl.derleta.chess.step.base.service.provider.DataProvider>, Object> dataMap = Map.of();
        Map<Class<? extends pl.derleta.chess.step.base.process.StepProcessor>, Object> resultMap = Map.of();

        assertThrows(IllegalArgumentException.class, () -> processor.processList(dataMap, resultMap));
    }

}
