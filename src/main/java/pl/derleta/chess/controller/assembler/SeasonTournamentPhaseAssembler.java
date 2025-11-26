package pl.derleta.chess.controller.assembler;

import jakarta.annotation.Nonnull;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.Link;
import org.springframework.hateoas.server.mvc.RepresentationModelAssemblerSupport;
import org.springframework.stereotype.Component;
import pl.derleta.chess.controller.SeasonTournamentPhaseController;
import pl.derleta.chess.domain.model.season.SeasonTournamentPhase;
import pl.derleta.chess.domain.response.season.SeasonTournamentPhaseResponse;
import pl.derleta.chess.mapper.season.SeasonTournamentPhaseMapper;

import java.util.List;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;


/**
 * Assembler class for converting `SeasonTournamentPhase` domain objects into `SeasonTournamentPhaseResponse` representations.
 * This class is responsible for adding HATEOAS links to the responses.
 */
@Component
public final class SeasonTournamentPhaseAssembler extends RepresentationModelAssemblerSupport<SeasonTournamentPhase, SeasonTournamentPhaseResponse> {

    /**
     * Mapper used to convert `SeasonTournamentPhase` objects to `SeasonTournamentPhaseResponse` objects.
     */
    SeasonTournamentPhaseMapper mapper;

    /**
     * Constructs a `SeasonTournamentPhaseAssembler` with the specified `SeasonTournamentPhaseMapper`.
     *
     * @param mapper the mapper used to convert `SeasonTournamentPhase` objects to `SeasonTournamentPhaseResponse` objects
     */
    public SeasonTournamentPhaseAssembler(SeasonTournamentPhaseMapper mapper) {
        super(SeasonTournamentPhaseController.class, SeasonTournamentPhaseResponse.class);
        this.mapper = mapper;
    }

    /**
     * Converts a `SeasonTournamentPhase` domain object into a `SeasonTournamentPhaseResponse` representation.
     * This method uses the mapper to transform the domain object and then adds HATEOAS links to the response.
     *
     * @param domainObject the `SeasonTournamentPhase` object to convert (must not be null)
     * @return the `SeasonTournamentPhaseResponse` representation with HATEOAS links
     */
    @Override
    @Nonnull
    public SeasonTournamentPhaseResponse toModel(@Nonnull SeasonTournamentPhase domainObject) {
        SeasonTournamentPhaseResponse mappedResponse = mapper.toResponse(domainObject);
        return createModelWithLinks(mappedResponse);
    }

    /**
     * Adds HATEOAS links to a `SeasonTournamentPhaseResponse` object.
     *
     * @param response the `SeasonTournamentPhaseResponse` object to enhance with links
     * @return the `SeasonTournamentPhaseResponse` object with the added links
     */
    private SeasonTournamentPhaseResponse createModelWithLinks(SeasonTournamentPhaseResponse response) {
        Link selfLink = linkTo(SeasonTournamentPhaseController.class)
                .withSelfRel();
        response.add(selfLink);
        return response;
    }

    /**
     * Converts a list of `SeasonTournamentPhase` domain objects into a `CollectionModel` of `SeasonTournamentPhaseResponse` representations.
     * This method maps each domain object to its response representation and wraps them in a collection.
     *
     * @param domainObjects the list of `SeasonTournamentPhase` objects to convert
     * @return a `CollectionModel` containing the `SeasonTournamentPhaseResponse` representations
     */
    public CollectionModel<SeasonTournamentPhaseResponse> toModel(List<SeasonTournamentPhase> domainObjects) {
        List<SeasonTournamentPhaseResponse> responses = domainObjects.stream()
                .map(this::toModel)
                .toList();
        return CollectionModel.of(responses);
    }

}
