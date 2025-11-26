package pl.derleta.chess.step.base.registry;

import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.model.ModelData;
import pl.derleta.chess.domain.model.game.save.GameSave;
import pl.derleta.chess.domain.model.game.save.GameSaveSeason;
import pl.derleta.chess.domain.request.game.save.GameSaveRequest;
import pl.derleta.chess.step.base.domain.StepDataResult;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.service.provider.game.*;
import pl.derleta.chess.step.service.provider.model.SeasonAchievementsProcessProvider;
import pl.derleta.chess.step.service.provider.season.*;
import pl.derleta.chess.step.service.provider.template.CurrentPhaseTempCalendarEventProcessProvider;
import pl.derleta.chess.step.service.provider.template.PreviousTempTournamentPhaseProcessProvider;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;


/**
 * Service component responsible for collecting step-level data during the game save operation.
 * This class uses a map of {@link DataProvider} instances for retrieving step-specific data
 * identified by a unique key. It consolidates the collected data into a single map that can be
 * further used in the processing of the game save workflow.
 * <p>
 * Dependency injection is employed to provide the collection of {@link DataProvider} instances.
 * Each provider is associated with a specific key, and during data collection, their `getData`
 * method is invoked with the unique game save ID provided in the {@link GameSaveRequest}.
 * <p>
 * Usage primarily involves integrating this service within step-related workflows that require
 * data aggregation from multiple sources for contextual processing.
 */
@Service
public class StepDataCollector {

    private final Map<Class<? extends DataProvider>, DataProvider> dataProviders;

    /**
     * Constructs a `StepDataCollector` instance and initializes the map of data providers.
     * Each provider is associated with its specific type, which is used as the key in the map.
     *
     * @param providers a list of `DataProvider` instances to be registered in the collector
     */
    public StepDataCollector(List<DataProvider> providers) {
        this.dataProviders = new HashMap<>();
        for (DataProvider provider : providers) {
            this.dataProviders.put(provider.getProviderType(), provider);
        }
    }

    /**
     * Collects data from the specified data providers required for the game save operation.
     * Iterates over the list of required providers, retrieves the corresponding data provider
     * from the map, and invokes its `getDataForProcessor` method to fetch the data.
     *
     * @param request           the game save request containing the unique identifier for the operation
     * @param requiredProviders a list of classes representing the required data providers
     * @return a map where the keys are the classes of the data providers and the values are the data
     * retrieved from each provider
     */
    public Map<Class<? extends DataProvider>, Object> collectData(GameSaveRequest request, List<Class<? extends DataProvider>> requiredProviders) {
        Map<Class<? extends DataProvider>, Object> data = new HashMap<>();
        for (Class<? extends DataProvider> clazz : requiredProviders) {
            DataProvider provider = dataProviders.get(clazz);
            if (provider != null) {
                StepDataResult<?> result = provider.getDataForProcessor(request.getId());
                data.put(clazz, extractProviderData(result));
            }
        }
        return data;
    }

    /**
     * Collects data for the "Close Season" handler by iterating over the required data providers
     * and invoking the appropriate method to retrieve the data for each provider.
     *
     * @param request           the game save request containing the necessary data
     * @param requiredProviders a list of classes representing the required data providers
     * @param gameSaveSeason    the game save season entity containing the context for data retrieval
     * @return a map where the keys are the classes of the data providers and the values are the data
     * retrieved from each provider
     */
    public Map<Class<? extends DataProvider>, Object> collectDataForCloseSeasonHandler(GameSaveRequest request, List<Class<? extends DataProvider>> requiredProviders, GameSaveSeason gameSaveSeason) {
        Map<Class<? extends DataProvider>, Object> data = new HashMap<>();
        for (Class<? extends DataProvider> clazz : requiredProviders) {
            DataProvider provider = dataProviders.get(clazz);
            if (provider != null) {
                StepDataResult<?> result = getProviderDataForCloseSeasonProcessor(provider, request.getId(), gameSaveSeason);
                data.put(clazz, extractProviderData(result));
            }
        }
        return data;
    }

    /**
     * Retrieves the step data result for the "Close Season" processor based on the provided data provider.
     * Depending on the type of the provider, it invokes the appropriate overloaded method to fetch the data.
     *
     * @param provider       the data provider used to retrieve the step data
     * @param requestId      the unique identifier of the game save request
     * @param gameSaveSeason the game save season entity containing the necessary data
     * @return the step data result containing the data retrieved by the provider
     */
    private StepDataResult<? extends ModelData> getProviderDataForCloseSeasonProcessor(DataProvider provider, UUID requestId, GameSaveSeason gameSaveSeason) {
        return switch (provider) {
            case UnfinishedSeasonGameProcessProvider _, UnfinishedSeasonGroupProcessProvider _,
                 UnfinishedSeasonPhaseProcessProvider _, UnfinishedSeasonTournamentProcessProvider _ ->
                    provider.getDataForProcessor(requestId, gameSaveSeason.id());
            case ChessTitleCandidatesFromSeasonRankingProcessProvider _ ->
                    provider.getDataForProcessor(requestId, gameSaveSeason.ranking().id());
            case SeasonAchievementsProcessProvider _ -> provider.getDataForProcessor(requestId, gameSaveSeason);
            default -> provider.getDataForProcessor(requestId);
        };
    }

