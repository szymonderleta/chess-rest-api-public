package pl.derleta.chess.controller.assembler;

import jakarta.annotation.Nonnull;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.Link;
import org.springframework.hateoas.server.mvc.RepresentationModelAssemblerSupport;
import org.springframework.stereotype.Component;
import pl.derleta.chess.controller.SeasonGroupPlayerController;
import pl.derleta.chess.domain.model.season.SeasonGroupPlayer;
import pl.derleta.chess.domain.response.season.SeasonGroupPlayerResponse;
import pl.derleta.chess.mapper.season.SeasonGroupPlayerMapper;

import java.util.List;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;


/**
 * Assembler class for converting `SeasonGroupPlayer` domain objects into `SeasonGroupPlayerResponse` representations.
 * This class is responsible for adding HATEOAS links to the responses.
 */
@Component
public final class SeasonGroupPlayerAssembler extends RepresentationModelAssemblerSupport<SeasonGroupPlayer, SeasonGroupPlayerResponse> {

    /**
     * Mapper used to convert `SeasonGroupPlayer` objects to `SeasonGroupPlayerResponse` objects.
     */
    SeasonGroupPlayerMapper mapper;

    /**
     * Constructs a `SeasonGroupPlayerAssembler` with the specified `SeasonGroupPlayerMapper`.
     *
     * @param mapper the mapper used to convert `SeasonGroupPlayer` objects to `SeasonGroupPlayerResponse` objects
     */
    public SeasonGroupPlayerAssembler(SeasonGroupPlayerMapper mapper) {
        super(SeasonGroupPlayerController.class, SeasonGroupPlayerResponse.class);
        this.mapper = mapper;
    }

    /**
     * Converts a `SeasonGroupPlayer` domain object into a `SeasonGroupPlayerResponse` representation.
     * This method uses the mapper to transform the domain object and then adds HATEOAS links to the response.
     *
     * @param domainObject the `SeasonGroupPlayer` object to convert (must not be null)
     * @return the `SeasonGroupPlayerResponse` representation with HATEOAS links
     */
    @Override
    @Nonnull
    public SeasonGroupPlayerResponse toModel(@Nonnull SeasonGroupPlayer domainObject) {
        SeasonGroupPlayerResponse mappedResponse = mapper.toResponse(domainObject);
        return createModelWithLinks(mappedResponse);
    }

    /**
     * Adds HATEOAS links to a `SeasonGroupPlayerResponse` object.
     *
     * @param response the `SeasonGroupPlayerResponse` object to enhance with links
     * @return the `SeasonGroupPlayerResponse` object with the added links
     */
    private SeasonGroupPlayerResponse createModelWithLinks(SeasonGroupPlayerResponse response) {
        Link selfLink = linkTo(SeasonGroupPlayerController.class)
                .withSelfRel();
        response.add(selfLink);
        return response;
    }

    /**
     * Converts a list of `SeasonGroupPlayer` domain objects into a `CollectionModel` of `SeasonGroupPlayerResponse` representations.
     * This method maps each domain object to its response representation and wraps them in a collection.
     *
     * @param domainObjects the list of `SeasonGroupPlayer` objects to convert
     * @return a `CollectionModel` containing the `SeasonGroupPlayerResponse` representations
     */
    public CollectionModel<SeasonGroupPlayerResponse> toModel(List<SeasonGroupPlayer> domainObjects) {
        List<SeasonGroupPlayerResponse> responses = domainObjects.stream()
                .map(this::toModel)
                .toList();
        return CollectionModel.of(responses);
    }

}
