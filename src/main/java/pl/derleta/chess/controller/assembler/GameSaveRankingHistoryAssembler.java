package pl.derleta.chess.controller.assembler;

import jakarta.annotation.Nonnull;
import org.springframework.hateoas.Link;
import org.springframework.hateoas.server.mvc.RepresentationModelAssemblerSupport;
import org.springframework.stereotype.Component;
import pl.derleta.chess.controller.GameSaveRankingHistoryController;
import pl.derleta.chess.domain.model.game.save.GameSaveRankingHistory;
import pl.derleta.chess.domain.response.game.save.GameSaveRankingHistoryResponse;
import pl.derleta.chess.mapper.game.save.GameSaveRankingHistoryMapper;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;


/**
 * Assembler class for converting `GameSaveRankingHistory` domain objects into `GameSaveRankingHistoryResponse` representations.
 * This class is responsible for adding HATEOAS links to the responses.
 */
@Component
public final class GameSaveRankingHistoryAssembler extends RepresentationModelAssemblerSupport<GameSaveRankingHistory, GameSaveRankingHistoryResponse> {

    /**
     * Mapper used to convert `GameSaveRankingHistory` objects to `GameSaveRankingHistoryResponse` objects.
     */
    GameSaveRankingHistoryMapper mapper;

    /**
     * Constructs a `GameSaveRankingHistoryAssembler` with the specified `GameSaveRankingHistoryMapper`.
     *
     * @param mapper the mapper used to convert `GameSaveRankingHistory` objects to `GameSaveRankingHistoryResponse` objects
     */
    public GameSaveRankingHistoryAssembler(GameSaveRankingHistoryMapper mapper) {
        super(GameSaveRankingHistoryController.class, GameSaveRankingHistoryResponse.class);
        this.mapper = mapper;
    }

    /**
     * Converts a `GameSaveRankingHistory` domain object into a `GameSaveRankingHistoryResponse` representation.
     * This method uses the mapper to transform the domain object and then adds HATEOAS links to the response.
     *
     * @param domainObject the `GameSaveRankingHistory` object to convert (must not be null)
     * @return the `GameSaveRankingHistoryResponse` representation with HATEOAS links
     */
    @Override
    @Nonnull
    public GameSaveRankingHistoryResponse toModel(@Nonnull GameSaveRankingHistory domainObject) {
        GameSaveRankingHistoryResponse mappedResponse = mapper.toResponse(domainObject);
        return createModelWithLinks(mappedResponse);
    }

    /**
     * Adds HATEOAS links to a `GameSaveRankingHistoryResponse` object.
     *
     * @param response the `GameSaveRankingHistoryResponse` object to enhance with links
     * @return the `GameSaveRankingHistoryResponse` object with the added links
     */
    private GameSaveRankingHistoryResponse createModelWithLinks(GameSaveRankingHistoryResponse response) {
        Link collectionLink = linkTo(GameSaveRankingHistoryController.class)
                .withRel("gameSaveRankingHistory");
        response.add(collectionLink);
        return response;
    }

}
