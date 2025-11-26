package pl.derleta.chess.step.base.processor;

import pl.derleta.chess.step.base.ProcessingContext;
import pl.derleta.chess.step.base.process.StepProcessor;
import pl.derleta.chess.step.base.service.provider.DataProvider;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;


/**
 * AbstractStepProcessor provides a base implementation for handling specific steps
 * in a processing pipeline, enabling structured transformations on data objects.
 * It defines the workflow for processing input data, saving the processed data,
 * mapping saved data into a model representation, and updating the context.
 */
public sealed abstract class AStepProcessor implements StepProcessor
        permits AListProcessor, AItemProcessor {

    /**
     * Store order of step processor, used by handler to sort processors
     */
    private final int ORDER;

    /**
     * Store keys for data providers maps values access from context
     */
    private final List<Class<? extends DataProvider>> dataKeys;

    /**
     * Store keys for result maps values access from context
     */
    private final List<Class<? extends StepProcessor>> resultKeys;

    /**
     * Constructor for step processor
     *
     * @param dataKeys   keys for data providers maps values access from context
     * @param resultKeys keys for result maps values access from context
     * @param order      order of step processor, used by handler to sort processors
     */
    public AStepProcessor(
            List<Class<? extends DataProvider>> dataKeys,
            List<Class<? extends StepProcessor>> resultKeys,
            int order) {
        this.dataKeys = dataKeys;
        this.resultKeys = resultKeys;
        this.ORDER = order;
    }

    /**
     * Determines the execution priority of the step processor within the processing pipeline.
     * The returned value is used to sort and execute the processors in ascending order.
     *
     * @return the order value of the processor, where lower values indicate higher priority.
     */
    @Override
    public int getOrder() {
        return ORDER;
    }

    /**
     * Executes the processing logic on the provided {@code ProcessingContext}.
     * This method delegates the execution to {@code processData}, which performs
     * a series of operations, including data retrieval, transformation, persistence,
     * and context updates.
     *
     * @param context the processing context containing data and results required for execution.
     *                Must not be null. This context is updated with the processed results.
     */
    public void process(ProcessingContext context) {
        processData(context);
    }

    /**
     * Executes the core processing logic for a specific step within the processing pipeline.
     * This method is invoked to handle a particular stage of data
     *
     */
    protected abstract void processData(ProcessingContext context);


    /**
     * Retrieves a map containing data associated with specific {@code DataProvider} types
     * from the provided {@code ProcessingContext}. If the {@code dataKeys} list is null or empty,
     * an empty map is returned. Otherwise, it populates the map with entries retrieved
     * from the context's data map based on the {@code dataKeys}.
     *
     * @param context the processing context containing the data. Must not be null.
     *                It is used to retrieve data based on the {@code dataKeys}.
     * @return a map where the keys are the classes of {@code DataProvider} and the values
     * are the corresponding data objects from the context. Returns an empty map
     * if no data keys are specified.
     */
    protected Map<Class<? extends DataProvider>, Object> getDataMap(ProcessingContext context) {
        Map<Class<? extends DataProvider>, Object> dataMap = new HashMap<>();
        if (dataKeys == null || dataKeys.isEmpty()) return dataMap;
        for (var key : dataKeys) {
            dataMap.put(key, context.getData().get(key));
        }
        return dataMap;
    }

    /**
     * Retrieves a map containing the results associated with specific {@code StepProcessor} types
     * from the provided {@code ProcessingContext}.
     * If the {@code resultKeys} list is null or empty, an empty map is returned.
     * Otherwise, it populates the map with entries retrieved from the context's result map.
     *
     * @param context the processing context containing the result data. Must not be null.
     *                It is used to retrieve results based on the {@code resultKeys}.
     * @return a map where the keys are the classes of {@code StepProcessor} and the values
     * are the corresponding results from the context. Returns an empty map if no
     * result keys are specified.
     */
    protected Map<Class<? extends StepProcessor>, Object> getResultMap(ProcessingContext context) {
        if (resultKeys == null || resultKeys.isEmpty()) return Map.of();
        Map<Class<? extends StepProcessor>, Object> resultMap = new HashMap<>();
        for (var key : resultKeys) {
            resultMap.put(key, context.getResults().get(key));
        }
        return resultMap;
    }

    /**
     * Updates the specified {@code ProcessingContext} with the provided results.
     * This method stores the results in the context's result map and sets a flag indicating
     * that the processing for the corresponding step processor has been completed.
     *
     * @param context the processing context to be updated. Must not be null.
     * @param results the results to be added to the context. Must not be null.
     */
    protected void updateContextList(ProcessingContext context, Object results) {
        Objects.requireNonNull(context, "Context cannot be null");
        Objects.requireNonNull(results, "Results cannot be null");

        context.getResults().put(getClass(), results);
        context.setFlag(getClass(), true);
    }

    /**
     * Retrieves a strongly typed list of objects from the provided map at the specified key.
     * The method ensures that the retrieved list contains elements of the specified type.
     *
     * @param map   the map from which the list is retrieved. Must not be null.
     * @param key   the key used to locate the list in the map. Must not be null.
     * @param clazz the class type of the elements in the list. Must not be null.
     * @param <T>   the type of the elements in the list.
     * @return a list of objects of type {@code T}.
     * @throws IllegalArgumentException if the value at the specified key is not a list, the list is empty,
     *                                  or the elements in the list are not of the specified type.
     */
    public static <T> List<T> getTypedList(Map<?, Object> map, Object key, Class<T> clazz) {
        Object obj = map.get(key);
        if (!(obj instanceof List<?> list) || list.isEmpty() || !clazz.isInstance(list.getFirst())) {
            throw new IllegalArgumentException("Data must contain List<%s>".formatted(clazz.getSimpleName()));
        }
        @SuppressWarnings("unchecked")
        List<T> typedList = (List<T>) obj;
        return typedList;
    }

    /**
     * Retrieves a strongly typed object from the provided map at the specified key.
     * The method ensures that the retrieved object is of the specified type.
     *
     * @param map   the map from which the object is retrieved. Must not be null.
     * @param key   the key used to locate the object in the map. Must not be null.
     * @param clazz the class type of the expected object. Must not be null.
     * @param <T>   the type of the object to be retrieved.
     * @return an object of type {@code T}.
     * @throws IllegalArgumentException if the value at the specified key is not of the specified type.
     */
    public static <T> T getTypedItem(Map<?, Object> map, Object key, Class<T> clazz) {
        Object obj = map.get(key);
        if (!clazz.isInstance(obj)) {
            throw new IllegalArgumentException("Data must contain %s".formatted(clazz.getSimpleName()));
        }
        return clazz.cast(obj);
    }

}
