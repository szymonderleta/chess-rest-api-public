package pl.derleta.chess.domain.types;

import lombok.Getter;
import lombok.ToString;


/**
 * Enum representing response types for various token-related operations.
 */
@Getter
@ToString
public enum ResponseErrorType {

    GAME_SAVE_DOESNT_EXIST(101, AppCode.CHESS_REST_API, "Game Save doesn't exist."),
    GAME_SAVE_ACHIEVEMENT_GROUP_DOESNT_EXIST(102, AppCode.CHESS_REST_API, "Achievement Group for target GameSave doesn't exist."),
    GAME_SAVE_AWARD_GROUP_DOESNT_EXIST(103, AppCode.CHESS_REST_API, "Award Group for target GameSave and Season doesn't exist."),
    GAME_SAVE_RANKING_HISTORY_DOESNT_EXIST(104, AppCode.CHESS_REST_API, "Ranking History for target GameSave and Player doesn't exist."),
    GAME_SAVE_RANKING_GLOBAL_DOESNT_EXIST(105, AppCode.CHESS_REST_API, "Ranking Global for target GameSave doesn't exist."),
    GAME_SAVE_RANKING_SEASON_DOESNT_EXIST(106, AppCode.CHESS_REST_API, "Season ranking for target GameSave doesn't exist."),
    GAME_SAVE_TROPHY_GROUP_DOESNT_EXIST(107, AppCode.CHESS_REST_API, "Trophies for target GameSave doesn't exist."),
    GAME_SAVE_HISTORY_SEASON_DOESNT_EXIST(108, AppCode.CHESS_REST_API, "History Seasons for target GameSave and user doesn't exist."),
    GAME_HISTORY_DOESNT_EXIST(109, AppCode.CHESS_REST_API, "There is no games for this game save and player."),
    PLAYER_PROFILE_DATA_DOESNT_EXIST(110, AppCode.CHESS_REST_API, "Player profile data for this game save and player doesn't exist."),
    SETTING_KEYPASS_LIST_DOESNT_EXIST(111, AppCode.CHESS_REST_API, "Setting keypass list this game save doesn't exist."),
    SETTINGS_DOESNT_EXIST(112, AppCode.CHESS_REST_API, "Settings for this game save doesn't exist."),
    GAME_BY_DATE_RANGE_DOESNT_EXIST(113, AppCode.CHESS_REST_API, "Games for target player, game save and date range doesn't exist."),
    SEASON_TOURNAMENTS_DOESNT_EXIST(114, AppCode.CHESS_REST_API, "Tournaments for target season doesn't exist."),
    SEASON_TOURNAMENT_PHASES_DOESNT_EXIST(115, AppCode.CHESS_REST_API, "Phases for target tournament doesn't exist."),
    SEASON_PHASE_GROUPS_DOESNT_EXIST(116, AppCode.CHESS_REST_API, "Groups for target phase doesn't exist."),
    SEASON_GROUP_PLAYERS_DOESNT_EXIST(117, AppCode.CHESS_REST_API, "Players for target group doesn't exist."),
    GAME_SAVE_CREATING_ERROR(118, AppCode.CHESS_REST_API, "Cannot create new Game Save for that request.");

    private final int code;
    private final AppCode appCode;
    private final String info;

    ResponseErrorType(int code
            , AppCode appCode, String info) {
        this.code = code;
        this.appCode = appCode;
        this.info = info;
    }

    public String getErrorCode() {
        return String.format("%s.%03d", appCode.name(), code);
    }
}
