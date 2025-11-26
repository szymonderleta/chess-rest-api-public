package pl.derleta.chess.controller.assembler;

import jakarta.annotation.Nonnull;
import org.springframework.hateoas.Link;
import org.springframework.hateoas.server.mvc.RepresentationModelAssemblerSupport;
import org.springframework.stereotype.Component;
import pl.derleta.chess.controller.TokenController;
import pl.derleta.chess.domain.response.token.TokenDataResponse;
import pl.derleta.chess.domain.token.TokenData;
import pl.derleta.chess.mapper.token.TokenDataMapper;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;

/**
 * TokenModelAssembler is responsible for converting TokenData domain models
 * into their corresponding TokenDataResponse resource representations, using
 * the HATEOAS principles by appending hypermedia links.
 * <p>
 * This class extends RepresentationModelAssemblerSupport, associating the
 * TokenData domain model with the TokenDataResponse resource representation.
 * It ensures a consistent transformation between the internal data model and
 * the external API response format with integrated hypermedia support.
 * <p>
 * Responsibilities:
 * - Converts TokenData entities to TokenDataResponse models.
 * - Attaches a self-referential link to the resulting TokenDataResponse,
 * enabling API consumers to navigate to the corresponding resource endpoint.
 * <p>
 * Constructor:
 * The assembler is initialized by associating the TokenController with the
 * TokenDataResponse class for mapping domain models to their respective
 * resource representations.
 * <p>
 * Core Implementation:
 * - The {@code toModel(TokenData entity)} method:
 * - Transforms a TokenData entity into a TokenDataResponse object.
 * - Enhances the resource representation with a self-referential link
 * pointing to the API endpoint associated with the resource.
 * <p>
 * This class is registered as a Spring component, making it available for
 * dependency injection in other components and controllers across the application.
 */
@Component
public final class TokenAssembler extends RepresentationModelAssemblerSupport<TokenData, TokenDataResponse> {

    TokenDataMapper tokenDataMapper;

    public TokenAssembler(TokenDataMapper tokenDataMapper) {
        super(TokenController.class, TokenDataResponse.class);
        this.tokenDataMapper = tokenDataMapper;
    }

    /**
     * Converts a {@link TokenData} domain model into a {@link TokenDataResponse} resource representation.
     * The resulting resource includes hypermedia links for HATEOAS compliance.
     *
     * @param domainObject the TokenData domain object to be converted into a resource representation; must not be null
     * @return a TokenDataResponse object containing the converted data and associated hypermedia links
     */
    @Override
    @Nonnull
    public TokenDataResponse toModel(@Nonnull TokenData domainObject) {
        return createModelWithLinks(tokenDataMapper.toResponse(domainObject));
    }

    /**
     * Enhances the given TokenDataResponse object with hypermedia links based on HATEOAS principles,
     * including a self-referential link pointing to the corresponding API resource endpoint.
     *
     * @param response the TokenDataResponse object to which hypermedia links will be added must not be null
     * @return the updated TokenDataResponse object containing the added hypermedia links
     */
    private TokenDataResponse createModelWithLinks(TokenDataResponse response) {
        Link selfLink = linkTo(TokenController.class)
                .withSelfRel();
        response.add(selfLink);
        return response;
    }

}
