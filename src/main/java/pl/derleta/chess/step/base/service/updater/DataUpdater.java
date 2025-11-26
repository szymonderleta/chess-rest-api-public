package pl.derleta.chess.step.base.service.updater;

import pl.derleta.chess.domain.SaveData;
import pl.derleta.chess.domain.model.ModelData;

import java.util.List;


/**
 * The DataUpdater interface defines the contract for saving data objects, either as individual items
 * or as a list of items, and retrieving the type of the data updater. The interface provides default
 * implementations for some methods, simplifying the handling of various data types.
 */
public interface DataUpdater {

    /**
     * Saves the provided data object(s). The method accepts either an individual data object
     * of type {@code SaveData} or a list of data objects of type {@code SaveData}. It delegates
     * the save operation to appropriate methods based on the data type.
     *
     * @param data the data to be saved; it can be a single instance of {@code SaveData} or a {@code List}
     *             of {@code SaveData} instances
     * @return the result of the save operation; if a single data object is provided, the result is
     * an instance of {@code ModelData}, and if a list of data objects is provided, the result
     * is a {@code List} of {@code ModelData} instances
     * @throws IllegalArgumentException if the provided data is neither a {@code SaveData} instance
     *                                  nor a {@code List} of {@code SaveData} instances
     */
    default Object save(Object data) {
        if (data instanceof List<?> list) {
            @SuppressWarnings("unchecked")
            List<SaveData> saveDataList = (List<SaveData>) list;
            return saveList(saveDataList);
        } else if (data instanceof SaveData saveData) {
            return saveItem(saveData);
        } else {
            throw new IllegalArgumentException("Unsupported data type: " + data.getClass());
        }
    }

    /**
     * Saves a list of data objects of type {@code SaveData} and returns the corresponding list of
     * data objects of type {@code ModelData}.
     *
     * @param data the list of data objects to be saved, where each item is an instance of {@code SaveData}
     * @return a list of saved data objects, with each item represented as an instance of {@code ModelData}
     */
    List<ModelData> saveList(List<SaveData> data);

    /**
     * Saves a single data object of type {@code SaveData} and returns the corresponding
     * data object of type {@code ModelData}.
     *
     * @param data the data object to be saved, represented by an instance of {@code SaveData}
     * @return the saved data object represented as an instance of {@code ModelData}
     */
    ModelData saveItem(SaveData data);

    /**
     * Retrieves the runtime type of the data updater.
     *
     * @return the class type of the current data updater instance, represented
     * as a {@code Class} object extending {@code DataUpdater}
     */
    default Class<? extends DataUpdater> getUpdaterType() {
        return getClass();
    }

}
