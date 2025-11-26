package pl.derleta.chess.mapper.token;

import jakarta.annotation.Nonnull;
import org.mapstruct.Mapper;
import org.mapstruct.Named;
import pl.derleta.chess.domain.response.token.TokenDataResponse;
import pl.derleta.chess.domain.token.TokenData;


/**
 * Mapper interface for converting between {@link TokenData} and {@link TokenDataResponse}.
 * MapStruct implements this interface to provide mapping functionality.
 * The component model is set to "spring" for integration with the Spring framework.
 */
@Mapper(componentModel = "spring")
public interface TokenDataMapper {

    /**
     * Maps a {@link TokenData} to a {@link TokenDataResponse}.
     *
     * @param model the {@link TokenData} to be mapped; must not be null
     * @return the mapped {@link TokenDataResponse}
     */
    @Nonnull
    @Named("toResponse")
    TokenDataResponse toResponse(@Nonnull TokenData model);

}
