package pl.derleta.chess.step.base.service.updater;

import pl.derleta.chess.domain.SaveData;
import pl.derleta.chess.domain.model.ModelData;
import pl.derleta.chess.service.ServiceUpdater;

import java.util.ArrayList;
import java.util.List;


/**
 * ADataUpdater is an abstract base class that provides common functionality
 * for saving data through a specified service updater. This class implements
 * the DataUpdater interface and offers implementations for saving single data
 * items and lists of data items.
 * <p>
 * Subclasses of ADataUpdater are expected to provide the specific type of
 * service updater to be used for save operations.
 */
@SuppressWarnings("rawtypes")
public abstract class ADataUpdater implements DataUpdater {

    protected ServiceUpdater serviceUpdater;

    /**
     * Constructs an instance of ADataUpdater with the specified service updater.
     *
     * @param serviceUpdater the service updater responsible for handling save operations,
     *                       which is used internally by this data updater
     */
    protected ADataUpdater(ServiceUpdater serviceUpdater) {
        this.serviceUpdater = serviceUpdater;
    }

    /**
     * Saves a list of data items using the underlying service updater and returns the resulting list of model data.
     *
     * @param data the list of data items to be saved, where each item is an instance of SaveData
     * @return a list of saved data items, each represented as an instance of ModelData
     */
    @Override
    @SuppressWarnings("unchecked")
    public List<ModelData> saveList(List<SaveData> data) {
        return new ArrayList<>(serviceUpdater.saveAll(data));
    }

    /**
     * Saves a single data item using the underlying service updater and returns the resulting model data.
     *
     * @param data the data to be saved, represented by an instance of SaveData
     * @return the saved data represented as a ModelData instance
     */
    @Override
    @SuppressWarnings("unchecked")
    public ModelData saveItem(SaveData data) {
        return serviceUpdater.save(data);
    }

}
