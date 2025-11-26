package pl.derleta.chess.step.process.tournament.close;

import org.springframework.stereotype.Component;
import pl.derleta.chess.domain.entity.game.save.GameSaveChessTitleEntity;
import pl.derleta.chess.domain.model.season.SeasonGroupPlayer;
import pl.derleta.chess.domain.model.temp.TempTournamentPhase;
import pl.derleta.chess.mapper.game.save.GameSaveChessTitleMapper;
import pl.derleta.chess.step.base.domain.type.StepType;
import pl.derleta.chess.step.base.process.ProcessorOrder;
import pl.derleta.chess.step.base.process.StepProcessor;
import pl.derleta.chess.step.base.processor.AListProcessor;
import pl.derleta.chess.step.base.registry.StepProcessorFor;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.service.provider.game.ChessTitleCandidatesFromTournamentProcessProvider;
import pl.derleta.chess.step.service.provider.template.TempTournamentPhaseProcessProvider;
import pl.derleta.chess.step.service.updater.game.GameSaveChessTitleProcessUpdater;
import pl.derleta.chess.util.ChessTitlesUtil;

import java.util.List;
import java.util.Map;


/**
 * Processor for creating chess titles during the "Close Tournament" step.
 * This class extends the generic `AListProcessor` to handle the processing of
 * chess titles and their mapping to entities.
 * <p>
 * The processor is annotated with `@StepProcessorFor` to indicate that it is
 * responsible for the `StepType.CLOSE_TOURNAMENT` step.
 */
@Component
@StepProcessorFor(StepType.CLOSE_TOURNAMENT)
public class CloseTournamentCreateChessTitlesProcessor extends AListProcessor<GameSaveChessTitleEntity> {

    private final GameSaveChessTitleMapper mapper;

    /**
     * Constructs a new instance of the processor.
     *
     * @param updater The updater responsible for handling updates during the processing step.
     * @param mapper  The mapper used to convert chess titles to their corresponding entities.
     */
    public CloseTournamentCreateChessTitlesProcessor(GameSaveChessTitleProcessUpdater updater,
                                                     GameSaveChessTitleMapper mapper) {
        super(
                updater,
                List.of(ChessTitleCandidatesFromTournamentProcessProvider.class, TempTournamentPhaseProcessProvider.class),
                ProcessorOrder.CLOSE_TOURNAMENT_CREATE_CHESS_TITLES
        );
        this.mapper = mapper;
    }

    /**
     * Processes the list of chess titles and title candidates to generate new chess title entities.
     *
     * @param dataMap   A map containing data provided by the required data providers.
     *                  Expected keys:
     *                  - `ChessTitleProcessorProvider.class` with a value of `List<ChessTitle>`.
     *                  - `ChessTitleCandidatesFromTournamentProcessorProvider.class` with a value of `List<SeasonGroupPlayer>`.
     *                  - `TempTournamentPhaseProcessProvider.class` with a value of `List<TempTournamentPhase>`.
     * @param resultMap A map containing results from previous processors.
     * @return A list of `GameSaveChessTitleEntity` objects representing the new chess titles.
     */
    @Override
    protected List<GameSaveChessTitleEntity> processList(Map<Class<? extends DataProvider>, Object> dataMap, Map<Class<? extends StepProcessor>, Object> resultMap) {
        var titleCandidates = getTypedList(dataMap, ChessTitleCandidatesFromTournamentProcessProvider.class, SeasonGroupPlayer.class);
        var tempPhase = getTypedList(dataMap, TempTournamentPhaseProcessProvider.class, TempTournamentPhase.class);
        var result = ChessTitlesUtil.getNewTournamentChessTitles(titleCandidates, tempPhase);
        return result.stream().map(mapper::toEntity).toList();
    }

}