    /**
     * Collects data for the "Create Phases" handler by iterating over the required data providers
     * and invoking the appropriate method to retrieve the data for each provider.
     *
     * @param request           the game save request containing the necessary data
     * @param requiredProviders a list of classes representing the required data providers
     * @param gameSaveSeason    the game save season entity containing the context for data retrieval
     * @return a map where the keys are the classes of the data providers and the values are the data
     * retrieved from each provider
     */
    public Map<Class<? extends DataProvider>, Object> collectDataForCreatePhasesHandler(GameSaveRequest request, List<Class<? extends DataProvider>> requiredProviders, GameSaveSeason gameSaveSeason) {
        Map<Class<? extends DataProvider>, Object> data = new HashMap<>();
        for (Class<? extends DataProvider> clazz : requiredProviders) {
            DataProvider provider = dataProviders.get(clazz);
            if (provider != null) {
                StepDataResult<?> result = getProviderDataForCreatePhasesProcessor(provider, request.getId(), gameSaveSeason);
                data.put(clazz, extractProviderData(result));
            }
        }
        return data;
    }

    /**
     * Retrieves the step data result for the "Create Phases" processor based on the provided data provider.
     * If the provider is an instance of `SeasonTournamentProcessProvider`, it invokes the method with the
     * game save season ID. Otherwise, it invokes the default method.
     *
     * @param provider       the data provider used to retrieve the step data
     * @param requestId      the unique identifier of the game save request
     * @param gameSaveSeason the game save season entity containing the necessary data
     * @return the step data result containing the data retrieved by the provider
     */
    private StepDataResult<? extends ModelData> getProviderDataForCreatePhasesProcessor(DataProvider provider, UUID requestId, GameSaveSeason gameSaveSeason) {
        if (provider instanceof SeasonTournamentProcessProvider) {
            return provider.getDataForProcessor(requestId, gameSaveSeason.id());
        }
        return provider.getDataForProcessor(requestId);
    }

    /**
     * Collects data for the "Start Month" handler by iterating over the required data providers
     * and invoking the appropriate method to retrieve the data for each provider.
     *
     * @param request           the game save request containing the necessary data
     * @param requiredProviders a list of classes representing the required data providers
     * @param gameSave          the game save entity containing the context for data retrieval
     * @return a map where the keys are the classes of the data providers and the values are the data
     * retrieved from each provider
     */
    public Map<Class<? extends DataProvider>, Object> collectDataForStartMonthHandler(GameSaveRequest request, List<Class<? extends DataProvider>> requiredProviders, GameSave gameSave) {
        Map<Class<? extends DataProvider>, Object> data = new HashMap<>();
        for (Class<? extends DataProvider> clazz : requiredProviders) {
            DataProvider provider = dataProviders.get(clazz);
            if (provider != null) {
                StepDataResult<?> result = getProviderDataForStartMonthProcessor(provider, request.getId(), gameSave);
                data.put(clazz, extractProviderData(result));
            }
        }
        return data;
    }

    /**
     * Retrieves the step data result for the "Start Month" processor based on the provided data provider.
     * Depending on the type of the provider, it invokes the appropriate overloaded method to fetch the data.
     *
     * @param provider  the data provider used to retrieve the step data
     * @param requestId the unique identifier of the game save request
     * @param gameSave  the game save entity containing the necessary data
     * @return the step data result containing the data retrieved by the provider
     */
    private StepDataResult<? extends ModelData> getProviderDataForStartMonthProcessor(DataProvider provider, UUID requestId, GameSave gameSave) {
        return switch (provider) {
            case MonthlyGroupProcessProvider _, MonthlyPhaseProcessProvider _,
                 MonthlyTournamentProcessProvider _ -> provider.getDataForProcessor(requestId, gameSave);
            default -> provider.getDataForProcessor(requestId);
        };
    }

