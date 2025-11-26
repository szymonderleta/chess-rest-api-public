package pl.derleta.chess.controller.assembler;

import jakarta.annotation.Nonnull;
import org.springframework.hateoas.Link;
import org.springframework.hateoas.server.mvc.RepresentationModelAssemblerSupport;
import org.springframework.stereotype.Component;
import pl.derleta.chess.controller.SettingsController;
import pl.derleta.chess.domain.model.settings.Settings;
import pl.derleta.chess.domain.response.settings.SettingsResponse;
import pl.derleta.chess.mapper.settings.SettingsMapper;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;


/**
 * Assembler class for converting `Settings` domain objects into `SettingsResponse` representations.
 * This class is responsible for adding HATEOAS links to the responses.
 */
@Component
public final class SettingsAssembler extends RepresentationModelAssemblerSupport<Settings, SettingsResponse> {

    /**
     * Mapper used to convert `Settings` objects to `SettingsResponse` objects.
     */
    SettingsMapper mapper;

    /**
     * Constructs a `SettingsAssembler` with the specified `SettingsMapper`.
     *
     * @param mapper the mapper used to convert `Settings` objects to `SettingsResponse` objects
     */
    public SettingsAssembler(SettingsMapper mapper) {
        super(SettingsController.class, SettingsResponse.class);
        this.mapper = mapper;
    }

    /**
     * Converts a `Settings` domain object into a `SettingsResponse` representation.
     * This method uses the mapper to transform the domain object and then adds HATEOAS links to the response.
     *
     * @param domainObject the `Settings` object to convert (must not be null)
     * @return the `SettingsResponse` representation with HATEOAS links
     */
    @Override
    @Nonnull
    public SettingsResponse toModel(@Nonnull Settings domainObject) {
        SettingsResponse mappedResponse = mapper.toResponse(domainObject);
        return createModelWithLinks(mappedResponse);
    }

    /**
     * Adds HATEOAS links to a `SettingsResponse` object.
     *
     * @param response the `SettingsResponse` object to enhance with links
     * @return the `SettingsResponse` object with the added links
     */
    private SettingsResponse createModelWithLinks(SettingsResponse response) {
        Link selfLink = linkTo(SettingsController.class)
                .withSelfRel();
        response.add(selfLink);
        return response;
    }

}
