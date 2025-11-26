package pl.derleta.chess.controller.assembler;

import jakarta.annotation.Nonnull;
import org.springframework.hateoas.Link;
import org.springframework.hateoas.server.mvc.RepresentationModelAssemblerSupport;
import org.springframework.stereotype.Component;
import pl.derleta.chess.controller.GameSaveRankingGlobalController;
import pl.derleta.chess.domain.model.game.save.GameSaveRankingGlobal;
import pl.derleta.chess.domain.response.game.save.GameSaveRankingGlobalResponse;
import pl.derleta.chess.mapper.game.save.GameSaveRankingGlobalMapper;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;


/**
 * Assembler class for converting `GameSaveRankingGlobal` domain objects into `GameSaveRankingGlobalResponse` representations.
 * This class is responsible for adding HATEOAS links to the responses.
 */
@Component
public final class GameSaveRankingGlobalAssembler extends RepresentationModelAssemblerSupport<GameSaveRankingGlobal, GameSaveRankingGlobalResponse> {

    /**
     * Mapper used to convert `GameSaveRankingGlobal` objects to `GameSaveRankingGlobalResponse` objects.
     */
    GameSaveRankingGlobalMapper mapper;

    /**
     * Constructs a `GameSaveRankingGlobalAssembler` with the specified `GameSaveRankingGlobalMapper`.
     *
     * @param mapper the mapper used to convert `GameSaveRankingGlobal` objects to `GameSaveRankingGlobalResponse` objects
     */
    public GameSaveRankingGlobalAssembler(GameSaveRankingGlobalMapper mapper) {
        super(GameSaveRankingGlobalController.class, GameSaveRankingGlobalResponse.class);
        this.mapper = mapper;
    }

    /**
     * Converts a `GameSaveRankingGlobal` domain object into a `GameSaveRankingGlobalResponse` representation.
     * This method uses the mapper to transform the domain object and then adds HATEOAS links to the response.
     *
     * @param domainObject the `GameSaveRankingGlobal` object to convert (must not be null)
     * @return the `GameSaveRankingGlobalResponse` representation with HATEOAS links
     */
    @Override
    @Nonnull
    public GameSaveRankingGlobalResponse toModel(@Nonnull GameSaveRankingGlobal domainObject) {
        GameSaveRankingGlobalResponse mappedResponse = mapper.toResponse(domainObject);
        return createModelWithLinks(mappedResponse);
    }

    /**
     * Adds HATEOAS links to a `GameSaveRankingGlobalResponse` object.
     *
     * @param response the `GameSaveRankingGlobalResponse` object to enhance with links
     * @return the `GameSaveRankingGlobalResponse` object with the added links
     */
    private GameSaveRankingGlobalResponse createModelWithLinks(GameSaveRankingGlobalResponse response) {
        Link collectionLink = linkTo(GameSaveRankingGlobalController.class)
                .withRel("gameSaveRankingGlobal");
        response.add(collectionLink);
        return response;
    }

}