    /**
     * Collects data for the "Close Month" handler by iterating over the required data providers
     * and invoking the appropriate method to retrieve the data for each provider.
     *
     * @param request           the game save request containing the necessary data
     * @param requiredProviders a list of classes representing the required data providers
     * @param gameSave          the game save entity containing the context for data retrieval
     * @return a map where the keys are the classes of the data providers and the values are the data
     * retrieved from each provider
     */
    public Map<Class<? extends DataProvider>, Object> collectDataForCloseMonthHandler(GameSaveRequest request, List<Class<? extends DataProvider>> requiredProviders, GameSave gameSave) {
        Map<Class<? extends DataProvider>, Object> data = new HashMap<>();
        for (Class<? extends DataProvider> clazz : requiredProviders) {
            DataProvider provider = dataProviders.get(clazz);
            if (provider != null) {
                StepDataResult<?> result = getProviderDataForCloseMonthProcessor(provider, request.getId(), gameSave);
                data.put(clazz, extractProviderData(result));
            }
        }
        return data;
    }

    /**
     * Retrieves the step data result for the "Close Month" processor based on the provided data provider.
     * Depending on the type of the provider, it invokes the appropriate overloaded method to fetch the data.
     *
     * @param provider  the data provider used to retrieve the step data
     * @param requestId the unique identifier of the game save request
     * @param gameSave  the game save entity containing the necessary data
     * @return the step data result containing the data retrieved by the provider
     */
    private StepDataResult<? extends ModelData> getProviderDataForCloseMonthProcessor(DataProvider provider, UUID requestId, GameSave gameSave) {
        return switch (provider) {
            case MonthlyGamesProcessProvider _, MonthlyPlayerGamesProcessProvider _,
                 AwardTrophyScoresProcessProvider _, AwardBlackWinsGamesProcessProvider _,
                 AwardCheckmateWinsGamesProcessProvider _, AwardSwissWinsGamesProcessProvider _,
                 SeasonGameSaveAwardProcessProvider _ -> provider.getDataForProcessor(requestId, gameSave);
            default -> provider.getDataForProcessor(requestId);
        };
    }

    /**
     * Collects data for the "Close Phase" handler by iterating over the required data providers
     * and invoking the appropriate method to retrieve the data for each provider.
     *
     * @param request           the game save request containing the necessary data
     * @param requiredProviders a list of classes representing the required data providers
     * @param gameSave          the game save entity containing the context for data retrieval
     * @return a map where the keys are the classes of the data providers and the values are the data
     * retrieved from each provider
     */
    public Map<Class<? extends DataProvider>, Object> collectDataForClosePhaseHandler(GameSaveRequest request, List<Class<? extends DataProvider>> requiredProviders, GameSave gameSave) {
        Map<Class<? extends DataProvider>, Object> data = new HashMap<>();
        for (Class<? extends DataProvider> clazz : requiredProviders) {
            DataProvider provider = dataProviders.get(clazz);
            if (provider != null) {
                StepDataResult<?> result = provider.getDataForProcessor(request.getId(), gameSave);
                data.put(clazz, extractProviderData(result));
            }
        }
        return data;
    }

    /**
     * Collects data for the "Update Phase" handler by iterating over the required data providers
     * and invoking the appropriate method to retrieve the data for each provider.
     *
     * @param request           the game save request containing the necessary data
     * @param requiredProviders a list of classes representing the required data providers
     * @param gameSave          the game save entity containing the context for data retrieval
     * @return a map where the keys are the classes of the data providers and the values are the data
     * retrieved from each provider
     */
    public Map<Class<? extends DataProvider>, Object> collectDataForUpdatePhaseHandler(GameSaveRequest request, List<Class<? extends DataProvider>> requiredProviders, GameSave gameSave) {
        Map<Class<? extends DataProvider>, Object> data = new HashMap<>();
        for (Class<? extends DataProvider> clazz : requiredProviders) {
            DataProvider provider = dataProviders.get(clazz);
            if (provider != null) {
                StepDataResult<?> result = getProviderDataForUpdatePhaseProcessor(provider, request.getId(), gameSave);
                data.put(clazz, extractProviderData(result));
            }
        }
        return data;
    }

    /**
     * Retrieves the step data result for the "Update Phase" processor based on the provided data provider.
     * Depending on the type of the provider, it invokes the appropriate overloaded method to fetch the data.
     *
     * @param provider  the data provider used to retrieve the step data
     * @param requestId the unique identifier of the game save request
     * @param gameSave  the game save entity containing the necessary data
     * @return the step data result containing the data retrieved by the provider
     */
    private StepDataResult<? extends ModelData> getProviderDataForUpdatePhaseProcessor(DataProvider provider, UUID requestId, GameSave gameSave) {
        return switch (provider) {
            case PreviousTempTournamentPhaseProcessProvider _, PreviousPhasePlayersProcessProvider _,
                 OnlyForProgressivePreviousPhasePlayersProcessProvider _,
                 CurrentPhaseTempCalendarEventProcessProvider _,
                 UpdatePhaseGroupsProcessProvider _, UpdatePhaseProcessProvider _ ->
                    provider.getDataForProcessor(requestId, gameSave);
            default -> provider.getDataForProcessor(requestId);
        };
    }

