package pl.derleta.chess.controller.assembler;

import org.springframework.hateoas.Link;
import org.springframework.hateoas.server.mvc.RepresentationModelAssemblerSupport;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import pl.derleta.chess.controller.AchievementTypeController;
import pl.derleta.chess.domain.model.reference.achievement.AchievementType;
import pl.derleta.chess.domain.response.reference.AchievementTypeResponse;
import pl.derleta.chess.mapper.reference.achievement.AchievementTypeMapper;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;


/**
 * The AchievementTypeAssembler class is responsible for converting {@link AchievementType}
 * domain models into {@link AchievementTypeResponse} resource representations while adding
 * Hypermedia as the Engine of Application State (HATEOAS) links.
 * <p>
 * This assembler extends {@link RepresentationModelAssemblerSupport} to provide helper methods for
 * creating and enriching resource representations. It relies on the {@link AchievementTypeMapper}
 * for mapping logic and is primarily used within the {@link AchievementTypeController} to build
 * API responses.
 */
@Component
public class AchievementTypeAssembler extends RepresentationModelAssemblerSupport<AchievementType, AchievementTypeResponse> {

    AchievementTypeMapper mapper;

    /**
     * Constructs an instance of AchievementTypeAssembler and associates it
     * with the AchievementTypeController and AchievementTypeResponse classes
     * to facilitate mapping between domain models and resource representations.
     *
     * @param mapper the AchievementTypeMapper responsible for converting between
     *               domain objects and their corresponding resource representations must not be null
     */
    public AchievementTypeAssembler(AchievementTypeMapper mapper) {
        super(AchievementTypeController.class, AchievementTypeResponse.class);
        this.mapper = mapper;
    }

    /**
     * Converts an {@link AchievementType} domain object into an {@link AchievementTypeResponse}
     * resource representation and adds hypermedia links to it.
     *
     * @param domainObject the {@link AchievementType} domain object to be converted; must not be null
     * @return the {@link AchievementTypeResponse} resource representation with added hypermedia links
     * @throws IllegalArgumentException if the domainObject is null (enforced by the @NonNull annotation)
     */
    @NonNull
    @Override
    public AchievementTypeResponse toModel(@NonNull AchievementType domainObject) {
        AchievementTypeResponse response = mapper.toResponse(domainObject);
        return createModelWithLinks(response);
    }

    /**
     * Enhances the provided AchievementTypeResponse object with hypermedia links,
     * including a link to retrieve all achievement types.
     *
     * @param response the AchievementTypeResponse object to which hypermedia links will be added must not be null
     * @return the updated AchievementTypeResponse object with added hypermedia links
     */
    private AchievementTypeResponse createModelWithLinks(AchievementTypeResponse response) {
        Link allTypesLink = linkTo(AchievementTypeController.class)
                .withRel("achievementTypes");
        response.add(allTypesLink);
        return response;
    }

}
