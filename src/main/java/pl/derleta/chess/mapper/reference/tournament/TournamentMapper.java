package pl.derleta.chess.mapper.reference.tournament;

import org.mapstruct.Mapper;
import org.mapstruct.Named;
import org.springframework.lang.NonNull;
import pl.derleta.chess.domain.entity.reference.tournament.TournamentEntity;
import pl.derleta.chess.domain.model.reference.tournament.Tournament;


/**
 * Mapper interface for converting between {@link TournamentEntity} and {@link Tournament}.
 * MapStruct implements this interface to provide mapping functionality.
 * The component model is set to "spring" for integration with the Spring framework.
 * It uses {@link TournamentTypeMapper} and {@link TournamentGroupMapper} for nested mappings.
 */
@Mapper(componentModel = "spring",
        uses = {TournamentTypeMapper.class, TournamentGroupMapper.class})
public interface TournamentMapper {

    /**
     * Maps a {@link TournamentEntity} to a {@link Tournament}.
     *
     * @param entity the {@link TournamentEntity} to be mapped; must not be null
     * @return the mapped {@link Tournament}
     */
    @NonNull
    @Named("toModel")
    Tournament toModel(@NonNull TournamentEntity entity);

    /**
     * Maps a {@link Tournament} to a {@link TournamentEntity}.
     *
     * @param model the {@link Tournament} to be mapped; must not be null
     * @return the mapped {@link TournamentEntity}
     */
    @NonNull
    @Named("toEntity")
    TournamentEntity toEntity(@NonNull Tournament model);

}
