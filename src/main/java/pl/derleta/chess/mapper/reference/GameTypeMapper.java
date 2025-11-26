package pl.derleta.chess.mapper.reference;

import jakarta.annotation.Nonnull;
import org.mapstruct.Mapper;
import org.mapstruct.Named;
import org.springframework.lang.NonNull;
import pl.derleta.chess.domain.entity.reference.GameTypeEntity;
import pl.derleta.chess.domain.model.reference.GameType;


/**
 * Mapper interface for converting between {@link GameTypeEntity} and {@link GameType}.
 * MapStruct implements this interface to provide mapping functionality.
 * The component model is set to "spring" for integration with the Spring framework.
 * The {@link BoardThemeMapper} is used for mapping related entities.
 */
@Mapper(componentModel = "spring", uses = {BoardThemeMapper.class})
public interface GameTypeMapper {

    /**
     * Maps a {@link GameTypeEntity} to a {@link GameType}.
     *
     * @param entity the {@link GameTypeEntity} to be mapped; must not be null
     * @return the mapped {@link GameType}
     */
    @Nonnull
    @Named("toModel")
    GameType toModel(@Nonnull GameTypeEntity entity);

    /**
     * Maps a {@link GameType} to a {@link GameTypeEntity}.
     *
     * @param model the {@link GameType} to be mapped; must not be null
     * @return the mapped {@link GameTypeEntity}
     */
    @NonNull
    @Named("toEntity")
    GameTypeEntity toEntity(@NonNull GameType model);

}
