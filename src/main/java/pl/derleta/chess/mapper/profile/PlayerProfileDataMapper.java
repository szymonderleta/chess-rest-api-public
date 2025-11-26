package pl.derleta.chess.mapper.profile;

import jakarta.annotation.Nonnull;
import org.mapstruct.Mapper;
import org.mapstruct.Named;
import pl.derleta.chess.domain.model.profile.PlayerProfileData;
import pl.derleta.chess.domain.response.profile.PlayerProfileDataResponse;
import pl.derleta.chess.mapper.game.save.*;
import pl.derleta.chess.mapper.view.VAchievementProgressMapper;
import pl.derleta.chess.mapper.view.VPlayerAwardTrophyStatMapper;


/**
 * Mapper interface for converting between {@link PlayerProfileData} and {@link PlayerProfileDataResponse}.
 * MapStruct implements this interface to provide mapping functionality.
 * The component model is set to "spring" for integration with the Spring framework.
 * The following mappers are used to help with mapping related fields:
 * - {@link GameSavePlayerMapper}
 * - {@link VAchievementProgressMapper}
 * - {@link GameSaveRankingGlobalMapper}
 * - {@link GameSaveRankingSeasonMapper}
 * - {@link VPlayerAwardTrophyStatMapper}
 * - {@link GameSaveTrophyMapper}
 * - {@link GameSaveAwardMapper}
 */
@Mapper(componentModel = "spring",
        uses = {GameSavePlayerMapper.class, VAchievementProgressMapper.class,
                GameSaveRankingGlobalMapper.class, GameSaveRankingSeasonMapper.class,
                VPlayerAwardTrophyStatMapper.class, GameSaveTrophyMapper.class,
                GameSaveAwardMapper.class})
public interface PlayerProfileDataMapper {

    /**
     * Maps a {@link PlayerProfileData} to a {@link PlayerProfileDataResponse}.
     *
     * @param model the {@link PlayerProfileData} to be mapped; must not be null
     * @return the mapped {@link PlayerProfileDataResponse}
     */
    @Nonnull
    @Named("toResponse")
    PlayerProfileDataResponse toResponse(@Nonnull PlayerProfileData model);

}
