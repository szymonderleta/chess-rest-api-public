package pl.derleta.chess.controller.assembler;

import jakarta.annotation.Nonnull;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.Link;
import org.springframework.hateoas.server.mvc.RepresentationModelAssemblerSupport;
import org.springframework.stereotype.Component;
import pl.derleta.chess.controller.SettingsKeypassController;
import pl.derleta.chess.domain.model.settings.SettingsKeypass;
import pl.derleta.chess.domain.response.settings.SettingsKeypassResponse;
import pl.derleta.chess.mapper.settings.SettingsKeypassMapper;

import java.util.List;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;


/**
 * Assembler class for converting `SettingsKeypass` domain objects into `SettingsKeypassResponse` representations.
 * This class is responsible for adding HATEOAS links to the responses.
 */
@Component
public final class SettingsKeypassAssembler extends RepresentationModelAssemblerSupport<SettingsKeypass, SettingsKeypassResponse> {

    /**
     * Mapper used to convert `SettingsKeypass` objects to `SettingsKeypassResponse` objects.
     */
    SettingsKeypassMapper mapper;

    /**
     * Constructs a `SettingsKeypassAssembler` with the specified `SettingsKeypassMapper`.
     *
     * @param mapper the mapper used to convert `SettingsKeypass` objects to `SettingsKeypassResponse` objects
     */
    public SettingsKeypassAssembler(SettingsKeypassMapper mapper) {
        super(SettingsKeypassController.class, SettingsKeypassResponse.class);
        this.mapper = mapper;
    }

    /**
     * Converts a `SettingsKeypass` domain object into a `SettingsKeypassResponse` representation.
     * This method uses the mapper to transform the domain object and then adds HATEOAS links to the response.
     *
     * @param domainObject the `SettingsKeypass` object to convert (must not be null)
     * @return the `SettingsKeypassResponse` representation with HATEOAS links
     */
    @Override
    @Nonnull
    public SettingsKeypassResponse toModel(@Nonnull SettingsKeypass domainObject) {
        SettingsKeypassResponse mappedResponse = mapper.toResponse(domainObject);
        return createModelWithLinks(mappedResponse);
    }

    /**
     * Adds HATEOAS links to a `SettingsKeypassResponse` object.
     *
     * @param response the `SettingsKeypassResponse` object to enhance with links
     * @return the `SettingsKeypassResponse` object with the added links
     */
    private SettingsKeypassResponse createModelWithLinks(SettingsKeypassResponse response) {
        Link selfLink = linkTo(SettingsKeypassController.class)
                .withSelfRel();
        response.add(selfLink);
        return response;
    }

    /**
     * Converts a list of `SettingsKeypass` domain objects into a `CollectionModel` of `SettingsKeypassResponse` representations.
     * This method maps each domain object to its response representation and wraps them in a collection.
     *
     * @param domainObjects the list of `SettingsKeypass` objects to convert
     * @return a `CollectionModel` containing the `SettingsKeypassResponse` representations
     */
    public CollectionModel<SettingsKeypassResponse> toModel(List<SettingsKeypass> domainObjects) {
        List<SettingsKeypassResponse> responses = domainObjects.stream()
                .map(this::toModel)
                .toList();
        return CollectionModel.of(responses);
    }

}
