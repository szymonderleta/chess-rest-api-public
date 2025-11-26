package pl.derleta.chess.service.view;

import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.model.view.VNationalityCount;
import pl.derleta.chess.exceptions.InvalidQueryParameterException;
import pl.derleta.chess.mapper.view.VNationalityCountMapper;
import pl.derleta.chess.repository.view.VNationalityCountRepository;
import pl.derleta.chess.util.ParameterValidator;

import java.util.List;
import java.util.UUID;

import static pl.derleta.chess.exceptions.InvalidQueryParameterException.NULL_GAME_SAVE_ID;


/**
 * Implementation of the VNationalityCountProvider interface.
 * This service is responsible for retrieving and mapping nationality count data
 * for a specific game save ID.
 */
@Service
@RequiredArgsConstructor
public class VNationalityCountProviderImpl implements VNationalityCountProvider {

    /**
     * Repository for accessing VNationalityCount data.
     */
    @NonNull
    private final VNationalityCountRepository repository;

    /**
     * Mapper for converting VNationalityCount entities to models.
     */
    @NonNull
    private final VNationalityCountMapper mapper;

    /**
     * Retrieves a list of VNationalityCount models for the given game save ID.
     *
     * @param gameSaveId the unique identifier of the game save
     * @return a list of VNationalityCount models
     * @throws InvalidQueryParameterException if the gameSaveId is null
     */
    @Override
    public List<VNationalityCount> countForGameSaveId(final UUID gameSaveId) {
        // Validate the gameSaveId parameter
        ParameterValidator.validateQueryParameter(gameSaveId, NULL_GAME_SAVE_ID);

        // Fetch data from the repository and map it to models
        var result = repository.countForGameSaveId(gameSaveId);
        return result.stream().map(mapper::toModel).toList();
    }

}
