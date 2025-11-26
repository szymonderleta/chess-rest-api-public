package pl.derleta.chess.step.base.processor;

import pl.derleta.chess.domain.SaveData;
import pl.derleta.chess.step.base.ProcessingContext;
import pl.derleta.chess.step.base.process.ProcessorOrder;
import pl.derleta.chess.step.base.process.StepProcessor;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.base.service.updater.DataUpdater;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;


/**
 * AItemProcessor is an abstract non-sealed class that acts as a base for item processing steps
 * in a processing pipeline. It extends the {@code AStepProcessor} class and provides a
 * structured way to process and save generic items of type {@code S}, which extends {@code SaveData}.
 * <p>
 * This class allows the implementation of custom item processing by extending and overriding the
 * {@code processItem} method. It manages the orchestration of data retrieval, item processing,
 * saving, and contextual updates required for a processing step.
 *
 * @param <S> the type of data being processed and saved, extending {@code SaveData}.
 */
public non-sealed abstract class AItemProcessor<S extends SaveData> extends AStepProcessor {

    private final DataUpdater dataUpdater;

    public AItemProcessor(DataUpdater dataUpdater,
                          List<Class<? extends DataProvider>> dataKeys,
                          List<Class<? extends StepProcessor>> resultKeys,
                          ProcessorOrder processorOrder) {
        super(dataKeys, resultKeys, processorOrder.getOrder());
        this.dataUpdater = dataUpdater;
    }

    /**
     * Constructs an instance of AItemProcessor, initializing it with the provided data updater,
     * data keys, and processing order.
     *
     * @param dataUpdater    the DataUpdater responsible for saving the processed data.
     * @param dataKeys       a list of classes representing the keys for data providers used during processing.
     * @param processorOrder the ProcessorOrder defining the execution order for this processor.
     */
    public AItemProcessor(DataUpdater dataUpdater,
                          List<Class<? extends DataProvider>> dataKeys,
                          ProcessorOrder processorOrder) {
        super(dataKeys, new ArrayList<>(), processorOrder.getOrder());
        this.dataUpdater = dataUpdater;
    }

    /**
     * Processes the given {@code ProcessingContext} by retrieving required data,
     * processing an individual item, saving the processed data, and updating
     * the context with the results.
     *
     * @param context the processing context containing data, processing flags, and results
     *                required or generated during the processing workflow. Must not be null.
     */
    protected void processData(ProcessingContext context) {
        Map<Class<? extends DataProvider>, Object> dataMap = getDataMap(context);
        Map<Class<? extends StepProcessor>, Object> resultMap = getResultMap(context);
        S saveData = processItem(dataMap, resultMap);
        var result = save(saveData);
        updateContextList(context, result);
    }

    /**
     * Processes an individual item of type {@code S} using provided data and results from previous
     * processing steps. This method must be implemented by subclasses to define the specific
     * logic for item processing.
     *
     * @param dataMap   a map containing required data providers and their processed data, keyed by
     *                  their respective {@code Class<? extends DataProvider>}.
     * @param resultMap a map containing results from previous step processors, keyed by their
     *                  respective {@code Class<? extends StepProcessor>}.
     * @return the processed item of type {@code S}, which is an object extending {@code SaveData}.
     */
    protected abstract S processItem(Map<Class<? extends DataProvider>, Object> dataMap,
                                     Map<Class<? extends StepProcessor>, Object> resultMap);

    /**
     * Saves the provided data object of type {@code S} by delegating the operation
     * to the associated {@code DataUpdater}.
     *
     * @param saveData the data object of type {@code S} to be saved, which extends {@code SaveData}.
     * @return the result of the save operation, as returned by the {@code DataUpdater}.
     * @throws IllegalArgumentException if the provided data type is not supported by the {@code DataUpdater}.
     */
    protected Object save(S saveData) {
        return dataUpdater.save(saveData);
    }

}
