package pl.derleta.chess.service.season;

import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.model.season.SeasonTournament;
import pl.derleta.chess.exceptions.InvalidQueryParameterException;
import pl.derleta.chess.mapper.season.SeasonTournamentMapper;
import pl.derleta.chess.repository.season.SeasonTournamentRepository;
import pl.derleta.chess.util.ParameterValidator;
import pl.derleta.chess.util.StatusUtils;
import pl.derleta.chess.util.tournament.TournamentUtils;

import java.time.Month;
import java.util.List;
import java.util.UUID;

import static pl.derleta.chess.exceptions.InvalidQueryParameterException.NULL_SEASON_ID;
import static pl.derleta.chess.exceptions.InvalidQueryParameterException.NULL_SEASON_TOURNAMENT_ID;


/**
 * Service implementation responsible for providing operations related to season tournaments.
 * This class interacts with the repository layer to fetch tournament data and maps the entities
 * to domain models.
 */
@Service
@RequiredArgsConstructor
public class SeasonTournamentProviderImpl implements SeasonTournamentProvider {

    @NonNull
    private final SeasonTournamentRepository repository;

    @NonNull
    private final SeasonTournamentMapper mapper;

    /**
     * Finds a list of tournaments associated with a specific season.
     *
     * @param seasonId the unique identifier of the season
     * @return a list of {@link SeasonTournament} objects representing the tournaments for the specified season.
     * Returns null if no tournaments are found.
     */
    @Override
    public List<SeasonTournament> findBySeasonId(final UUID seasonId) {
        ParameterValidator.validateQueryParameter(seasonId, NULL_SEASON_ID);
        var entities = repository.findBySeasonId(seasonId);
        if (entities.isEmpty()) return null;
        return entities.stream().map(mapper::toModel).toList();
    }

    /**
     * Retrieves a list of unfinished tournaments associated with a specific game save ID and season ID.
     *
     * @param gameSaveId the unique identifier of the game save
     * @param seasonId   the unique identifier of the season
     * @return a list of {@link SeasonTournament} objects representing the unfinished tournaments for the specified
     * game save and season. Returns an empty list if no unfinished tournaments are found.
     */
    @Override
    public List<SeasonTournament> findUnfinishedByGameSaveIdAndSeasonId(final UUID gameSaveId, final UUID seasonId) {
        ParameterValidator.validateParametersGameSaveWithSeason(gameSaveId, seasonId);
        var result = repository.findByGameSaveIdAndSeasonIdAndStatusContains(gameSaveId, seasonId, StatusUtils.UNFINISHED_STATUS_IDS);
        return result.stream().map(mapper::toModel).toList();
    }

    /**
     * Finds a list of tournaments for a given game save and season.
     *
     * @param gameSaveId the unique identifier of the game save
     * @param seasonId   the unique identifier of the season
     * @return a list of {@link SeasonTournament} objects representing the tournaments associated with the specified
     * game save and season. Returns an empty list if no tournaments are found.
     */
    @Override
    public List<SeasonTournament> findByGameSaveIdAndSeasonId(final UUID gameSaveId, final UUID seasonId) {
        ParameterValidator.validateParametersGameSaveWithSeason(gameSaveId, seasonId);
        var result = repository.findByGameSaveIdAndSeasonId(gameSaveId, seasonId);
        return result.stream().map(mapper::toModel).toList();
    }

    /**
     * Finds a list of tournaments that start in the specified month for a given game save and season.
     *
     * @param gameSaveId the unique identifier of the game save
     * @param seasonId   the unique identifier of the season
     * @param month      the month in which the tournaments start
     * @return a list of {@link SeasonTournament} objects representing the tournaments that start in the specified month.
     * Returns an empty list if no tournaments start in the specified month.
     */
    @Override
    public List<SeasonTournament> findTournamentsStartsInMonth(final UUID gameSaveId, final UUID seasonId, final Month month) {
        ParameterValidator.validateParametersGameSaveWithSeasonAndMonth(gameSaveId, seasonId, month);
        var ids = TournamentUtils.MONTHS_TO_TOURNAMENTS_STARTS.get(month);
        if (ids == null) return List.of();
        int[] arrayIds = ids.stream().mapToInt(Integer::intValue).toArray();
        var result = repository.findBySeasonIdAndTournamentId(gameSaveId, seasonId, arrayIds);
        return result.stream().map(mapper::toModel).toList();
    }

    /**
     * Finds a SeasonTournament by its unique identifier.
     *
     * @param id the unique identifier of the SeasonTournament to find.
     *           Must not be null.
     * @return the SeasonTournament mapped from the entity if found, or null if not found.
     * @throws InvalidQueryParameterException if the provided id is null.
     */
    @Override
    public SeasonTournament findById(final UUID id) {
        ParameterValidator.validateQueryParameter(id, NULL_SEASON_TOURNAMENT_ID);
        var entity = repository.findById(id);
        return entity.map(mapper::toModel).orElse(null);
    }
}
