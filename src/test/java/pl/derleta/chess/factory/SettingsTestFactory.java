package pl.derleta.chess.factory;

import pl.derleta.chess.domain.entity.reference.DifficultyEntity;
import pl.derleta.chess.domain.entity.reference.ThemeEntity;
import pl.derleta.chess.domain.entity.settings.SettingsDisplayEntity;
import pl.derleta.chess.domain.entity.settings.SettingsGeneralEntity;
import pl.derleta.chess.domain.entity.settings.SettingsSoundEntity;
import pl.derleta.chess.domain.model.reference.Difficulty;
import pl.derleta.chess.domain.model.reference.Theme;
import pl.derleta.chess.domain.model.settings.Settings;
import pl.derleta.chess.domain.model.settings.SettingsDisplay;
import pl.derleta.chess.domain.model.settings.SettingsGeneral;
import pl.derleta.chess.domain.model.settings.SettingsSound;
import pl.derleta.chess.domain.request.settings.SettingsDisplayRequest;
import pl.derleta.chess.domain.request.settings.SettingsGeneralRequest;
import pl.derleta.chess.domain.request.settings.SettingsSoundRequest;

import java.util.UUID;

public class SettingsTestFactory {

    public static DifficultyEntity createDifficultyEntity() {
        DifficultyEntity entity = new DifficultyEntity();
        entity.setId(1);
        entity.setName("Easy");
        entity.setDescription("This is an easy difficulty level.");
        entity.setBestMoveRequests(5);
        entity.setStatsMultiplier(0.8f);
        return entity;
    }

    public static Difficulty createDifficulty() {
        return new Difficulty(
                1,
                "Easy",
                "This is an easy difficulty level.",
                5,
                0.8f
        );
    }

    public static ThemeEntity createThemeEntity() {
        ThemeEntity entity = new ThemeEntity();
        entity.setId(1);
        entity.setName("Classic");
        return entity;
    }

    public static Theme createTheme() {
        return new Theme(
                1,
                "Classic"
        );
    }

    public static SettingsSoundEntity createSettingsSoundEntity() {
        UUID id = java.util.UUID.randomUUID();
        SettingsSoundEntity entity = new SettingsSoundEntity();
        entity.setId(id);
        entity.setMuted(false);
        entity.setVolumeMaster(100);
        entity.setVolumeMusic(80);
        entity.setVolumeEffects(70);
        entity.setCreatedAt(new java.sql.Timestamp(System.currentTimeMillis()));
        entity.setUpdatedAt(new java.sql.Timestamp(System.currentTimeMillis()));
        return entity;
    }

    public static SettingsSoundRequest createSettingsSoundRequest() {
        return SettingsSoundRequest.builder()
                .muted(true)
                .volumeMaster(90)
                .volumeMusic(80)
                .volumeEffects(70)
                .build();
    }

    public static SettingsDisplayEntity createSettingsDisplayEntity() {
        UUID id = java.util.UUID.randomUUID();
        SettingsDisplayEntity entity = new SettingsDisplayEntity();
        entity.setId(id);
        entity.setAutoChange(true);
        entity.setTheme(createThemeEntity());
        entity.setCreatedAt(new java.sql.Timestamp(System.currentTimeMillis()));
        entity.setUpdatedAt(new java.sql.Timestamp(System.currentTimeMillis()));
        return entity;
    }

    public static SettingsDisplayRequest createSettingsDisplayRequest() {
        return SettingsDisplayRequest.builder()
                .autoChange(true)
                .theme(createTheme())
                .build();
    }

    public static SettingsGeneralEntity createSettingsGeneralEntity() {
        UUID id = java.util.UUID.randomUUID();
        SettingsGeneralEntity entity = new SettingsGeneralEntity();
        entity.setId(id);
        entity.setAutoPromotionQueen(false);
        entity.setDifficulty(createDifficultyEntity());
        entity.setBonusContent(true);
        entity.setCreatedAt(new java.sql.Timestamp(System.currentTimeMillis()));
        entity.setUpdatedAt(new java.sql.Timestamp(System.currentTimeMillis()));
        return entity;
    }

    public static SettingsGeneralRequest createSettingsGeneralRequest() {
        return SettingsGeneralRequest.builder()
                .autoPromotionQueen(false)
                .difficulty(createDifficulty())
                .bonusContent(true)
                .build();
    }


    public static SettingsGeneral createSettingsGeneral(UUID id) {
        return new SettingsGeneral(
                id,
                false,
                createDifficulty(),
                true,
                new java.sql.Timestamp(System.currentTimeMillis()),
                new java.sql.Timestamp(System.currentTimeMillis())
        );
    }

    private static SettingsDisplay createSettingsDisplay(UUID id) {
        return new SettingsDisplay(
                id,
                true,
                createTheme(),
                new java.sql.Timestamp(System.currentTimeMillis()),
                new java.sql.Timestamp(System.currentTimeMillis())
        );
    }

    private static SettingsSound createSettingsSound(UUID id) {
        return new SettingsSound(
                id,
                false,
                100,
                80,
                70,
                new java.sql.Timestamp(System.currentTimeMillis()),
                new java.sql.Timestamp(System.currentTimeMillis())
        );
    }

    public static Settings createSettings() {
        UUID id = UUID.randomUUID();
        return new Settings(
                id,
                createSettingsGeneral(id),
                createSettingsDisplay(id),
                createSettingsSound(id)
        );
    }

}
