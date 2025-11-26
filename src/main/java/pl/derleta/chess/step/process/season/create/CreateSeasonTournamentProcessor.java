package pl.derleta.chess.step.process.season.create;

import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import pl.derleta.chess.domain.model.game.save.GameSaveSeason;
import pl.derleta.chess.domain.model.reference.tournament.Tournament;
import pl.derleta.chess.domain.raw.SeasonTournamentRaw;
import pl.derleta.chess.step.base.domain.type.StepType;
import pl.derleta.chess.step.base.process.ProcessorOrder;
import pl.derleta.chess.step.base.process.StepProcessor;
import pl.derleta.chess.step.base.processor.AListProcessor;
import pl.derleta.chess.step.base.registry.StepProcessorFor;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.service.provider.reference.TournamentProcessProvider;
import pl.derleta.chess.step.service.raw.season.RawSeasonTournamentProcessUpdater;

import java.util.List;
import java.util.Map;
import java.util.Objects;


/**
 * Processor implementation responsible for creating raw data for season tournaments within a game save season.
 * This processor handles the transformation of tournament data into {@code SeasonTournamentRaw} objects
 * that are linked to relevant game save seasons.
 * <p>
 * This class extends the {@code AListProcessor} to process a list of tournaments and generate
 * their corresponding season tournament data. The processed data is later saved using the associated
 * {@code RawSeasonTournamentProcessUpdater}.
 * <p>
 * The processor is declared as a Spring component and is associated with the step type {@code CREATE_SEASON}
 * via the {@code StepProcessorFor} annotation. It collaborates with other processors and data providers
 * to perform its task within a processing pipeline.
 */
@Component
@StepProcessorFor(StepType.CREATE_SEASON)
public class CreateSeasonTournamentProcessor extends AListProcessor<SeasonTournamentRaw> {

    /**
     * Constructs an instance of CreateSeasonTournamentProcessor. This processor is designed to handle
     * the creation of season tournaments for a game save season. It relies on predefined data providers
     * and processors to execute its tasks in a specific order within the processing pipeline.
     *
     * @param updater the RawSeasonTournamentProcessUpdater responsible for handling updates
     *                to the raw season tournament process data. Must not be null.
     */
    public CreateSeasonTournamentProcessor(@NonNull RawSeasonTournamentProcessUpdater updater) {
        super(
                updater,
                List.of(TournamentProcessProvider.class),
                List.of(CreateGameSeasonProcessor.class),
                ProcessorOrder.CREATE_SEASON_CREATE_SEASON_TOURNAMENTS
        );
    }

    /**
     * Processes a list of tournaments and generates raw season tournament data for a given game save season.
     * The method retrieves the necessary tournament data and game save season, validates them,
     * and processes each tournament to create corresponding season tournament raw objects.
     *
     * @param dataMap   a map containing data providers and associated data objects. Must include a list
     *                  of tournaments provided by {@code TournamentProcessProvider}.
     * @param resultMap a map containing step processors and their results. Must include a {@code GameSaveSeason}
     *                  object produced by the {@code CreateGameSeasonProcessor}.
     * @return a list of {@code SeasonTournamentRaw} objects created for the tournaments occurring in
     * the identified game save season. The list will exclude null values if a tournament does
     * not occur in the specified season.
     * @throws NullPointerException if the tournament list or the game save season is null.
     */
    @Override
    protected List<SeasonTournamentRaw> processList(Map<Class<? extends DataProvider>, Object> dataMap, Map<Class<? extends StepProcessor>, Object> resultMap) {
        List<Tournament> tournaments = getTypedList(dataMap, TournamentProcessProvider.class, Tournament.class);
        Objects.requireNonNull(tournaments, "Tournaments list cannot be null");
        GameSaveSeason gameSaveSeason = getTypedItem(resultMap, CreateGameSeasonProcessor.class, GameSaveSeason.class);
        Objects.requireNonNull(gameSaveSeason, "GameSaveSeason cannot be null, probably something went wrong in previous step");
        return tournaments.stream()
                .map(tournament -> processEntity(tournament, gameSaveSeason))
                .filter(Objects::nonNull)
                .toList();
    }

    /**
     * Processes a single tournament and generates raw data for the given game save season.
     *
     * @param tournament     the tournament to process
     * @param gameSaveSeason the game save season
     * @return the raw season tournament data, or null if the tournament does not occur in the given season
     * @throws NullPointerException if the tournament is null
     */
    private SeasonTournamentRaw processEntity(Tournament tournament, GameSaveSeason gameSaveSeason) {
        Objects.requireNonNull(tournament, "Tournament cannot be null");
        int year = gameSaveSeason.year();
        int interval = tournament.intervalYears();

        if (interval == 1) {
            return buildRaw(tournament, gameSaveSeason);
        } else {
            int firstSeason = tournament.firstSeason();
            boolean inThisYear = ((year - firstSeason) % interval) == 0;
            if (inThisYear) {
                return buildRaw(tournament, gameSaveSeason);
            }
        }
        return null;
    }

    /**
     * Builds raw season tournament data for the given tournament and game save season.
     *
     * @param tournament     the tournament
     * @param gameSaveSeason the game save season
     * @return the raw season tournament data
     */
    private SeasonTournamentRaw buildRaw(final Tournament tournament, final GameSaveSeason gameSaveSeason) {
        return new SeasonTournamentRaw(
                gameSaveSeason.year(),
                tournament.name(),
                gameSaveSeason.id(),
                gameSaveSeason.gameSaveId(),
                tournament.id()
        );
    }

}
