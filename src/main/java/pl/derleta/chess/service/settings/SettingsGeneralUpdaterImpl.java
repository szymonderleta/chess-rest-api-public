package pl.derleta.chess.service.settings;

import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.entity.reference.DifficultyEntity;
import pl.derleta.chess.domain.entity.settings.SettingsGeneralEntity;
import pl.derleta.chess.domain.model.settings.SettingsGeneral;
import pl.derleta.chess.domain.request.settings.SettingsGeneralRequest;
import pl.derleta.chess.exceptions.InvalidQueryParameterException;
import pl.derleta.chess.exceptions.InvalidRequestObjectException;
import pl.derleta.chess.mapper.reference.DifficultyMapper;
import pl.derleta.chess.mapper.settings.SettingsGeneralMapper;
import pl.derleta.chess.repository.settings.SettingsGeneralRepository;
import pl.derleta.chess.util.ParameterValidator;

import java.sql.Timestamp;
import java.util.UUID;

import static pl.derleta.chess.exceptions.InvalidQueryParameterException.NULL_GAME_SAVE_ID;
import static pl.derleta.chess.exceptions.InvalidRequestObjectException.NULL_SETTINGS_GENERAL_REQUEST;


/**
 * Service implementation for updating general settings.
 * This class is annotated with @Service to indicate that it is a Spring-managed service component.
 * It uses constructor-based dependency injection, as indicated by the @RequiredArgsConstructor annotation.
 */
@Service
@RequiredArgsConstructor
public class SettingsGeneralUpdaterImpl implements SettingsGeneralUpdater {

    /**
     * Repository for accessing and persisting general settings entities.
     */
    @NonNull
    private SettingsGeneralRepository repository;

    /**
     * Mapper for converting between SettingsGeneralEntity and SettingsGeneral models.
     */
    @NonNull
    private SettingsGeneralMapper mapper;

    /**
     * Mapper for converting between DifficultyEntity and Difficulty models.
     */
    @NonNull
    private DifficultyMapper difficultyMapper;

    /**
     * Updates or creates a general settings entity based on the provided request and gameSaveId.
     *
     * @param request    the request containing the general settings data.
     * @param gameSaveId the unique identifier for the game save.
     * @return the updated or newly created general settings model.
     * @throws InvalidQueryParameterException if the gameSaveId is null.
     * @throws InvalidRequestObjectException  if the request object is null.
     */
    @Override
    public SettingsGeneral upset(final SettingsGeneralRequest request, final UUID gameSaveId) {
        ParameterValidator.validateQueryParameter(gameSaveId, NULL_GAME_SAVE_ID);
        ParameterValidator.validateRequestObject(request, NULL_SETTINGS_GENERAL_REQUEST);
        var now = new Timestamp(System.currentTimeMillis());
        var entityOpt = repository.findById(gameSaveId);
        SettingsGeneralEntity entity;
        if (entityOpt.isPresent()) {
            entity = entityOpt.get();
            entity.setAutoPromotionQueen(request.getAutoPromotionQueen());
            DifficultyEntity difficultyEntity = difficultyMapper.toEntity(request.getDifficulty());
            entity.setDifficulty(difficultyEntity);
            entity.setBonusContent(request.getBonusContent());
        } else {
            entity = mapper.toEntity(request, gameSaveId);
            entity.setCreatedAt(now);
        }
        entity.setUpdatedAt(now);
        var result = repository.save(entity);
        return mapper.toModel(result);
    }

}
