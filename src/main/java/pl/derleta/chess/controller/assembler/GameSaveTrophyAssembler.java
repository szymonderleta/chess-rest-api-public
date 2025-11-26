package pl.derleta.chess.controller.assembler;

import jakarta.annotation.Nonnull;
import org.springframework.hateoas.Link;
import org.springframework.hateoas.server.mvc.RepresentationModelAssemblerSupport;
import org.springframework.stereotype.Component;
import pl.derleta.chess.controller.GameSaveTrophyController;
import pl.derleta.chess.domain.model.game.save.GameSaveTrophy;
import pl.derleta.chess.domain.response.game.save.GameSaveTrophyResponse;
import pl.derleta.chess.mapper.game.save.GameSaveTrophyMapper;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;


/**
 * Assembler class for converting `GameSaveTrophy` domain objects into `GameSaveTrophyResponse` representations.
 * This class is responsible for adding HATEOAS links to the responses.
 */
@Component
public final class GameSaveTrophyAssembler extends RepresentationModelAssemblerSupport<GameSaveTrophy, GameSaveTrophyResponse> {

    /**
     * Mapper used to convert `GameSaveTrophy` objects to `GameSaveTrophyResponse` objects.
     */
    GameSaveTrophyMapper mapper;

    /**
     * Constructs a `GameSaveTrophyAssembler` with the specified `GameSaveTrophyMapper`.
     *
     * @param mapper the mapper used to convert `GameSaveTrophy` objects to `GameSaveTrophyResponse` objects
     */
    public GameSaveTrophyAssembler(GameSaveTrophyMapper mapper) {
        super(GameSaveTrophyController.class, GameSaveTrophyResponse.class);
        this.mapper = mapper;
    }

    /**
     * Converts a `GameSaveTrophy` domain object into a `GameSaveTrophyResponse` representation.
     * This method uses the mapper to transform the domain object and then adds HATEOAS links to the response.
     *
     * @param domainObject the `GameSaveTrophy` object to convert (must not be null)
     * @return the `GameSaveTrophyResponse` representation with HATEOAS links
     */
    @Override
    @Nonnull
    public GameSaveTrophyResponse toModel(@Nonnull GameSaveTrophy domainObject) {
        GameSaveTrophyResponse mappedResponse = mapper.toResponse(domainObject);
        return createModelWithLinks(mappedResponse);
    }

    /**
     * Adds HATEOAS links to a `GameSaveTrophyResponse` object.
     *
     * @param response the `GameSaveTrophyResponse` object to enhance with links
     * @return the `GameSaveTrophyResponse` object with the added links
     */
    private GameSaveTrophyResponse createModelWithLinks(GameSaveTrophyResponse response) {
        Link collectionLink = linkTo(GameSaveTrophyController.class)
                .withRel("gameSaveTrophies");
        response.add(collectionLink);
        return response;
    }

}
