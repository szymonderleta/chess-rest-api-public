package pl.derleta.chess.controller.assembler;

import jakarta.annotation.Nonnull;
import org.springframework.data.domain.Page;
import org.springframework.hateoas.IanaLinkRelations;
import org.springframework.hateoas.Link;
import org.springframework.hateoas.PagedModel;
import org.springframework.hateoas.server.mvc.RepresentationModelAssemblerSupport;
import org.springframework.stereotype.Component;
import pl.derleta.chess.controller.GameSaveHistoryController;
import pl.derleta.chess.domain.model.game.save.GameSaveHistorySeason;
import pl.derleta.chess.domain.response.game.save.GameSaveHistorySeasonResponse;
import pl.derleta.chess.mapper.game.save.GameSaveHistorySeasonMapper;

import java.util.List;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;

/**
 * Assembler class for converting `GameSaveHistorySeason` domain objects into `GameSaveHistorySeasonResponse` representations.
 * This class is responsible for adding HATEOAS links to the responses.
 */
@Component
public final class GameSaveHistoryAssembler extends RepresentationModelAssemblerSupport<GameSaveHistorySeason, GameSaveHistorySeasonResponse> {

    GameSaveHistorySeasonMapper mapper;

    public GameSaveHistoryAssembler(GameSaveHistorySeasonMapper mapper) {
        super(GameSaveHistoryController.class, GameSaveHistorySeasonResponse.class);
        this.mapper = mapper;
    }

    /**
     * Converts a `GameSaveHistorySeason` domain object into a `GameSaveHistorySeasonResponse` representation.
     * This method uses the mapper to transform the domain object and then adds HATEOAS links to the response.
     *
     * @param domainObject the `GameSaveHistorySeason` object to convert (must not be null)
     * @return the `GameSaveHistorySeasonResponse` representation with HATEOAS links
     */
    @Override
    @Nonnull
    public GameSaveHistorySeasonResponse toModel(@Nonnull GameSaveHistorySeason domainObject) {
        GameSaveHistorySeasonResponse mappedResponse = mapper.toResponse(domainObject);
        return createModelWithLinks(mappedResponse);
    }

    /**
     * Converts a paginated `Page` of `GameSaveHistorySeason` domain objects into a `PagedModel` of `GameSaveHistorySeasonResponse` representations.
     * This method maps each domain object to its response representation, adds pagination metadata, and appends pagination links.
     *
     * @param page the paginated `Page` of `GameSaveHistorySeason` objects (must not be null)
     * @return a `PagedModel` containing the response representations and pagination metadata
     */
    @Nonnull
    public PagedModel<GameSaveHistorySeasonResponse> toPagedModel(@Nonnull Page<GameSaveHistorySeason> page) {
        List<GameSaveHistorySeasonResponse> responses = page.getContent().stream()
                .map(this::toModel)
                .toList();

        PagedModel.PageMetadata metadata = new PagedModel.PageMetadata(
                page.getSize(),
                page.getNumber(),
                page.getTotalElements(),
                page.getTotalPages());

        PagedModel<GameSaveHistorySeasonResponse> pagedModel = PagedModel.of(responses, metadata);
        addPaginationLinks(pagedModel, page);

        return pagedModel;
    }

    /**
     * Adds a collection link to the given `GameSaveHistorySeasonResponse` object.
     *
     * @param response the `GameSaveHistorySeasonResponse` object to enhance with a collection link
     * @return the `GameSaveHistorySeasonResponse` object with the added collection link
     */
    private GameSaveHistorySeasonResponse createModelWithLinks(GameSaveHistorySeasonResponse response) {
        Link collectionLink = linkTo(GameSaveHistoryController.class)
                .withRel("gameSaveHistorySeason");
        response.add(collectionLink);
        return response;
    }

    /**
     * Adds pagination links (next, previous, first, last) to the given `PagedModel`.
     *
     * @param pagedModel the `PagedModel` to enhance with pagination links
     * @param page       the `Page` object containing pagination information
     */
    private void addPaginationLinks(PagedModel<GameSaveHistorySeasonResponse> pagedModel, Page<?> page) {
        String basePath = linkTo(GameSaveHistoryController.class).toUri().toString();

        if (page.hasNext()) {
            pagedModel.add(createPageLink(basePath, page.getNumber() + 1, page.getSize(), String.valueOf(IanaLinkRelations.NEXT)));
        }

        if (page.hasPrevious()) {
            pagedModel.add(createPageLink(basePath, page.getNumber() - 1, page.getSize(), String.valueOf(IanaLinkRelations.PREV)));
        }

        pagedModel.add(createPageLink(basePath, 0, page.getSize(), String.valueOf(IanaLinkRelations.FIRST)));

        if (page.getTotalPages() > 0) {
            pagedModel.add(createPageLink(basePath, page.getTotalPages() - 1, page.getSize(), String.valueOf(IanaLinkRelations.LAST)));
        }
    }

    /**
     * Creates a pagination link with the specified parameters.
     *
     * @param basePath   the base path of the URL
     * @param pageNumber the page number to include in the link
     * @param pageSize   the page size to include in the link
     * @param rel        the relation type of the link (e.g., "next", "prev", "first", "last")
     * @return the created `Link` object
     */
    private Link createPageLink(String basePath, int pageNumber, int pageSize, String rel) {
        return Link.of(String.format("%s/season?page=%d&size=%d", basePath, pageNumber, pageSize))
                .withRel(rel);
    }

}
