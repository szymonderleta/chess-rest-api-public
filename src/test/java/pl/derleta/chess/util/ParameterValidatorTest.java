package pl.derleta.chess.util;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import pl.derleta.chess.domain.request.Request;
import pl.derleta.chess.exceptions.InvalidPaginationParametersException;
import pl.derleta.chess.exceptions.InvalidQueryParameterException;
import pl.derleta.chess.exceptions.InvalidRequestObjectException;

import java.time.Month;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static pl.derleta.chess.exceptions.InvalidPaginationParametersException.*;
import static pl.derleta.chess.exceptions.InvalidQueryParameterException.*;


class ParameterValidatorTest {

    @ParameterizedTest
    @NullSource
    void validateParameters_nullStartDate_throwsException(Date startDate) {
        UUID gameSaveId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();
        Date endDate = new Date();

        assertThatThrownBy(() -> ParameterValidator.validateParameters(gameSaveId, playerId, startDate, endDate))
                .isInstanceOf(InvalidQueryParameterException.class)
                .hasMessage(NULL_DATE);
    }

    @ParameterizedTest
    @NullSource
    void validateParameters_nullEndDate_throwsException(Date endDate) {
        UUID gameSaveId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();
        Date startDate = new Date();

        assertThatThrownBy(() -> ParameterValidator.validateParameters(gameSaveId, playerId, startDate, endDate))
                .isInstanceOf(InvalidQueryParameterException.class)
                .hasMessage(NULL_DATE);
    }

    @ParameterizedTest
    @CsvSource({
            "200000000,100000000"
    })
    void validateParameters_startDateAfterEndDate_throwsException(long start, long end) {
        UUID gameSaveId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();
        Date startDate = new Date(start);
        Date endDate = new Date(end);

        assertThatThrownBy(() -> ParameterValidator.validateParameters(gameSaveId, playerId, startDate, endDate))
                .isInstanceOf(InvalidQueryParameterException.class)
                .hasMessage(INVALID_DATE_RANGE);
    }

    @ParameterizedTest
    @CsvSource({
            "100000000,200000000"
    })
    void validateParameters_validDates_doesNotThrow(long start, long end) {
        UUID gameSaveId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();
        Date startDate = new Date(start);
        Date endDate = new Date(end);

        assertThatCode(() -> ParameterValidator.validateParameters(gameSaveId, playerId, startDate, endDate))
                .doesNotThrowAnyException();
    }

    @ParameterizedTest
    @NullSource
    void validateParameters_withNullRankingId_throwsInvalidQueryParameterException(Integer rankingId) {
        assertThatThrownBy(() -> ParameterValidator.validateParameters(UUID.randomUUID(), rankingId, 1, 10))
                .isInstanceOf(InvalidQueryParameterException.class)
                .hasMessage(NULL_RANKING_ID);
    }

    @ParameterizedTest
    @NullSource
    void validateParameters_withNullGameSaveIdAndRankingId_throwsInvalidQueryParameterException(UUID gameSaveId) {
        assertThatThrownBy(() -> ParameterValidator.validateParameters(gameSaveId, 1, 1, 10))
                .isInstanceOf(InvalidQueryParameterException.class)
                .hasMessage(NULL_GAME_SAVE_ID);
    }

    @ParameterizedTest
    @NullSource
    void validateParameters_withNullPageAndRankingId_throwsInvalidPaginationParametersException(Integer page) {
        assertThatThrownBy(() -> ParameterValidator.validateParameters(UUID.randomUUID(), 1, page, 10))
                .isInstanceOf(InvalidPaginationParametersException.class)
                .hasMessage(NULL_PAGE);
    }

