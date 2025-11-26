package pl.derleta.chess.mapper.temp;

import jakarta.annotation.Nonnull;
import org.mapstruct.Mapper;
import org.mapstruct.Named;
import pl.derleta.chess.domain.entity.temp.TempCalendarEventEntity;
import pl.derleta.chess.domain.model.temp.TempCalendarEvent;


/**
 * Mapper interface for converting between {@link TempCalendarEventEntity} and {@link TempCalendarEvent}.
 * MapStruct implements this interface to provide mapping functionality.
 * The component model is set to "spring" for integration with the Spring framework.
 */
@Mapper(componentModel = "spring")
public interface TempCalendarEventMapper {

    /**
     * Maps a {@link TempCalendarEventEntity} to a {@link TempCalendarEvent}.
     *
     * @param entity the {@link TempCalendarEventEntity} to be mapped; must not be null
     * @return the mapped {@link TempCalendarEvent}
     */
    @Nonnull
    @Named("toModel")
    TempCalendarEvent toModel(@Nonnull TempCalendarEventEntity entity);

}
