package pl.derleta.chess.service;

import java.util.Collection;
import java.util.List;
import java.util.function.Function;

/**
 * Utility class for batch saving and mapping operations.
 * This class provides a generic method to process a collection of raw data,
 * convert it to entities, persist the entities, and map the persisting entities to models.
 * It is designed to be reusable across different services.
 */
public final class BatchSaver {

    /**
     * Private constructor to prevent instantiation of this utility class.
     */
    private BatchSaver() {
    }

    /**
     * Processes a collection of raw data by converting it to entities, persisting the entities,
     * and mapping the persisted entities to models.
     *
     * @param raw       the collection of raw data to process; can be null or empty
     * @param toEntity  a function to convert raw data to entities
     * @param persister a function to persist a collection of entities and return the saved entities
     * @param toModel   a function to map persisted entities to models
     * @param <R>       the type of the raw data
     * @param <E>       the type of the entity
     * @param <M>       the type of the model
     * @return a list of models resulting from the processed raw data; returns an empty list if the input is null or empty
     */
    public static <R, E, M> List<M> saveAll(
            Collection<R> raw,
            Function<R, E> toEntity,
            Function<Collection<E>, List<E>> persister,
            Function<E, M> toModel) {

        if (raw == null || raw.isEmpty()) {
            return List.of();
        }
        var entities = raw.stream().map(toEntity).toList();
        var saved = persister.apply(entities);
        return saved.stream().map(toModel).toList();
    }

}