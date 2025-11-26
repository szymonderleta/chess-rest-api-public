package pl.derleta.chess.factory;

import pl.derleta.chess.domain.entity.reference.tournament.PhaseTypeEntity;
import pl.derleta.chess.domain.entity.reference.tournament.TournamentEntity;
import pl.derleta.chess.domain.entity.reference.tournament.TournamentGroupEntity;
import pl.derleta.chess.domain.entity.reference.tournament.TournamentTypeEntity;
import pl.derleta.chess.domain.model.reference.tournament.Tournament;
import pl.derleta.chess.domain.model.reference.tournament.TournamentGroup;
import pl.derleta.chess.domain.model.reference.tournament.TournamentType;

import java.util.List;

public class TournamentTestFactory {

    public static TournamentGroupEntity createTournamentGroupEntity() {
        TournamentGroupEntity entity = new TournamentGroupEntity();
        entity.setId(2);
        entity.setName("Championship");
        return entity;
    }

    public static TournamentTypeEntity createTournamentTypeEntity() {
        TournamentTypeEntity entity = new TournamentTypeEntity();
        entity.setId(2);
        entity.setName("Knock-Out System");
        return entity;
    }

    public static TournamentEntity createTournamentEntity() {
        TournamentEntity entity = new TournamentEntity();
        entity.setId(1);
        entity.setName("World Chess Championship");
        entity.setDescription("The World Chess Championship is the most prestigious chess tournament in the world.");
        entity.setGroup(createTournamentGroupEntity());
        entity.setType(createTournamentTypeEntity());
        entity.setIntervalYears(2);
        entity.setFirstSeason(2023);
        return entity;
    }

    public static TournamentGroup createTournamentGroup() {
        return new TournamentGroup(
                2,
                "Championship"
        );
    }

    public static TournamentType createTournamentType() {
        return new TournamentType(
                2,
                "Knock-Out System"
        );
    }

    public static Tournament createTournament() {
        return new Tournament(
                1,
                "World Chess Championship",
                "The World Chess Championship is the most prestigious chess tournament in the world.",
                createTournamentType(),
                createTournamentGroup(),
                2,
                2023
        );
    }

    public static Tournament createTournament(Integer id) {
        return new Tournament(
                id,
                "World Chess Championship",
                "The World Chess Championship is the most prestigious chess tournament in the world.",
                createTournamentType(),
                createTournamentGroup(),
                2,
                2023
        );
    }

    public static Tournament createTournamentWithId999() {
        return new Tournament(
                999,
                "World Chess Championship",
                "The World Chess Championship is the most prestigious chess tournament in the world.",
                createTournamentType(),
                createTournamentGroup(),
                2,
                2023
        );
    }

    public static Tournament createLeague() {
        return new Tournament(
                1,
                "League",
                "The League for tests only.",
                createTournamentType(),
                createTournamentGroup(),
                1,
                2023
        );
    }

    public static Tournament createDerby() {
        return new Tournament(
                2,
                "Derby",
                "Derby for tests only.",
                createTournamentType(),
                createTournamentGroup(),
                1,
                2023
        );
    }

    public static PhaseTypeEntity createPhaseTypeEntity() {
        PhaseTypeEntity entity = new PhaseTypeEntity();
        entity.setId(1);
        entity.setName("Group Stages Phase");
        entity.setDescription("The initial phase where players compete in groups.");
        return entity;
    }

    public static List<Tournament> createTournaments() {
        return List.of(
                new Tournament(1, "League", "League with divisions", createTournamentType(1), createTournamentGroup(1), 1, 2023),
                new Tournament(2, "Derby", "Derby from league standings", createTournamentType(2), createTournamentGroup(2), 1, 2023),
                new Tournament(3, "World Cup", "World Championships, every second - even year ", createTournamentType(3), createTournamentGroup(3), 2, 2023),
                new Tournament(4, "Continental Cup", "Continental Championships for each continent, every second - odd year ", createTournamentType(3), createTournamentGroup(3), 2, 2024),
                new Tournament(5, "Swiss National", "National Swiss tournament", createTournamentType(1), createTournamentGroup(5), 1, 2023),
                new Tournament(6, "Swiss Continental", "Continental Swiss tournament, plays top national players", createTournamentType(1), createTournamentGroup(5), 1, 2023),
                new Tournament(7, "Swiss World", "World Swiss tournaments, plays top continental players", createTournamentType(1), createTournamentGroup(5), 1, 2023),
                new Tournament(8, "Swiss Random", "Random Swiss tournaments, each plays in random group", createTournamentType(1), createTournamentGroup(5), 1, 2023),
                new Tournament(9, "Cup of Nations", "Tournament with 3 group phases and final knock out system", createTournamentType(3), createTournamentGroup(4), 1, 2023),
                new Tournament(10, "Winning Challenge", "Knock out tournament", createTournamentType(2), createTournamentGroup(6), 2, 2023),
                new Tournament(11, "Fourth Challenge", "Groups of 4, which only winner goes to next Tournament with 3 group phases and final knock out system", createTournamentType(1), createTournamentGroup(6), 2, 2024),
                new Tournament(12, "MASTERS", "Tournament of masters, each winner from League, Derby, Championship, Challenge, Cup and Swiss World will be play each other, if less than 4 players is in group then silver medalist should join, if still then bronze.", createTournamentType(1), createTournamentGroup(7), 1, 2023)
        );
    }

    public static TournamentGroup createTournamentGroup(int id) {
        switch (id) {
            case 1 -> new TournamentGroup(1, "League");
            case 2 -> new TournamentGroup(2, "Derby");
            case 3 -> new TournamentGroup(3, "Championship");
            case 4 -> new TournamentGroup(4, "Cup");
            case 5 -> new TournamentGroup(5, "Swiss");
            case 6 -> new TournamentGroup(6, "Challenge");
            case 7 -> new TournamentGroup(7, "Special");
        }
        return null;
    }

    public static TournamentType createTournamentType(int id) {
        switch (id) {
            case 1 -> new TournamentType(1, "Groups");
            case 2 -> new TournamentType(2, "Knock-Out System");
            case 3 -> new TournamentType(3, "Mixed");
            case 4 -> new TournamentType(4, "Special");
        }
        return null;
    }

}