    @ParameterizedTest
    @NullSource
    void validateParameters_withNullSizeAndRankingId_throwsInvalidPaginationParametersException(Integer size) {
        assertThatThrownBy(() -> ParameterValidator.validateParameters(UUID.randomUUID(), 1, 1, size))
                .isInstanceOf(InvalidPaginationParametersException.class)
                .hasMessage(NULL_SIZE);
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -3})
    void validateParameters_withInvalidSizeAndRankingId_throwsInvalidPaginationParametersException(int size) {
        assertThatThrownBy(() -> ParameterValidator.validateParameters(UUID.randomUUID(), 1, 1, size))
                .isInstanceOf(InvalidPaginationParametersException.class)
                .hasMessage(INVALID_SIZE);
    }

    @ParameterizedTest
    @NullSource
    void validateParameters_withNullPlayerId_throwsInvalidQueryParameterException(UUID playerId) {
        assertThatThrownBy(() -> ParameterValidator.validateParameters(UUID.randomUUID(), UUID.randomUUID(), playerId))
                .isInstanceOf(InvalidQueryParameterException.class)
                .hasMessage(NULL_PLAYER_ID);
    }

    @ParameterizedTest
    @NullSource
    void validateParameters_withNullGameSaveId_throwsInvalidQueryParameterException(UUID gameSaveId) {
        assertThatThrownBy(() -> ParameterValidator.validateParameters(gameSaveId, UUID.randomUUID(), UUID.randomUUID()))
                .isInstanceOf(InvalidQueryParameterException.class)
                .hasMessage(NULL_GAME_SAVE_ID);
    }

    @ParameterizedTest
    @NullSource
    void validateParametersUUID_withNullSeasonId_throwsInvalidQueryParameterException(UUID seasonId) {
        assertThatThrownBy(() -> ParameterValidator.validateParameters(UUID.randomUUID(), seasonId, UUID.randomUUID()))
                .isInstanceOf(InvalidQueryParameterException.class)
                .hasMessage(NULL_SEASON_ID);
    }

    @ParameterizedTest
    @CsvSource({
            "123e4567-e89b-12d3-a456-426614174000, 123e4567-e89b-12d3-a456-426614174001, 123e4567-e89b-12d3-a456-426614174002"
    })
    void validateParameters_withValidParameters_doesNotThrow(UUID gameSaveId, UUID seasonId, UUID playerId) {
        assertThatCode(() -> ParameterValidator.validateParameters(gameSaveId, seasonId, playerId))
                .doesNotThrowAnyException();
    }

    @ParameterizedTest
    @NullSource
    void validateParameters_withNullAchievementTypeId_throwsInvalidQueryParameterException(Integer achievementTypeId) {
        assertThatThrownBy(() -> ParameterValidator.validateParameters(UUID.randomUUID(), achievementTypeId))
                .isInstanceOf(InvalidQueryParameterException.class)
                .hasMessage(NULL_ACHIEVEMENT_TYPE_ID);
    }

    @ParameterizedTest
    @NullSource
    void validateParameters_withNullGameSaveIdAndAchievementTypeId_throwsInvalidQueryParameterException(UUID gameSaveId) {
        assertThatThrownBy(() -> ParameterValidator.validateParameters(gameSaveId, 1))
                .isInstanceOf(InvalidQueryParameterException.class)
                .hasMessage(NULL_GAME_SAVE_ID);
    }

    @ParameterizedTest
    @NullSource
    void validateParameters_withNullSeasonId_throwsInvalidQueryParameterException(UUID seasonId) {
        assertThatThrownBy(() -> ParameterValidator.validateParametersGameSaveWithSeason(UUID.randomUUID(), seasonId))
                .isInstanceOf(InvalidQueryParameterException.class)
                .hasMessage(NULL_SEASON_ID);
    }

    @ParameterizedTest
    @NullSource
    void validateParameters_withNullGameSaveIdAndSeasonId_throwsInvalidQueryParameterException(UUID gameSaveId) {
        assertThatThrownBy(() -> ParameterValidator.validateParametersGameSaveWithSeason(gameSaveId, UUID.randomUUID()))
                .isInstanceOf(InvalidQueryParameterException.class)
                .hasMessage(NULL_GAME_SAVE_ID);
    }

    @ParameterizedTest
    @NullSource
    void validateParameters_withNullGameSaveIdAndLongPlayerIdOnly_throwsInvalidQueryParameterException(UUID gameSaveId) {
        assertThatThrownBy(() -> ParameterValidator.validateParameters(gameSaveId, 1L))
                .isInstanceOf(InvalidQueryParameterException.class)
                .hasMessage(NULL_GAME_SAVE_ID);
    }

    @ParameterizedTest
    @NullSource
    void validateParameters_withNullLongPlayerIdOnly_throwsInvalidQueryParameterException(Long playerId) {
        assertThatThrownBy(() -> ParameterValidator.validateParameters(UUID.randomUUID(), playerId))
                .isInstanceOf(InvalidQueryParameterException.class)
                .hasMessage(NULL_PLAYER_ID);
    }

    @ParameterizedTest
    @CsvSource({
            "123e4567-e89b-12d3-a456-426614174000, 1, 1, 10",
            "753e4567-e89b-12d3-a456-426614174000, 2, 2, 5"
    })
    void validateParameters_withValidRankingId_doesNotThrow(UUID gameSaveId, Integer rankingId, Integer page, Integer size) {
        assertThatCode(() -> ParameterValidator.validateParameters(gameSaveId, rankingId, page, size))
                .doesNotThrowAnyException();
    }

    @ParameterizedTest
    @CsvSource({
            "123e4567-e89b-12d3-a456-426614174000, 1",
            "753e4567-e89b-12d3-a456-426614174000, 2"
    })
    void validateParameters_withValidGameSaveIdAndAchievementTypeId_doesNotThrow(UUID gameSaveId, Integer achievementTypeId) {
        assertThatCode(() -> ParameterValidator.validateParameters(gameSaveId, achievementTypeId))
                .doesNotThrowAnyException();
    }

    @ParameterizedTest
    @CsvSource({
            "123e4567-e89b-12d3-a456-426614174000, 123e4567-e89b-12d3-a456-426614174001",
            "753e4567-e89b-12d3-a456-426614174000, 753e4567-e89b-12d3-a456-426614174001"
    })
    void validateParameters_withValidGameSaveIdAndSeasonId_doesNotThrow(UUID gameSaveId, UUID seasonId) {
        assertThatCode(() -> ParameterValidator.validateParametersGameSaveWithSeason(gameSaveId, seasonId))
                .doesNotThrowAnyException();
    }

    @ParameterizedTest
    @NullSource
    void validateParametersGameSaveWithPlayer_nullGameSaveId_throwsException(UUID gameSaveId) {
        assertThatThrownBy(() -> ParameterValidator.validateParametersGameSaveWithPlayer(gameSaveId, UUID.randomUUID()))
                .isInstanceOf(pl.derleta.chess.exceptions.InvalidQueryParameterException.class)
                .hasMessage(NULL_GAME_SAVE_ID);
    }

    @ParameterizedTest
    @NullSource
    void validateParametersGameSaveWithPlayer_nullPlayerId_throwsException(UUID playerId) {
        assertThatThrownBy(() -> ParameterValidator.validateParametersGameSaveWithPlayer(UUID.randomUUID(), playerId))
                .isInstanceOf(pl.derleta.chess.exceptions.InvalidQueryParameterException.class)
                .hasMessage(NULL_PLAYER_ID);
    }

    @ParameterizedTest
    @CsvSource({
            "123e4567-e89b-12d3-a456-426614174000, 713e4567-e89b-12d3-a456-426614174000"
    })
    void validateParametersGameSaveWithPlayer_validParameters_doesNotThrow(UUID gameSaveId, UUID playerId) {
        assertThatCode(() -> ParameterValidator.validateParametersGameSaveWithPlayer(gameSaveId, playerId))
                .doesNotThrowAnyException();
    }

    @ParameterizedTest
    @CsvSource({
            "123e4567-e89b-12d3-a456-426614174000, 1",
            "753e4567-e89b-12d3-a456-426614174000, 2"
    })
    void validateParameters_withValidGameSaveIdAndLongPlayerIdOnly_doesNotThrow(UUID gameSaveId, Long playerId) {
        assertThatCode(() -> ParameterValidator.validateParameters(gameSaveId, playerId))
                .doesNotThrowAnyException();
    }

    @ParameterizedTest
    @NullSource
    void validatePaginationParameter_withNull_throwsInvalidPaginationParametersException(Integer parameter) {
        assertThatThrownBy(() -> ParameterValidator.validatePaginationParameter(parameter, NULL_PAGE))
                .isInstanceOf(InvalidPaginationParametersException.class)
                .hasMessage(NULL_PAGE);
    }

    @ParameterizedTest
    @NullSource
    void validateQueryParameter_withNullUuid_throwsInvalidQueryParameterException(UUID parameter) {
        assertThatThrownBy(() -> ParameterValidator.validateQueryParameter(parameter, NULL_GAME_SAVE_ID))
                .isInstanceOf(InvalidQueryParameterException.class)
                .hasMessage(NULL_GAME_SAVE_ID);
    }

    @ParameterizedTest
    @NullSource
    void validateQueryParameter_withNullLong_throwsInvalidQueryParameterException(Long parameter) {
        assertThatThrownBy(() -> ParameterValidator.validateQueryParameter(parameter, NULL_PLAYER_ID))
                .isInstanceOf(InvalidQueryParameterException.class)
                .hasMessage(NULL_PLAYER_ID);
    }

    @ParameterizedTest
    @NullSource
    void validateQueryParameter_withNullInteger_throwsInvalidQueryParameterException(Integer parameter) {
        assertThatThrownBy(() -> ParameterValidator.validateQueryParameter(parameter, NULL_RANKING_ID))
                .isInstanceOf(InvalidQueryParameterException.class)
                .hasMessage(NULL_RANKING_ID);
    }

    @Test
    @SuppressWarnings("ConstantConditions")
    void validateRequestObject_nullRequest_throwsInvalidQueryParameterException() {
        // Arrange
        String message = "REQUEST_NULL";

        // Act & Assert
        assertThatThrownBy(() -> ParameterValidator.validateRequestObject(null, message))
                .isInstanceOf(InvalidRequestObjectException.class)
                .hasMessage(message);
    }

    @Test
    void validateRequestObject_validRequest_doesNotThrow() {
        // Arrange
        Request request = new Request() {
        };
        String message = "REQUEST_NULL";

        // Act & Assert
        assertThatCode(() -> ParameterValidator.validateRequestObject(request, message))
                .doesNotThrowAnyException();
    }

    @ParameterizedTest
    @NullSource
    void validateParametersGameSaveWithSeasonAndGameSavePlayerId_nullGameSaveId_throwsException(UUID gameSaveId) {
        assertThatThrownBy(() -> ParameterValidator.validateParametersGameSaveWithSeasonAndGameSavePlayerId(gameSaveId, UUID.randomUUID(), UUID.randomUUID()))
                .isInstanceOf(pl.derleta.chess.exceptions.InvalidQueryParameterException.class)
                .hasMessage(NULL_GAME_SAVE_ID);
    }

    @ParameterizedTest
    @NullSource
    void validateParametersGameSaveWithSeasonAndGameSavePlayerId_nullSeasonId_throwsException(UUID seasonId) {
        assertThatThrownBy(() -> ParameterValidator.validateParametersGameSaveWithSeasonAndGameSavePlayerId(UUID.randomUUID(), seasonId, UUID.randomUUID()))
                .isInstanceOf(pl.derleta.chess.exceptions.InvalidQueryParameterException.class)
                .hasMessage(NULL_SEASON_ID);
    }

    @ParameterizedTest
    @NullSource
    void validateParametersGameSaveWithSeasonAndGameSavePlayerId_nullGameSavePlayerId_throwsException(UUID playerId) {
        assertThatThrownBy(() -> ParameterValidator.validateParametersGameSaveWithSeasonAndGameSavePlayerId(UUID.randomUUID(), UUID.randomUUID(), playerId))
                .isInstanceOf(pl.derleta.chess.exceptions.InvalidQueryParameterException.class)
                .hasMessage(NULL_GAME_SAVE_PLAYER_ID);
    }

    @ParameterizedTest
    @CsvSource({
            "123e4567-e89b-12d3-a456-426614174000, 123e4567-e89b-12d3-a456-426614174001, 123e4567-e89b-12d3-a456-426614174002"
    })
    void validateParametersGameSaveWithSeasonAndGameSavePlayerId_validParams_doesNotThrow(UUID gameSaveId, UUID seasonId, UUID playerId) {
        assertThatCode(() -> ParameterValidator.validateParametersGameSaveWithSeasonAndGameSavePlayerId(gameSaveId, seasonId, playerId))
                .doesNotThrowAnyException();
    }

    @ParameterizedTest
    @NullSource
    void validateParametersWithRankingIdAndPosition_nullGameSaveId_throwsException(UUID gameSaveId) {
        assertThatThrownBy(() -> ParameterValidator.validateParametersWithRankingIdAndPosition(gameSaveId, 1, 10))
                .isInstanceOf(pl.derleta.chess.exceptions.InvalidQueryParameterException.class)
                .hasMessage(NULL_GAME_SAVE_ID);
    }

    @ParameterizedTest
    @NullSource
    void validateParametersWithRankingIdAndPosition_nullRankingId_throwsException(Integer rankingId) {
        assertThatThrownBy(() -> ParameterValidator.validateParametersWithRankingIdAndPosition(UUID.randomUUID(), rankingId, 10))
                .isInstanceOf(pl.derleta.chess.exceptions.InvalidQueryParameterException.class)
                .hasMessage(NULL_RANKING_ID);
    }

    @Test
    void validateParametersWithRankingIdAndPosition_nullPosition_throwsException() {
        assertThatThrownBy(() -> ParameterValidator.validateParametersWithRankingIdAndPosition(UUID.randomUUID(), 1, null))
                .isInstanceOf(pl.derleta.chess.exceptions.InvalidQueryParameterException.class)
                .hasMessage(NULL_POSITION);
    }

    @Test
    void validateParametersWithRankingIdAndPosition_validParameters_doesNotThrow() {
        assertThatCode(() -> ParameterValidator.validateParametersWithRankingIdAndPosition(UUID.randomUUID(), 1, 10))
                .doesNotThrowAnyException();
    }

    @Test
    @SuppressWarnings("ConstantConditions")
    void validateQueryParameter_nullMonth_throwsInvalidQueryParameterException() {
        // Arrange
        Month parameter = null;
        String message = "MONTH_NULL";

        // Act & Assert
        assertThatThrownBy(() -> ParameterValidator.validateQueryParameter(parameter, message))
                .isInstanceOf(InvalidQueryParameterException.class)
                .hasMessage(message);
    }

    @Test
    void validateQueryParameter_validMonth_doesNotThrow() {
        // Arrange
        Month parameter = Month.JANUARY;
        String message = "MONTH_NULL";

        // Act & Assert
        assertThatCode(() -> ParameterValidator.validateQueryParameter(parameter, message))
                .doesNotThrowAnyException();
    }

    @ParameterizedTest
    @NullSource
    void validateQueryParameter_nullCollection_throwsInvalidQueryParameterException(Collection<?> collection) {
        String message = "Collection cannot be null or empty";

        assertThatThrownBy(() -> ParameterValidator.validateQueryParameter(collection, message))
                .isInstanceOf(InvalidQueryParameterException.class)
                .hasMessage(message);
    }

    @Test
    void validateQueryParameter_emptyCollection_throwsInvalidQueryParameterException() {
        Collection<?> collection = List.of();
        String message = "Collection cannot be null or empty";

        assertThatThrownBy(() -> ParameterValidator.validateQueryParameter(collection, message))
                .isInstanceOf(InvalidQueryParameterException.class)
                .hasMessage(message);
    }

    @Test
    void validateQueryParameter_nonEmptyCollection_doesNotThrow() {
        Collection<?> collection = List.of("item");
        String message = "Collection cannot be null or empty";

        assertThatCode(() -> ParameterValidator.validateQueryParameter(collection, message))
                .doesNotThrowAnyException();
    }

    @Test
    @SuppressWarnings("ConstantConditions")
    void validateQueryParameter_nullDate_throwsException() {
        // Arrange
        Date parameter = null;
        String message = "DATE_NULL";

        // Act & Assert
        assertThatThrownBy(() -> ParameterValidator.validateQueryParameter(parameter, message))
                .isInstanceOf(InvalidQueryParameterException.class)
                .hasMessage(message);
    }

    @Test
    void validateQueryParameter_nonNullDate_doesNotThrow() {
        // Arrange
        Date parameter = new Date();
        String message = "DATE_NULL";

        // Act & Assert
        assertThatCode(() -> ParameterValidator.validateQueryParameter(parameter, message))
                .doesNotThrowAnyException();
    }

}
