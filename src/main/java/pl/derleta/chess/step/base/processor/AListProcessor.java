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
 * Abstract base class for processors that process lists of data.
 * Constructors for subclasses must provide a {@link DataUpdater} instance and must be overridden.
 *
 * @param <S> the type of data being processed and finally saved in the database using {@link DataUpdater} instance
 */
public non-sealed abstract class AListProcessor<S extends SaveData> extends AStepProcessor {

    private final DataUpdater dataUpdater;

    /**
     * Constructs an instance of AListProcessor. This processor is designed to handle
     * a list-processing task using the provided data updater, data provider keys,
     * result keys, and processing order.
     *
     * @param dataUpdater    the DataUpdater responsible for handling save operations of processed data.
     *                       This parameter must not be null.
     * @param dataKeys       a list of classes extending DataProvider that represent the keys
     *                       used to access data from the processing context. This parameter
     *                       must not be null.
     * @param resultKeys     a list of classes extending StepProcessor that represent the keys
     *                       used to access results from previous processing steps. This parameter
     *                       must not be null.
     * @param processorOrder the ProcessorOrder determining the execution order of this
     *                       processor among other step processors. This parameter must
     *                       not be null.
     */
    public AListProcessor(DataUpdater dataUpdater,
                          List<Class<? extends DataProvider>> dataKeys,
                          List<Class<? extends StepProcessor>> resultKeys,
                          ProcessorOrder processorOrder) {
        super(dataKeys, resultKeys, processorOrder.getOrder());
        this.dataUpdater = dataUpdater;
    }

    /**
     * Constructs an instance of AListProcessor. Initializes the step processor with the given
     * data provider keys, processing order, and data updater for saving processed results.
     *
     * @param dataUpdater    the data updater responsible for saving processed data. Must not be null.
     * @param dataKeys       a list of classes representing data provider keys used to access data
     *                       from the processing context. Must not be null.
     * @param processorOrder the processing order that determines the sequence of execution
     *                       for this processor. Must not be null.
     */
    public AListProcessor(DataUpdater dataUpdater,
                          List<Class<? extends DataProvider>> dataKeys,
                          ProcessorOrder processorOrder) {
        super(dataKeys, new ArrayList<>(), processorOrder.getOrder());
        this.dataUpdater = dataUpdater;
    }

    /**
     * Processes data through a pipeline involving retrieval of data and results,
     * transforming the data using specific processors, saving the transformed results,
     * and updating the processing context with the results.
     *
     * @param context the processing context that contains required data, flags, and results
     *                for the current processing operation. Must not be null.
     */
    protected void processData(ProcessingContext context) {
        Map<Class<? extends DataProvider>, Object> dataMap = getDataMap(context);
        Map<Class<? extends StepProcessor>, Object> resultMap = getResultMap(context);
        List<S> saveData = processList(dataMap, resultMap);
        var result = save(saveData);
        updateContextList(context, result);
    }

    /**
     * Processes a list of data objects of type {@code S} using the provided data and results from
     * previous processing steps. This method must be implemented by subclasses to define the specific
     * logic for processing a list of data objects.
     *
     * @param dataMap   a map containing data providers and their corresponding data, keyed by their respective
     *                  {@code Class<? extends DataProvider>}.
     * @param resultMap a map containing results of earlier step processors, keyed by their respective
     *                  {@code Class<? extends StepProcessor>}.
     * @return a list of processed data objects of type {@code S}, which extends {@code SaveData}.
     */
    protected abstract List<S> processList(Map<Class<? extends DataProvider>, Object> dataMap,
                                           Map<Class<? extends StepProcessor>, Object> resultMap);

    /**
     * Saves the provided list of data objects by delegating the operation
     * to the associated {@code DataUpdater}.
     *
     * @param saveData a list of data objects of type {@code S}, which extends {@code SaveData},
     *                 to be saved in the database or underlying storage.
     * @return the result of the save operation, as returned by the {@code DataUpdater}.
     * @throws IllegalArgumentException if the provided data type is not supported by the {@code DataUpdater}.
     */
    protected Object save(List<S> saveData) {
        return dataUpdater.save(saveData);
    }

}
