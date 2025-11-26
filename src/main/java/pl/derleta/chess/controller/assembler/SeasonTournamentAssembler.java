package pl.derleta.chess.controller.assembler;

import jakarta.annotation.Nonnull;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.Link;
import org.springframework.hateoas.server.mvc.RepresentationModelAssemblerSupport;
import org.springframework.stereotype.Component;
import pl.derleta.chess.controller.SeasonTournamentController;
import pl.derleta.chess.domain.model.season.SeasonTournament;
import pl.derleta.chess.domain.response.season.SeasonTournamentResponse;
import pl.derleta.chess.mapper.season.SeasonTournamentMapper;

import java.util.List;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;


/**
 * Assembler class for converting `SeasonTournament` domain objects into `SeasonTournamentResponse` representations.
 * This class is responsible for adding HATEOAS links to the responses.
 */
@Component
public final class SeasonTournamentAssembler extends RepresentationModelAssemblerSupport<SeasonTournament, SeasonTournamentResponse> {

    /**
     * Mapper used to convert `SeasonTournament` objects to `SeasonTournamentResponse` objects.
     */
    SeasonTournamentMapper mapper;

    /**
     * Constructs a `SeasonTournamentAssembler` with the specified `SeasonTournamentMapper`.
     *
     * @param mapper the mapper used to convert `SeasonTournament` objects to `SeasonTournamentResponse` objects
     */
    public SeasonTournamentAssembler(SeasonTournamentMapper mapper) {
        super(SeasonTournamentController.class, SeasonTournamentResponse.class);
        this.mapper = mapper;
    }

    /**
     * Converts a `SeasonTournament` domain object into a `SeasonTournamentResponse` representation.
     * This method uses the mapper to transform the domain object and then adds HATEOAS links to the response.
     *
     * @param domainObject the `SeasonTournament` object to convert (must not be null)
     * @return the `SeasonTournamentResponse` representation with HATEOAS links
     */
    @Override
    @Nonnull
    public SeasonTournamentResponse toModel(@Nonnull SeasonTournament domainObject) {
        SeasonTournamentResponse mappedResponse = mapper.toResponse(domainObject);
        return createModelWithLinks(mappedResponse);
    }

    /**
     * Adds HATEOAS links to a `SeasonTournamentResponse` object.
     *
     * @param response the `SeasonTournamentResponse` object to enhance with links
     * @return the `SeasonTournamentResponse` object with the added links
     */
    private SeasonTournamentResponse createModelWithLinks(SeasonTournamentResponse response) {
        Link selfLink = linkTo(SeasonTournamentController.class)
                .withSelfRel();
        response.add(selfLink);
        return response;
    }

    /**
     * Converts a list of `SeasonTournament` domain objects into a `CollectionModel` of `SeasonTournamentResponse` representations.
     * This method maps each domain object to its response representation and wraps them in a collection.
     *
     * @param domainObjects the list of `SeasonTournament` objects to convert
     * @return a `CollectionModel` containing the `SeasonTournamentResponse` representations
     */
    public CollectionModel<SeasonTournamentResponse> toModel(List<SeasonTournament> domainObjects) {
        List<SeasonTournamentResponse> responses = domainObjects.stream()
                .map(this::toModel)
                .toList();
        return CollectionModel.of(responses);
    }

}
