package pl.derleta.chess.controller.assembler;

import jakarta.annotation.Nonnull;
import org.springframework.hateoas.Link;
import org.springframework.hateoas.server.mvc.RepresentationModelAssemblerSupport;
import org.springframework.stereotype.Component;
import pl.derleta.chess.controller.GameSaveSeasonController;
import pl.derleta.chess.domain.model.game.save.GameSaveSeason;
import pl.derleta.chess.domain.response.game.save.GameSaveSeasonResponse;
import pl.derleta.chess.mapper.game.save.GameSaveSeasonMapper;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;


/**
 * Assembler class for converting `GameSaveSeason` domain objects into `GameSaveSeasonResponse` representations.
 * This class is responsible for adding HATEOAS links to the responses.
 */
@Component
public final class GameSaveSeasonAssembler extends RepresentationModelAssemblerSupport<GameSaveSeason, GameSaveSeasonResponse> {

    /**
     * Mapper used to convert `GameSaveSeason` objects to `GameSaveSeasonResponse` objects.
     */
    GameSaveSeasonMapper mapper;

    /**
     * Constructs a `GameSaveSeasonAssembler` with the specified `GameSaveSeasonMapper`.
     *
     * @param mapper the mapper used to convert `GameSaveSeason` objects to `GameSaveSeasonResponse` objects
     */
    public GameSaveSeasonAssembler(GameSaveSeasonMapper mapper) {
        super(GameSaveSeasonController.class, GameSaveSeasonResponse.class);
        this.mapper = mapper;
    }

    /**
     * Converts a `GameSaveSeason` domain object into a `GameSaveSeasonResponse` representation.
     * This method uses the mapper to transform the domain object and then adds HATEOAS links to the response.
     *
     * @param domainObject the `GameSaveSeason` object to convert (must not be null)
     * @return the `GameSaveSeasonResponse` representation with HATEOAS links
     */
    @Override
    @Nonnull
    public GameSaveSeasonResponse toModel(@Nonnull GameSaveSeason domainObject) {
        GameSaveSeasonResponse mappedResponse = mapper.toResponse(domainObject);
        return createModelWithLinks(mappedResponse);
    }

    /**
     * Adds HATEOAS links to a `GameSaveSeasonResponse` object.
     *
     * @param response the `GameSaveSeasonResponse` object to enhance with links
     * @return the `GameSaveSeasonResponse` object with the added links
     */
    private GameSaveSeasonResponse createModelWithLinks(GameSaveSeasonResponse response) {
        Link collectionLink = linkTo(GameSaveSeasonController.class)
                .withRel("gameSaveSeason");
        response.add(collectionLink);
        return response;
    }

}
