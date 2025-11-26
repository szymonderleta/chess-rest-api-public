package pl.derleta.chess.factory;

import pl.derleta.chess.domain.entity.reference.nationality.NationalityEntity;
import pl.derleta.chess.domain.entity.reference.nationality.RegionEntity;
import pl.derleta.chess.domain.entity.view.VNationalityCountEntity;
import pl.derleta.chess.domain.model.reference.nationality.Nationality;
import pl.derleta.chess.domain.model.reference.nationality.Region;

import java.util.UUID;

public class NationalityTestFactory {

    public static NationalityEntity createNationalityEntity() {
        NationalityEntity entity = new NationalityEntity();
        entity.setId(1);
        entity.setName("Test Nationality");
        entity.setCode("TNT");
        entity.setRegion(createRegionEntity());
        return entity;
    }

    public static RegionEntity createRegionEntity() {
        RegionEntity entity = new RegionEntity();
        entity.setId(1);
        entity.setName("Test Region");
        return entity;
    }

    public static Nationality createNationality() {
        Region region = createRegion();
        return new Nationality(
                1,
                "Test Nationality",
                "TNT",
                region
        );
    }

    public static Region createRegion() {
        return new Region(1, "Test Region");
    }

    public static Region createRegion(int id) {
        return new Region(id, "Test Region");
    }

    public static VNationalityCountEntity createVNationalityCountEntity() {
        NationalityEntity entity = createNationalityEntity();
        VNationalityCountEntity vEntity = new VNationalityCountEntity();
        vEntity.setNationalityId(entity.getId());
        vEntity.setGameSaveId(UUID.randomUUID());
        vEntity.setNationality(entity);
        vEntity.setCounts(200L);
        return vEntity;
    }

    public static Nationality createNationalityWithRegionId(Integer regionId) {
        Region region = createRegion(regionId);
        return new Nationality(
                1,
                "Test Nationality",
                "TNT",
                region
        );
    }
}