    /**
     * Collects data for the "Close Tournament" handler by iterating over the required data providers
     * and invoking the appropriate method to retrieve the data for each provider.
     *
     * @param request           the game save request containing the necessary data
     * @param requiredProviders a list of classes representing the required data providers
     * @param gameSave          the game save entity containing the context for data retrieval
     * @return a map where the keys are the classes of the data providers and the values are the data
     * retrieved from each provider
     */
    public Map<Class<? extends DataProvider>, Object> collectDataForCloseTournamentHandler(GameSaveRequest request, List<Class<? extends DataProvider>> requiredProviders, GameSave gameSave) {
        Map<Class<? extends DataProvider>, Object> data = new HashMap<>();
        for (Class<? extends DataProvider> clazz : requiredProviders) {
            DataProvider provider = dataProviders.get(clazz);
            if (provider != null) {
                StepDataResult<?> result = getProviderDataForCloseTournamentProcessor(provider, request.getId(), gameSave);
                data.put(clazz, extractProviderData(result));
            }
        }
        return data;
    }

    /**
     * Retrieves the step data result for the "Close Tournament" processor based on the provided data provider.
     * Depending on the type of the provider, it invokes the appropriate overloaded method to fetch the data.
     *
     * @param provider  the data provider used to retrieve the step data
     * @param requestId the unique identifier of the game save request
     * @param gameSave  the game save entity containing the necessary data
     * @return the step data result containing the data retrieved by the provider
     */
    private StepDataResult<? extends ModelData> getProviderDataForCloseTournamentProcessor(DataProvider provider, UUID requestId, GameSave gameSave) {
        return switch (provider) {
            case ChessTitleCandidatesFromTournamentProcessProvider _, UnfinishedTournamentPhaseProcessProvider _,
                 UnfinishedTournamentGroupProcessProvider _, UnfinishedTournamentGamesProcessProvider _,
                 CurrentTournamentProcessProvider _, TournamentGameSaveTrophyProcessProvider _,
                 TournamentPlayerPositionProcessProvider _, TournamentWinGamesCounterProcessProvider _,
                 GameSavePreviousMedalsProcessProvider _, TournamentMedalCandidatesProcessProvider _ ->
                    provider.getDataForProcessor(requestId, gameSave);
            default -> provider.getDataForProcessor(requestId);
        };
    }

    /**
     * Collects data for the "Complete Event" handler by iterating over the required data providers
     * and invoking the appropriate method to retrieve the data for each provider.
     *
     * @param request           the game save request containing the necessary data
     * @param requiredProviders a list of classes representing the required data providers
     * @param gameSave          the game save entity containing the context for data retrieval
     * @return a map where the keys are the classes of the data providers and the values are the data
     * retrieved from each provider
     */
    public Map<Class<? extends DataProvider>, Object> collectDataForCompleteEventHandler(GameSaveRequest request, List<Class<? extends DataProvider>> requiredProviders, GameSave gameSave) {
        Map<Class<? extends DataProvider>, Object> data = new HashMap<>();
        for (Class<? extends DataProvider> clazz : requiredProviders) {
            DataProvider provider = dataProviders.get(clazz);
            if (provider != null) {
                StepDataResult<?> result = getProviderDataForCompleteEventProcessor(provider, request.getId(), gameSave);
                data.put(clazz, extractProviderData(result));
            }
        }
        return data;
    }

    /**
     * Retrieves the step data result for the "Complete Event" processor based on the provided data provider.
     * Depending on the type of the provider, it invokes the appropriate overloaded method to fetch the data.
     *
     * @param provider  the data provider used to retrieve the step data
     * @param requestId the unique identifier of the game save request
     * @param gameSave  the game save entity containing the necessary data
     * @return the step data result containing the data retrieved by the provider
     */
    private StepDataResult<? extends ModelData> getProviderDataForCompleteEventProcessor(DataProvider provider, UUID requestId, GameSave gameSave) {
        return switch (provider) {
            case EventPlayerGamesProcessProvider _, EventGamesProcessProvider _,
                 EventGroupPlayersProcessProvider _ -> provider.getDataForProcessor(requestId, gameSave);
            default -> provider.getDataForProcessor(requestId);
        };
    }

    /**
     * Extracts the data from the given step data result.
     * If the result is null, it returns null. If the result contains a list, it returns the list.
     * Otherwise, it returns the single value contained in the result.
     *
     * @param result the step data result to extract data from
     * @return the extracted data, which can be a list, a single value, or null
     */
    private Object extractProviderData(StepDataResult<?> result) {
        if (result == null) {
            return null;
        } else if (result.isList()) {
            return result.getList();
        } else {
            return result.getSingle();
        }
    }
}
