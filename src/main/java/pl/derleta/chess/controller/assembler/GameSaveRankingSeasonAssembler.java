package pl.derleta.chess.controller.assembler;

import jakarta.annotation.Nonnull;
import org.springframework.hateoas.Link;
import org.springframework.hateoas.server.mvc.RepresentationModelAssemblerSupport;
import org.springframework.stereotype.Component;
import pl.derleta.chess.controller.GameSaveRankingSeasonController;
import pl.derleta.chess.domain.model.game.save.GameSaveRankingSeason;
import pl.derleta.chess.domain.response.game.save.GameSaveRankingSeasonResponse;
import pl.derleta.chess.mapper.game.save.GameSaveRankingSeasonMapper;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;


/**
 * Assembler class for converting `GameSaveRankingSeason` domain objects into `GameSaveRankingSeasonResponse` representations.
 * This class is responsible for adding HATEOAS links to the responses.
 */
@Component
public final class GameSaveRankingSeasonAssembler extends RepresentationModelAssemblerSupport<GameSaveRankingSeason, GameSaveRankingSeasonResponse> {

    /**
     * Mapper used to convert `GameSaveRankingSeason` objects to `GameSaveRankingSeasonResponse` objects.
     */
    GameSaveRankingSeasonMapper mapper;

    /**
     * Constructs a `GameSaveRankingSeasonAssembler` with the specified `GameSaveRankingSeasonMapper`.
     *
     * @param mapper the mapper used to convert `GameSaveRankingSeason` objects to `GameSaveRankingSeasonResponse` objects
     */
    public GameSaveRankingSeasonAssembler(GameSaveRankingSeasonMapper mapper) {
        super(GameSaveRankingSeasonController.class, GameSaveRankingSeasonResponse.class);
        this.mapper = mapper;
    }

    /**
     * Converts a `GameSaveRankingSeason` domain object into a `GameSaveRankingSeasonResponse` representation.
     * This method uses the mapper to transform the domain object and then adds HATEOAS links to the response.
     *
     * @param domainObject the `GameSaveRankingSeason` object to convert (must not be null)
     * @return the `GameSaveRankingSeasonResponse` representation with HATEOAS links
     */
    @Override
    @Nonnull
    public GameSaveRankingSeasonResponse toModel(@Nonnull GameSaveRankingSeason domainObject) {
        GameSaveRankingSeasonResponse mappedResponse = mapper.toResponse(domainObject);
        return createModelWithLinks(mappedResponse);
    }

    /**
     * Adds HATEOAS links to a `GameSaveRankingSeasonResponse` object.
     *
     * @param response the `GameSaveRankingSeasonResponse` object to enhance with links
     * @return the `GameSaveRankingSeasonResponse` object with the added links
     */
    private GameSaveRankingSeasonResponse createModelWithLinks(GameSaveRankingSeasonResponse response) {
        Link collectionLink = linkTo(GameSaveRankingSeasonController.class)
                .withRel("gameSaveRankingSeason");
        response.add(collectionLink);
        return response;
    }

}
