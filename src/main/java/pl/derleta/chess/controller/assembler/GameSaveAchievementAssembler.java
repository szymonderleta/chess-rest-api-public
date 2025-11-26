package pl.derleta.chess.controller.assembler;

import jakarta.annotation.Nonnull;
import org.springframework.hateoas.Link;
import org.springframework.hateoas.server.mvc.RepresentationModelAssemblerSupport;
import org.springframework.stereotype.Component;
import pl.derleta.chess.controller.GameSaveAchievementController;
import pl.derleta.chess.domain.model.game.save.GameSaveAchievement;
import pl.derleta.chess.domain.response.game.save.GameSaveAchievementResponse;
import pl.derleta.chess.exceptions.MapperNullResponseException;
import pl.derleta.chess.exceptions.NullDomainObjectException;
import pl.derleta.chess.mapper.game.save.GameSaveAchievementMapper;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;


/**
 * The GameSaveAchievementAssembler is a component responsible for converting
 * {@link GameSaveAchievement} domain models into {@link GameSaveAchievementResponse} resource
 * representations, adhering to HATEOAS principles by including hypermedia links
 * in the resulting representations.
 * <p>
 * This class extends {@link RepresentationModelAssemblerSupport}, allowing it to
 * integrate easily with Spring's HATEOAS framework for generating RESTful web services.
 * It leverages a {@link GameSaveAchievementMapper} to handle the mapping process
 * between domain objects and resource representations.
 * <p>
 * Responsibilities:
 * - Converts domain objects of type {@link GameSaveAchievement} into
 * HATEOAS-compliant resources of type {@link GameSaveAchievementResponse}.
 * - Adds hypermedia links to the resulting resource representations, enabling
 * easy navigation and discoverability of associated endpoints.
 * <p>
 * Constructor:
 * - Requires a non-null {@link GameSaveAchievementMapper} instance to perform
 * the mapping between domain models and response representations.
 * <p>
 * Key Methods:
 * - {@link #toModel(GameSaveAchievement)}: Converts a given domain object into
 * its corresponding resource representation, ensuring the addition of
 * hypermedia links.
 * <p>
 * Dependencies:
 * - {@link GameSaveAchievementMapper}: Handles the mapping from the domain
 * model to the HTTP response model.
 */
@Component
public final class GameSaveAchievementAssembler extends RepresentationModelAssemblerSupport<GameSaveAchievement, GameSaveAchievementResponse> {

    GameSaveAchievementMapper mapper;

    /**
     * Constructs a new instance of {@code GameSaveAchievementAssembler}.
     * This assembler is responsible for converting {@link GameSaveAchievement} domain models
     * into {@link GameSaveAchievementResponse} resource representations while ensuring they are
     * enriched with HATEOAS-compliant hypermedia links. It uses the provided {@link GameSaveAchievementMapper}
     * to perform the necessary mapping between domain models and response representations.
     *
     * @param mapper the {@link GameSaveAchievementMapper} used for mapping between domain models
     *               and response representations; must not be null
     */
    public GameSaveAchievementAssembler(GameSaveAchievementMapper mapper) {
        super(GameSaveAchievementController.class, GameSaveAchievementResponse.class);
        this.mapper = mapper;
    }

    /**
     * Converts a {@link GameSaveAchievement} domain model into a {@link GameSaveAchievementResponse} resource representation.
     * The resulting resource includes hypermedia links for HATEOAS compliance.
     *
     * @param domainObject the GameSaveAchievement domain object to be converted into a resource representation; must not be null
     * @return a GameSaveAchievementResponse object containing the converted data and associated hypermedia links
     * @throws NullDomainObjectException   if the provided domain object is null
     * @throws MapperNullResponseException if the mapper returns a null response
     */
    @Override
    @Nonnull
    public GameSaveAchievementResponse toModel(@Nonnull GameSaveAchievement domainObject) {
        GameSaveAchievementResponse mappedResponse = mapper.toResponse(domainObject);
        return createModelWithLinks(mappedResponse);
    }

    /**
     * Enhances the provided {@link GameSaveAchievementResponse} response by adding HATEOAS-compliant
     * hypermedia links, including a link to the collection of game save achievements.
     *
     * @param response the {@link GameSaveAchievementResponse} object to which hypermedia links will be added; must not be null
     * @return the updated {@link GameSaveAchievementResponse} containing the newly added hypermedia links
     */
    private GameSaveAchievementResponse createModelWithLinks(GameSaveAchievementResponse response) {
        Link collectionLink = linkTo(GameSaveAchievementController.class)
                .withRel("gameSaveAchievements");
        response.add(collectionLink);
        return response;
    }

}
