package pl.derleta.chess.mapper.reference;

import jakarta.annotation.Nonnull;
import org.mapstruct.Mapper;
import org.mapstruct.Named;
import pl.derleta.chess.domain.entity.reference.RankingEntity;
import pl.derleta.chess.domain.model.reference.Ranking;

/**
 * Mapper interface for converting between {@link RankingEntity} and {@link Ranking}.
 * MapStruct implements this interface to provide mapping functionality.
 * The component model is set to "spring" for integration with the Spring framework.
 */
@Mapper(componentModel = "spring")
public interface RankingMapper {

    /**
     * Maps a {@link RankingEntity} to a {@link Ranking}.
     *
     * @param entity the {@link RankingEntity} to be mapped; must not be null
     * @return the mapped {@link Ranking}
     */
    @Nonnull
    @Named("toModel")
    Ranking toModel(@Nonnull RankingEntity entity);

}
