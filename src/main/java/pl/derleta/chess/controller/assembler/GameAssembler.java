package pl.derleta.chess.controller.assembler;

import jakarta.annotation.Nonnull;
import org.springframework.data.domain.Page;
import org.springframework.data.web.PagedResourcesAssembler;
import org.springframework.hateoas.Link;
import org.springframework.hateoas.PagedModel;
import org.springframework.hateoas.server.mvc.RepresentationModelAssemblerSupport;
import org.springframework.stereotype.Component;
import pl.derleta.chess.controller.GameController;
import pl.derleta.chess.domain.model.game.Game;
import pl.derleta.chess.domain.response.game.GameResponse;
import pl.derleta.chess.mapper.game.GameMapper;

import java.util.List;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;

/**
 * Assembler class for converting `Game` domain objects into `GameResponse` representations.
 * This class is responsible for adding HATEOAS links to the responses and supports paginated responses.
 */
@Component
public final class GameAssembler extends RepresentationModelAssemblerSupport<Game, GameResponse> {

    private final GameMapper mapper;

    /**
     * Constructs a `GameAssembler` with the specified `GameMapper`.
     *
     * @param mapper the mapper used to convert `Game` objects to `GameResponse` objects
     */
    public GameAssembler(GameMapper mapper) {
        super(GameController.class, GameResponse.class);
        this.mapper = mapper;
    }

    /**
     * Converts a `Game` domain object into a `GameResponse` representation.
     *
     * @param domainObject the `Game` object to convert (must not be null)
     * @return the `GameResponse` representation with HATEOAS links
     */
    @Override
    @Nonnull
    public GameResponse toModel(@Nonnull Game domainObject) {
        GameResponse mappedResponse = mapper.toResponse(domainObject);
        return createModelWithLinks(mappedResponse);
    }

    /**
     * Converts a list of `Game` domain objects into a list of `GameResponse` representations.
     *
     * @param domainObjects the list of `Game` objects to convert; if null or empty, returns an empty list
     * @return a list of `GameResponse` representations
     */
    public List<GameResponse> toModel(List<Game> domainObjects) {
        if (domainObjects == null || domainObjects.isEmpty()) {
            return List.of();
        }
        return domainObjects.stream()
                .map(this::toModel)
                .toList();
    }

    /**
     * Adds HATEOAS links to a `GameResponse` object.
     *
     * @param response the `GameResponse` object to enhance with links
     * @return the `GameResponse` object with added links
     */
    private GameResponse createModelWithLinks(GameResponse response) {
        Link selfLink = linkTo(GameController.class)
                .slash(response.getId())
                .withSelfRel();
        response.add(selfLink);
        return response;
    }

    /**
     * Converts a paginated `Page` of `Game` domain objects into a `PagedModel` of `GameResponse` representations.
     *
     * @param page                    the paginated `Page` of `Game` objects
     * @param pagedResourcesAssembler the assembler for creating the `PagedModel`
     * @return a `PagedModel` of `GameResponse` representations
     */
    public PagedModel<GameResponse> toPagedModel(Page<Game> page, PagedResourcesAssembler<Game> pagedResourcesAssembler) {
        return pagedResourcesAssembler.toModel(page, this);
    }
}
