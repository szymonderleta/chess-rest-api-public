package pl.derleta.chess.service;

import pl.derleta.chess.domain.SaveData;
import pl.derleta.chess.domain.model.ModelData;

import java.util.Collection;


/**
 * A generic interface for updating and saving data between two types:
 * SaveData (S) and ModelData (M). This interface provides methods for saving
 * a single data object or a collection of data objects.
 *
 * @param <S> the type of the save data, extending {@link SaveData}
 * @param <M> the type of the model data, extending {@link ModelData}
 */
public interface ServiceUpdater<S extends SaveData, M extends ModelData> {

    /**
     * Saves a single data object and returns the corresponding model data.
     *
     * @param data the data object to be saved
     * @return the saved model data
     */
    M save(S data);

    /**
     * Saves a collection of data objects and returns a collection of the
     * corresponding model data.
     *
     * @param data the collection of data objects to be saved
     * @return a collection of the saved model data
     */
    Collection<M> saveAll(Collection<S> data);

}
