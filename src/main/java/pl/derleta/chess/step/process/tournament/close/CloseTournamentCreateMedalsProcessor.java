package pl.derleta.chess.step.process.tournament.close;

import org.springframework.stereotype.Component;
import pl.derleta.chess.domain.entity.game.save.GameSaveMedalEntity;
import pl.derleta.chess.domain.model.season.SeasonGroupPlayer;
import pl.derleta.chess.mapper.game.save.GameSaveMedalMapper;
import pl.derleta.chess.step.base.domain.type.StepType;
import pl.derleta.chess.step.base.process.ProcessorOrder;
import pl.derleta.chess.step.base.process.StepProcessor;
import pl.derleta.chess.step.base.processor.AListProcessor;
import pl.derleta.chess.step.base.registry.StepProcessorFor;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.service.provider.season.TournamentMedalCandidatesProcessProvider;
import pl.derleta.chess.step.service.updater.game.GameSaveMedalProcessUpdater;
import pl.derleta.chess.util.tournament.MedalUtils;

import java.util.List;
import java.util.Map;
import java.util.Objects;


/**
 * Processor for creating medals during the "Close Tournament" step.
 * This class extends the AListProcessor to handle the processing of
 * GameSaveMedalEntity objects based on tournament medal candidates.
 */
@Component
@StepProcessorFor(StepType.CLOSE_TOURNAMENT)
public class CloseTournamentCreateMedalsProcessor extends AListProcessor<GameSaveMedalEntity> {

    /**
     * Mapper for converting domain models to GameSaveMedalEntity objects.
     */
    private final GameSaveMedalMapper mapper;

    /**
     * Constructs the processor with the required updater and mapper.
     *
     * @param updater the updater responsible for handling GameSaveMedalEntity updates
     * @param mapper  the mapper for converting domain models to entities
     */
    public CloseTournamentCreateMedalsProcessor(GameSaveMedalProcessUpdater updater,
                                                GameSaveMedalMapper mapper) {
        super(
                updater,
                List.of(TournamentMedalCandidatesProcessProvider.class),
                ProcessorOrder.CLOSE_TOURNAMENT_CREATE_MEDALS
        );
        this.mapper = mapper;
    }

    /**
     * Processes the list of medal candidates and maps them to GameSaveMedalEntity objects.
     *
     * @param dataMap   a map containing data provided by various DataProviders
     * @param resultMap a map containing results from previous StepProcessors
     * @return a list of GameSaveMedalEntity objects representing the created medals
     * @throws NullPointerException if the candidate list is null
     */
    @Override
    protected List<GameSaveMedalEntity> processList(Map<Class<? extends DataProvider>, Object> dataMap, Map<Class<? extends StepProcessor>, Object> resultMap) {
        var candidates = getTypedList(resultMap, TournamentMedalCandidatesProcessProvider.class, SeasonGroupPlayer.class);
        Objects.requireNonNull(candidates, "SeasonGroupPlayer collection data cannot be null");
        var medalists = MedalUtils.findMedalists(candidates);
        return medalists.stream().map(mapper::toEntity).toList();
    }

}
