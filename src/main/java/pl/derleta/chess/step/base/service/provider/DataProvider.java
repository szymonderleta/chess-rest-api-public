package pl.derleta.chess.step.base.service.provider;

import pl.derleta.chess.domain.model.ModelData;
import pl.derleta.chess.step.base.domain.StepDataResult;

import java.util.UUID;


/**
 * Represents a contract for providing data to be used in processing steps. Classes implementing
 * this interface are responsible for retrieving and encapsulating relevant data associated
 * with a given game save identifier or additional parameters. The returned data is typically
 * wrapped in a {@code StepDataResult<? extends ModelData>} object.
 */
public interface DataProvider {

    /**
     * Retrieves the type of the {@code DataProvider} implementing the method.
     * This is generally the class type of the object implementing the {@code DataProvider} interface.
     *
     * @return the class type of the {@code DataProvider} implementation
     */
    default Class<? extends DataProvider> getProviderType() {
        return this.getClass();
    }

    /**
     * Retrieves step data for processing based on the specified game save identifier.
     *
     * @param gameSaveId the unique identifier of the game save
     * @return the result of the data retrieval operation, encapsulated in a {@code StepDataResult<? extends ModelData>} object
     */
    StepDataResult<? extends ModelData> getDataForProcessor(UUID gameSaveId);

    /**
     * Retrieves data for a processor based on the specified game save identifier and optional additional arguments.
     * If additional arguments are not provided, it delegates to the overloaded method accepting only the game save identifier.
     *
     * @param gameSaveId the unique identifier of the game save
     * @param args       optional additional arguments required for processing
     * @return the result of the data retrieval operation, encapsulated in a {@code StepDataResult<? extends ModelData>} object
     */
    default StepDataResult<? extends ModelData> getDataForProcessor(UUID gameSaveId, Object... args) {
        return getDataForProcessor(gameSaveId);
    }

}
