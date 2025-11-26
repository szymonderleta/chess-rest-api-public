package pl.derleta.chess.controller.assembler;

import jakarta.annotation.Nonnull;
import org.springframework.hateoas.Link;
import org.springframework.hateoas.server.mvc.RepresentationModelAssemblerSupport;
import org.springframework.stereotype.Component;
import pl.derleta.chess.controller.GameSaveController;
import pl.derleta.chess.domain.model.game.save.GameSave;
import pl.derleta.chess.domain.response.game.save.GameSaveResponse;
import pl.derleta.chess.exceptions.MapperNullResponseException;
import pl.derleta.chess.exceptions.NullDomainObjectException;
import pl.derleta.chess.mapper.game.save.GameSaveMapper;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;


/**
 * The GameSaveAssembler is a component responsible for converting {@link GameSave} domain objects
 * into HATEOAS-compliant {@link GameSaveResponse} resource representations. It extends the
 * {@link RepresentationModelAssemblerSupport} provided by Spring HATEOAS.
 * <p>
 * This assembler uses a {@link GameSaveMapper} to perform the mapping between the domain model and
 * response model, ensuring that all necessary transformations and validations are performed.
 * Additionally, it enhances the response model with hypermedia links for HATEOAS compliance.
 */
@Component
public final class GameSaveAssembler extends RepresentationModelAssemblerSupport<GameSave, GameSaveResponse> {

    GameSaveMapper gameSaveMapper;

    public GameSaveAssembler(GameSaveMapper gameSaveMapper) {
        super(GameSaveController.class, GameSaveResponse.class);
        this.gameSaveMapper = gameSaveMapper;
    }

    /**
     * Converts a {@link GameSave} domain object into a {@link GameSaveResponse} resource representation.
     * The resulting resource includes hypermedia links for HATEOAS compliance.
     *
     * @param domainObject the GameSave domain object to be converted into a resource representation; must not be null
     * @return a GameSaveResponse object containing the converted data and associated hypermedia links
     * @throws NullDomainObjectException   if the provided domain object is null
     * @throws MapperNullResponseException if the mapper returns a null response
     */
    @Override
    @Nonnull
    public GameSaveResponse toModel(@Nonnull GameSave domainObject) {
        GameSaveResponse mappedResponse = gameSaveMapper.toResponse(domainObject);
        return createModelWithLinks(mappedResponse);
    }

    /**
     * Enhances the provided GameSaveResponse object with hypermedia links,
     * including a self-referential link to its corresponding resource endpoint.
     *
     * @param response the GameSaveResponse object to which hypermedia links are to be added
     * @return the updated GameSaveResponse object containing the added hypermedia links
     */
    private GameSaveResponse createModelWithLinks(GameSaveResponse response) {
        Link selfLink = linkTo(GameSaveController.class)
                .slash(response.getId())
                .withSelfRel();
        response.add(selfLink);
        return response;
    }

}
