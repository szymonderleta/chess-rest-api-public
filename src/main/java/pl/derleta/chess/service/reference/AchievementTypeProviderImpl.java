package pl.derleta.chess.service.reference;

import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.model.reference.achievement.AchievementType;
import pl.derleta.chess.mapper.reference.achievement.AchievementTypeMapper;
import pl.derleta.chess.repository.reference.achievement.AchievementTypeRepository;

import java.util.List;


/**
 * The {@code AchievementTypeProviderImpl} class is an implementation of the {@link AchievementTypeProvider}
 * interface and serves as the service layer responsible for managing operations related to achievement types.
 * <p>
 * This class interacts with the {@link AchievementTypeRepository} to perform persistence-related tasks and
 * utilizes {@link AchievementTypeMapper} to transform data between the entity and domain layers.
 * <p>
 * The primary goal of this class is to retrieve all available achievement types from the repository, map them
 * to the applicable domain model, and provide this data to other components in the application.
 * <p>
 * It is annotated as a Spring {@link Service} and employs constructor-based dependency injection through the
 * use of the {@link RequiredArgsConstructor} annotation.
 */
@Service
@RequiredArgsConstructor
public class AchievementTypeProviderImpl implements AchievementTypeProvider {

    @NonNull
    private final AchievementTypeRepository repository;

    @NonNull
    private final AchievementTypeMapper mapper;

    /**
     * Retrieves all achievement types from the repository, maps them from entities
     * to the domain model, and returns the result as a list.
     *
     * @return a list of {@code AchievementType} objects representing all achievement types
     * available in the system.
     */
    @Override
    public List<AchievementType> getAll() {
        return repository.findAll().stream()
                .map(mapper::toModel)
                .toList();
    }

}
