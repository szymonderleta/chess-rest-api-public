package pl.derleta.chess.step.base;

import lombok.Builder;
import lombok.Getter;
import pl.derleta.chess.domain.model.game.save.GameSaveStep;
import pl.derleta.chess.step.base.domain.StepDataResult;
import pl.derleta.chess.step.base.process.StepProcessor;
import pl.derleta.chess.step.base.service.provider.DataProvider;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;


/**
 * Represents the processing context used within various step processors during the lifecycle
 * of managing game saves. This class encapsulates relevant data, processing flags, and results
 * required or generated during execution.
 * <p>
 * The ProcessingContext acts as a shared container for transferring and manipulating information
 * across multiple steps in the processing workflow. It provides methods for data retrieval,
 * storage, and flag management. It is initialized with immutable primary references and includes
 * mutable collections to store intermediate results and flags.
 * <p>
 * Instances of this class are typically created during the preparation phase of game save handling
 * and are passed to step processors to facilitate step-based execution.
 */
@Getter
@Builder
public class ProcessingContext {

    /**
     * Unique identifier of the game save, used throughout the workflow.
     */
    private final UUID gameSaveId;

    /**
     * Information about the next step in the process, used to identify the handler and actions to execute.
     */
    private final GameSaveStep gameSaveStep;

    /**
     * Read-only data provided by data providers, used for reading, updating, or creating new data.
     */
    private final Map<Class<? extends DataProvider>, Object> data;

    /**
     * Flags indicating whether a specific step processor should be executed.
     * This map is mutable and allows dynamic control over the execution flow of processors.
     */
    private final Map<Class<? extends StepProcessor>, Boolean> processFlags;

    /**
     * Processing results, saved to the database and mapped to domain model entities.
     */
    private final Map<Class<? extends StepProcessor>, Object> results = new HashMap<>();

    public void setFlag(Class<? extends StepProcessor> key, boolean value) {
        processFlags.put(key, value);
    }

    public <T> T getData(Class<? extends DataProvider> key, Class<T> type) {
        return type.cast(data.get(key));
    }

    public void addData(Class<? extends DataProvider> key, Object value) {
        data.put(key, value);
    }

    /**
     * Retrieves a single data object from the internal data map based on the provided key and type.
     * The method checks if the data associated with the key is wrapped in a StepDataResult instance
     * that is not a list. If so, it returns the single data object cast to the specified type.
     * If the data is a list, not present, or cannot be cast to the specified type, the method returns null.
     *
     * @param <T>  the type of the data to return
     * @param key  the class type of the {@link DataProvider} used as the key in the data map
     * @param type the desired class type of the single data object to be retrieved
     * @return the single data object of the specified type, or null if the data does not exist,
     * is a list, or cannot be cast to the specified type
     */
    public <T> T getSingleData(Class<? extends DataProvider> key, Class<T> type) {
        StepDataResult<?> result = (StepDataResult<?>) data.get(key);
        if (result != null && !result.isList()) {
            return type.cast(result.getSingle());
        }
        return null;
    }

    /**
     * Retrieves a list of data objects of the specified type associated with the provided key.
     * The method checks if the data associated with the key is wrapped in a {@code StepDataResult}
     * instance that contains a list. If so, it safely casts the list elements to the specified type
     * and returns the resulting list. If no data is found or the data is not a list, an empty list
     * is returned.
     *
     * @param <T>  the type of the elements in the returned list
     * @param key  the class type of the {@link DataProvider} used as the key in the data map
     * @param type the desired class type of the list elements to be retrieved
     * @return a list of data objects of the specified type, or an empty list if the data does not exist
     * or is not a list
     */
    public <T> List<T> getListData(Class<? extends DataProvider> key, Class<T> type) {
        StepDataResult<?> result = (StepDataResult<?>) data.get(key);
        if (result != null && result.isList()) {
            // Safe casting of list elements
            return result.getList().stream().map(type::cast).toList();
        }
        return List.of();
    }

    /**
     * Retrieves the result associated with the given key from the internal results map.
     *
     * @param key the class type of the {@link StepProcessor} used as the key in the results map
     * @return the object associated with the provided key, or null if no result exists for the key
     */
    public Object getResult(Class<? extends StepProcessor> key) {
        return results.get(key);
    }

}
