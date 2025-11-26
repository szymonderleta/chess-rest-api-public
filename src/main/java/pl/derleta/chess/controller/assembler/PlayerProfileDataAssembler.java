package pl.derleta.chess.controller.assembler;

import jakarta.annotation.Nonnull;
import org.springframework.hateoas.Link;
import org.springframework.hateoas.server.mvc.RepresentationModelAssemblerSupport;
import org.springframework.stereotype.Component;
import pl.derleta.chess.controller.PlayerProfileDataController;
import pl.derleta.chess.domain.model.profile.PlayerProfileData;
import pl.derleta.chess.domain.response.profile.PlayerProfileDataResponse;
import pl.derleta.chess.mapper.profile.PlayerProfileDataMapper;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;


/**
 * Assembler class for converting `PlayerProfileData` domain objects into `PlayerProfileDataResponse` representations.
 * This class is responsible for adding HATEOAS links to the responses.
 */
@Component
public final class PlayerProfileDataAssembler extends RepresentationModelAssemblerSupport<PlayerProfileData, PlayerProfileDataResponse> {

    /**
     * Mapper used to convert `PlayerProfileData` objects to `PlayerProfileDataResponse` objects.
     */
    PlayerProfileDataMapper mapper;

    /**
     * Constructs a `PlayerProfileDataAssembler` with the specified `PlayerProfileDataMapper`.
     *
     * @param mapper the mapper used to convert `PlayerProfileData` objects to `PlayerProfileDataResponse` objects
     */
    public PlayerProfileDataAssembler(PlayerProfileDataMapper mapper) {
        super(PlayerProfileDataController.class, PlayerProfileDataResponse.class);
        this.mapper = mapper;
    }

    /**
     * Converts a `PlayerProfileData` domain object into a `PlayerProfileDataResponse` representation.
     * This method uses the mapper to transform the domain object and then adds HATEOAS links to the response.
     *
     * @param domainObject the `PlayerProfileData` object to convert (must not be null)
     * @return the `PlayerProfileDataResponse` representation with HATEOAS links
     */
    @Override
    @Nonnull
    public PlayerProfileDataResponse toModel(@Nonnull PlayerProfileData domainObject) {
        PlayerProfileDataResponse mappedResponse = mapper.toResponse(domainObject);
        return createModelWithLinks(mappedResponse);
    }

    /**
     * Adds HATEOAS links to a `PlayerProfileDataResponse` object.
     *
     * @param response the `PlayerProfileDataResponse` object to enhance with links
     * @return the `PlayerProfileDataResponse` object with the added links
     */
    private PlayerProfileDataResponse createModelWithLinks(PlayerProfileDataResponse response) {
        Link selfLink = linkTo(PlayerProfileDataController.class)
                .withSelfRel();
        response.add(selfLink);
        return response;
    }

}
