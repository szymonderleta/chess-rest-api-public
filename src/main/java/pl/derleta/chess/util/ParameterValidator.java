package pl.derleta.chess.util;

import pl.derleta.chess.domain.request.Request;
import pl.derleta.chess.exceptions.InvalidPaginationParametersException;
import pl.derleta.chess.exceptions.InvalidQueryParameterException;
import pl.derleta.chess.exceptions.InvalidRequestObjectException;

import java.time.Month;
import java.util.Collection;
import java.util.Date;
import java.util.UUID;

import static pl.derleta.chess.exceptions.InvalidPaginationParametersException.*;
import static pl.derleta.chess.exceptions.InvalidQueryParameterException.*;


/**
 * Utility class for validating parameters across various use cases.
 * <p>
 * This class provides static methods for validation of parameters such as UUIDs, integers, dates,
 * and requests. It ensures that required parameters are not null and adheres to specified rules,
 * throwing appropriate exceptions when validation fails. This class is not meant to be instantiated.
 */
public final class ParameterValidator {

    private ParameterValidator() {
    }

    public static void validateParameters(UUID gameSaveId, UUID playerId, Date startDate, Date endDate) {
        if (startDate == null || endDate == null) throw new InvalidQueryParameterException(NULL_DATE);
        if (startDate.after(endDate)) throw new InvalidQueryParameterException(INVALID_DATE_RANGE);
        validateParametersGameSaveWithPlayer(gameSaveId, playerId);
    }

    public static void validateParameters(UUID gameSaveId, Integer rankingId, Integer page, Integer size) {
        validateQueryParameter(rankingId, NULL_RANKING_ID);
        validateParameters(gameSaveId, page, size);
    }

    public static void validateParameters(UUID gameSaveId, UUID playerId, Integer page, Integer size) {
        validateQueryParameter(playerId, NULL_PLAYER_ID);
        validateParameters(gameSaveId, page, size);
    }

    public static void validateParameters(UUID gameSaveId, UUID seasonId, UUID playerId) {
        validateQueryParameter(playerId, NULL_PLAYER_ID);
        validateParametersGameSaveWithSeason(gameSaveId, seasonId);
    }

    public static void validateParameters(UUID gameSaveId, Integer page, Integer size) {
        validateQueryParameter(gameSaveId, NULL_GAME_SAVE_ID);
        validateParameters(page, size);
    }

    public static void validateParameters(UUID gameSaveId, Integer achievementTypeId) {
        validateQueryParameter(gameSaveId, NULL_GAME_SAVE_ID);
        validateQueryParameter(achievementTypeId, NULL_ACHIEVEMENT_TYPE_ID);
    }

    public static void validateParameters(Integer page, Integer size) {
        validatePaginationParameter(page, NULL_PAGE);
        validatePaginationParameter(size, NULL_SIZE);
        if (size < 1) throw new InvalidPaginationParametersException(INVALID_SIZE);
    }

    public static void validateParametersGameSaveWithSeasonAndGameSavePlayerId(UUID gameSaveId, UUID seasonId, UUID gameSavePlayerId) {
        validateParametersGameSaveWithSeason(gameSaveId, seasonId);
        validateQueryParameter(gameSavePlayerId, NULL_GAME_SAVE_PLAYER_ID);
    }

    public static void validateParametersGameSaveWithSeasonAndMonth(UUID gameSaveId, UUID seasonId, Month month) {
        validateParametersGameSaveWithSeason(gameSaveId, seasonId);
        validateQueryParameter(month, "Month cannot be null");
    }

    public static void validateParametersGameSaveWithSeason(UUID gameSaveId, UUID seasonId) {
        validateQueryParameter(gameSaveId, NULL_GAME_SAVE_ID);
        validateQueryParameter(seasonId, NULL_SEASON_ID);
    }

    public static void validateParametersGameSaveWithPlayer(UUID gameSaveId, UUID playerId) {
        validateQueryParameter(gameSaveId, NULL_GAME_SAVE_ID);
        validateQueryParameter(playerId, NULL_PLAYER_ID);
    }

    public static void validateParameters(UUID gameSaveId, Long playerId) {
        validateQueryParameter(gameSaveId, NULL_GAME_SAVE_ID);
        validateQueryParameter(playerId, NULL_PLAYER_ID);
    }

    public static void validatePaginationParameter(Integer parameter, String message) {
        if (parameter == null) throw new InvalidPaginationParametersException(message);
    }

    public static void validateQueryParameter(UUID parameter, String message) {
        if (parameter == null) throw new InvalidQueryParameterException(message);
    }

    public static void validateQueryParameter(Long parameter, String message) {
        if (parameter == null) throw new InvalidQueryParameterException(message);
    }

    public static void validateQueryParameter(Integer parameter, String message) {
        if (parameter == null) throw new InvalidQueryParameterException(message);
    }

    public static void validateRequestObject(Request request, String message) {
        if (request == null) throw new InvalidRequestObjectException(message);
    }

    public static void validateQueryParameter(Date parameter, String message) {
        if (parameter == null) throw new InvalidQueryParameterException(message);
    }

    public static void validateParametersWithRankingIdAndPosition(UUID gameSaveId, Integer rankingId, Integer position) {
        validateQueryParameter(gameSaveId, NULL_GAME_SAVE_ID);
        validateQueryParameter(rankingId, NULL_RANKING_ID);
        validateQueryParameter(position, NULL_POSITION);
    }

    public static void validateQueryParameter(Month parameter, String message) {
        if (parameter == null) throw new InvalidQueryParameterException(message);
    }

    public static void validateQueryParameter(Collection<?> collection, String message) {
        if (collection == null) throw new InvalidQueryParameterException(message);
        if (collection.isEmpty()) throw new InvalidQueryParameterException(message);
    }

}
