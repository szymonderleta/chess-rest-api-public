package pl.derleta.chess.controller.assembler;

import jakarta.annotation.Nonnull;
import org.springframework.hateoas.Link;
import org.springframework.hateoas.server.mvc.RepresentationModelAssemblerSupport;
import org.springframework.stereotype.Component;
import pl.derleta.chess.controller.GameSaveAwardController;
import pl.derleta.chess.domain.model.game.save.GameSaveAward;
import pl.derleta.chess.domain.response.game.save.GameSaveAwardResponse;
import pl.derleta.chess.exceptions.MapperNullResponseException;
import pl.derleta.chess.exceptions.NullDomainObjectException;
import pl.derleta.chess.mapper.game.save.GameSaveAwardMapper;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;


/**
 * The {@code GameSaveAwardAssembler} class is responsible for converting the {@code GameSaveAward}
 * domain model into a resource representation ({@code GameSaveAwardResponse}) while adhering to
 * HATEOAS principles. It serves as a bridge between the domain layer and the representation layer.
 * <p>
 * This class extends {@link RepresentationModelAssemblerSupport}, which provides
 * default implementations for assembling resource models with hypermedia links.
 * <p>
 * Key responsibilities:
 * - Transforming {@code GameSaveAward} instances into their corresponding
 * {@code GameSaveAwardResponse} representations.
 * - Adding hypermedia links to enhance the resource representation and enable easy API navigation.
 * - Ensuring that null domain objects and invalid mappings are appropriately handled.
 * <p>
 * Dependencies:
 * - A {@link GameSaveAwardMapper} instance for mapping domain models to response representations.
 * <p>
 * Thread Safety:
 * This class is thread-safe for use in a Spring-managed environment due to its stateless
 * nature and usage of dependency injection.
 * <p>
 * Exceptional Scenarios:
 * - Throws {@link NullDomainObjectException} when the provided domain object is null.
 * - Throws {@link MapperNullResponseException} if a null response is produced during
 * the mapping operation.
 * <p>
 * Example hypermedia link:
 * - A link to the collection of {@code GameSaveAwards} is added under the rel "gameSaveAwards".
 * <p>
 * For further customization, this class allows overriding the provided model assembly methods.
 */
@Component
public final class GameSaveAwardAssembler extends RepresentationModelAssemblerSupport<GameSaveAward, GameSaveAwardResponse> {

    GameSaveAwardMapper mapper;


    public GameSaveAwardAssembler(GameSaveAwardMapper mapper) {
        super(GameSaveAwardController.class, GameSaveAwardResponse.class);
        this.mapper = mapper;
    }

    /**
     * Converts a {@code GameSaveAward} domain model into its corresponding
     * {@code GameSaveAwardResponse} resource representation and enhances it
     * with hypermedia links for HATEOAS compliance.
     *
     * @param domainObject the {@code GameSaveAward} domain object to be converted
     *                     into a resource representation; must not be null
     * @return a {@code GameSaveAwardResponse} object containing the converted data
     * and associated hypermedia links
     * @throws NullDomainObjectException   if the provided {@code GameSaveAward} domain object is null
     * @throws MapperNullResponseException if the mapping operation produces a null response
     */
    @Override
    @Nonnull
    public GameSaveAwardResponse toModel(@Nonnull GameSaveAward domainObject) {
        GameSaveAwardResponse mappedResponse = mapper.toResponse(domainObject);
        return createModelWithLinks(mappedResponse);
    }

    /**
     * Enhances the given GameSaveAwardResponse object with hypermedia links based on HATEOAS principles.
     * Adds a link to the gameSaveAwards resource collection.
     *
     * @param response the GameSaveAwardResponse object to which hypermedia links will be added must not be null
     * @return the updated GameSaveAwardResponse object containing the added hypermedia links
     */
    private GameSaveAwardResponse createModelWithLinks(GameSaveAwardResponse response) {
        Link collectionLink = linkTo(GameSaveAwardController.class)
                .withRel("gameSaveAwards");
        response.add(collectionLink);
        return response;
    }

}
