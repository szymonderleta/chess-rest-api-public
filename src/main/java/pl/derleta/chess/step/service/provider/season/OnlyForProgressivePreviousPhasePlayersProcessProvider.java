package pl.derleta.chess.step.service.provider.season;

import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.model.ModelData;
import pl.derleta.chess.domain.model.game.save.GameSave;
import pl.derleta.chess.service.season.SeasonGroupPlayerProvider;
import pl.derleta.chess.service.season.SeasonTournamentPhaseProvider;
import pl.derleta.chess.service.season.SeasonTournamentProvider;
import pl.derleta.chess.step.base.domain.StepDataResult;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.base.util.DataForProcessorUtil;
import pl.derleta.chess.util.tournament.TournamentUtils;

import java.util.List;
import java.util.UUID;


/**
 * Service provider for processing data related to players in the previous phase
 * of a progressive tournament. Implements the DataProvider interface.
 */
@Service
@RequiredArgsConstructor
public class OnlyForProgressivePreviousPhasePlayersProcessProvider implements DataProvider {

    @NonNull
    private final SeasonGroupPlayerProvider provider;

    @NonNull
    private final SeasonTournamentPhaseProvider phaseProvider;

    @NonNull
    private final SeasonTournamentProvider tournamentProvider;

    /**
     * Unsupported operation for this provider. Throws an exception if called.
     *
     * @param gameSaveId the unique identifier of the game save.
     * @throws UnsupportedOperationException always thrown when this method is called.
     */
    @Override
    public StepDataResult<? extends ModelData> getDataForProcessor(UUID gameSaveId) {
        throw new UnsupportedOperationException("This method is not supported for this provider");
    }

    /**
     * Retrieves data for the processor based on the current game save step.
     * Filters players from the previous phase of a progressive tournament.
     *
     * @param gameSaveId the unique identifier of the game save.
     * @param args       additional arguments, expected to include the current game save step.
     * @return a StepDataResult containing the players from the previous phase,
     * or an empty result if the tournament is not progressive.
     */
    @Override
    public StepDataResult<? extends ModelData> getDataForProcessor(UUID gameSaveId, Object... args) {
        GameSave gameSave = DataForProcessorUtil.extractSingleGameSaveArg(args);
        var tournamentId = gameSave.tournamentId();

        var tournament = tournamentProvider.findById(tournamentId);
        if (!TournamentUtils.PROGRESSIVE_TOURNAMENT_TYPE_IDS.contains(tournament.tournamentId())) {
            return new StepDataResult<>(List.of());
        }

        var phaseId = phaseProvider.findPreviousPhase(gameSave.phaseId()).id();
        var players = provider.findAllByPhaseId(phaseId);
        return new StepDataResult<>(players);
    }

}
