package pl.derleta.chess.controller.assembler;

import jakarta.annotation.Nonnull;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.Link;
import org.springframework.hateoas.server.mvc.RepresentationModelAssemblerSupport;
import org.springframework.stereotype.Component;
import pl.derleta.chess.controller.SeasonPhaseGroupController;
import pl.derleta.chess.domain.model.season.SeasonPhaseGroup;
import pl.derleta.chess.domain.response.season.SeasonPhaseGroupResponse;
import pl.derleta.chess.mapper.season.SeasonPhaseGroupMapper;

import java.util.List;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;


/**
 * Assembler class for converting `SeasonPhaseGroup` domain objects into `SeasonPhaseGroupResponse` representations.
 * This class is responsible for adding HATEOAS links to the responses.
 */
@Component
public final class SeasonPhaseGroupAssembler extends RepresentationModelAssemblerSupport<SeasonPhaseGroup, SeasonPhaseGroupResponse> {

    /**
     * Mapper used to convert `SeasonPhaseGroup` objects to `SeasonPhaseGroupResponse` objects.
     */
    SeasonPhaseGroupMapper mapper;

    /**
     * Constructs a `SeasonPhaseGroupAssembler` with the specified `SeasonPhaseGroupMapper`.
     *
     * @param mapper the mapper used to convert `SeasonPhaseGroup` objects to `SeasonPhaseGroupResponse` objects
     */
    public SeasonPhaseGroupAssembler(SeasonPhaseGroupMapper mapper) {
        super(SeasonPhaseGroupController.class, SeasonPhaseGroupResponse.class);
        this.mapper = mapper;
    }

    /**
     * Converts a `SeasonPhaseGroup` domain object into a `SeasonPhaseGroupResponse` representation.
     * This method uses the mapper to transform the domain object and then adds HATEOAS links to the response.
     *
     * @param domainObject the `SeasonPhaseGroup` object to convert (must not be null)
     * @return the `SeasonPhaseGroupResponse` representation with HATEOAS links
     */
    @Override
    @Nonnull
    public SeasonPhaseGroupResponse toModel(@Nonnull SeasonPhaseGroup domainObject) {
        SeasonPhaseGroupResponse mappedResponse = mapper.toResponse(domainObject);
        return createModelWithLinks(mappedResponse);
    }

    /**
     * Adds HATEOAS links to a `SeasonPhaseGroupResponse` object.
     *
     * @param response the `SeasonPhaseGroupResponse` object to enhance with links
     * @return the `SeasonPhaseGroupResponse` object with the added links
     */
    private SeasonPhaseGroupResponse createModelWithLinks(SeasonPhaseGroupResponse response) {
        Link selfLink = linkTo(SeasonPhaseGroupController.class)
                .withSelfRel();
        response.add(selfLink);
        return response;
    }

    /**
     * Converts a list of `SeasonPhaseGroup` domain objects into a `CollectionModel` of `SeasonPhaseGroupResponse` representations.
     * This method maps each domain object to its response representation and wraps them in a collection.
     *
     * @param domainObjects the list of `SeasonPhaseGroup` objects to convert
     * @return a `CollectionModel` containing the `SeasonPhaseGroupResponse` representations
     */
    public CollectionModel<SeasonPhaseGroupResponse> toModel(List<SeasonPhaseGroup> domainObjects) {
        List<SeasonPhaseGroupResponse> responses = domainObjects.stream()
                .map(this::toModel)
                .toList();
        return CollectionModel.of(responses);
    }

}
