package pl.derleta.chess.controller.assembler;

import jakarta.annotation.Nonnull;
import org.springframework.hateoas.Link;
import org.springframework.hateoas.server.mvc.RepresentationModelAssemblerSupport;
import org.springframework.stereotype.Component;
import pl.derleta.chess.controller.GameSaveAchievementController;
import pl.derleta.chess.domain.model.view.VAchievementProgress;
import pl.derleta.chess.domain.response.view.VAchievementProgressResponse;
import pl.derleta.chess.mapper.view.VAchievementProgressMapper;

import java.util.Map;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;

/**
 * Assembler class for converting `VAchievementProgress` domain objects into `VAchievementProgressResponse` representations.
 * This class is responsible for adding HATEOAS links to the responses.
 */
@Component
public final class VAchievementProgressAssembler extends RepresentationModelAssemblerSupport<VAchievementProgress, VAchievementProgressResponse> {

    /**
     * Mapper used to convert `VAchievementProgress` objects to `VAchievementProgressResponse` objects.
     */
    VAchievementProgressMapper mapper;

    /**
     * Constructs a `VAchievementProgressAssembler` with the specified `VAchievementProgressMapper`.
     *
     * @param mapper the mapper used to convert `VAchievementProgress` objects to `VAchievementProgressResponse` objects
     */
    public VAchievementProgressAssembler(VAchievementProgressMapper mapper) {
        super(GameSaveAchievementController.class, VAchievementProgressResponse.class);
        this.mapper = mapper;
    }

    /**
     * Converts a `VAchievementProgress` domain object into a `VAchievementProgressResponse` representation.
     * This method uses the mapper to transform the domain object and then adds HATEOAS links to the response.
     *
     * @param domainObject the `VAchievementProgress` object to convert (must not be null)
     * @return the `VAchievementProgressResponse` representation with HATEOAS links
     */
    @Override
    @Nonnull
    public VAchievementProgressResponse toModel(@Nonnull VAchievementProgress domainObject) {
        VAchievementProgressResponse mappedResponse = mapper.toResponse(domainObject);
        return createModelWithLinks(mappedResponse);
    }

    /**
     * Adds HATEOAS links to a `VAchievementProgressResponse` object.
     *
     * @param response the `VAchievementProgressResponse` object to enhance with links
     * @return the `VAchievementProgressResponse` object with the added links
     */
    private VAchievementProgressResponse createModelWithLinks(VAchievementProgressResponse response) {
        Link collectionLink = linkTo(GameSaveAchievementController.class)
                .slash("progress")
                .withRel("achievementProgress")
                .expand(Map.of("gameSaveId", response.getGameSaveId()));
        response.add(collectionLink);
        return response;
    }

}
