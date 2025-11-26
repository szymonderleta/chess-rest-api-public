package pl.derleta.chess.service.game.save;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.entity.game.save.GameSavePlayerEntity;
import pl.derleta.chess.domain.entity.reference.GenderEntity;
import pl.derleta.chess.domain.entity.reference.nationality.NationalityEntity;
import pl.derleta.chess.domain.entity.reference.player.PlayerCpuEntity;
import pl.derleta.chess.domain.entity.temp.TempPlayerEntity;
import pl.derleta.chess.domain.model.game.save.GameSavePlayer;
import pl.derleta.chess.domain.request.game.save.UserDataRequest;
import pl.derleta.chess.mapper.game.save.GameSavePlayerMapper;
import pl.derleta.chess.mapper.reference.GenderMapper;
import pl.derleta.chess.mapper.reference.nationality.NationalityMapper;
import pl.derleta.chess.repository.game.save.GameSavePlayerRepository;
import pl.derleta.chess.repository.reference.PlayerCpuRepository;
import pl.derleta.chess.repository.temp.TempPlayerRepository;
import pl.derleta.chess.util.AgeUtils;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import static pl.derleta.chess.util.UuidUtils.generateUniqueUuids;


/**
 * Service implementation for updating and creating game save players.
 * This class provides methods to create human and CPU players for a specific game save.
 */
@Service
@RequiredArgsConstructor
public class GameSavePlayerUpdaterImpl implements GameSavePlayerUpdater {

    /**
     * Repository for managing `GameSavePlayerEntity` instances.
     */
    @NonNull
    private final GameSavePlayerRepository repository;

    /**
     * Repository for accessing CPU player data.
     */
    @NonNull
    private final PlayerCpuRepository playerCpuRepository;

    /**
     * Repository for accessing temporary player data.
     */
    @NonNull
    private final TempPlayerRepository tempPlayerRepository;

    /**
     * Mapper for converting gender data between models and entities.
     */
    @NonNull
    private final GenderMapper genderMapper;

    /**
     * Mapper for converting nationality data between models and entities.
     */
    @NonNull
    private final NationalityMapper nationalityMapper;

    /**
     * Mapper for converting game save player data between models and entities.
     */
    @NonNull
    private final GameSavePlayerMapper mapper;

    /**
     * Creates game save players (human and CPU) for a specific game save.
     *
     * @param gameSaveId       the unique identifier of the game save
     * @param request          the user data request containing player details
     * @param gameSavePlayerId the unique identifier for the game save player
     * @return a list of created `GameSavePlayer` models
     */
    @Override
    @Transactional
    public List<GameSavePlayer> create(final UUID gameSaveId, final UserDataRequest request, final UUID gameSavePlayerId) {
        var playersCpu = playerCpuRepository.findAll(Sort.by("id"));
        var tempPlayers = tempPlayerRepository.findAll(Sort.by("id"));
        if (playersCpu.isEmpty() || tempPlayers.isEmpty()) return List.of();
        boolean humanPlayer = createGameSaveHumanPlayer(gameSaveId, request, gameSavePlayerId);
        if (!humanPlayer) return List.of();
        return createGameSaveCpuPlayers(gameSaveId, tempPlayers, playersCpu, gameSavePlayerId);
    }

    /**
     * Creates a human player for the game save.
     *
     * @param gameSaveId       the unique identifier of the game save
     * @param request          the user data request containing player details
     * @param gameSavePlayerId the unique identifier for the game save player
     * @return true if the human player was successfully created, false otherwise
     */
    private boolean createGameSaveHumanPlayer(final UUID gameSaveId, final UserDataRequest request, final UUID gameSavePlayerId) {
        GameSavePlayerEntity playerEntity = createGameSaveHumanPlayerEntity(gameSaveId, request, gameSavePlayerId);
        var result = repository.save(playerEntity);
        return result.getId() != null;
    }

    /**
     * Creates a `GameSavePlayerEntity` for a human player.
     *
     * @param gameSaveId       the unique identifier of the game save
     * @param request          the user data request containing player details
     * @param gameSavePlayerId the unique identifier for the game save player
     * @return the created `GameSavePlayerEntity`
     */
    private GameSavePlayerEntity createGameSaveHumanPlayerEntity(final UUID gameSaveId, final UserDataRequest request, final UUID gameSavePlayerId) {
        Timestamp now = new Timestamp(System.currentTimeMillis());
        GenderEntity genderEntity = genderMapper.toEntity(request.getGender());
        NationalityEntity nationalityEntity = nationalityMapper.toEntity(request.getNationality());
        int age = AgeUtils.calculateAge(request.getBirthDate());

        GameSavePlayerEntity player = new GameSavePlayerEntity();
        player.setId(gameSavePlayerId);
        player.setGameSaveId(gameSaveId);
        player.setPlayerId(request.getId());
        player.setFirstName(request.getFirstName());
        player.setLastName(request.getLastName());
        player.setNickName(request.getLogin());
        player.setGender(genderEntity);
        player.setNationality(nationalityEntity);
        player.setBirthDate(request.getBirthDate());
        player.setGameAge(age);
        player.setIsHuman(true);
        player.setCreatedAt(now);
        player.setUpdatedAt(now);

        return player;
    }

    /**
     * Creates CPU players for the game save.
     *
     * @param gameSaveId       the unique identifier of the game save
     * @param tempPlayers      the list of temporary player entities
     * @param cpuPlayers       the list of CPU player entities
     * @param gameSavePlayerId the unique identifier for the game save player
     * @return a list of created `GameSavePlayer` models
     */
    private List<GameSavePlayer> createGameSaveCpuPlayers(final UUID gameSaveId, final List<TempPlayerEntity> tempPlayers,
                                                          final List<PlayerCpuEntity> cpuPlayers, final UUID gameSavePlayerId) {
        Map<Long, PlayerCpuEntity> cpuMap = cpuPlayers.stream()
                .collect(Collectors.toMap(PlayerCpuEntity::getId, cpu -> cpu));
        List<UUID> uuids = generateUniqueUuids(tempPlayers.size(), gameSavePlayerId);
        List<GameSavePlayerEntity> cpuEntities = createGameSaveCpuPlayerEntities(gameSaveId, tempPlayers, cpuMap, uuids);
        return repository.saveAll(cpuEntities).stream()
                .map(mapper::toModel)
                .toList();
    }

    /**
     * Creates a list of `GameSavePlayerEntity` instances for CPU players.
     *
     * @param gameSaveId  the unique identifier of the game save
     * @param tempPlayers the list of temporary player entities
     * @param cpuMap      a map of CPU player entities keyed by their IDs
     * @param uuids       the list of unique identifiers for the CPU players
     * @return a list of created `GameSavePlayerEntity` instances
     */
    private List<GameSavePlayerEntity> createGameSaveCpuPlayerEntities(final UUID gameSaveId,
                                                                       final List<TempPlayerEntity> tempPlayers,
                                                                       final Map<Long, PlayerCpuEntity> cpuMap,
                                                                       final List<UUID> uuids) {
        List<GameSavePlayerEntity> cpuEntities = new ArrayList<>();
        int counter = 0;
        Timestamp now = new Timestamp(System.currentTimeMillis());
        for (TempPlayerEntity temp : tempPlayers) {
            if (!cpuMap.containsKey(temp.getId())) {
                throw new IllegalArgumentException("CPU player with ID %d not found.".formatted(temp.getId()));
            }
            PlayerCpuEntity cpu = cpuMap.get(temp.getId());

            GameSavePlayerEntity entity = new GameSavePlayerEntity();
            entity.setId(uuids.get(counter));
            entity.setGameSaveId(gameSaveId);
            entity.setPlayerId(temp.getId());

            entity.setFirstName(temp.getFirstName());
            entity.setLastName(temp.getLastName());
            entity.setNickName(temp.getNickName());

            entity.setGender(temp.getGender());
            entity.setNationality(temp.getNationality());
            entity.setBirthDate(temp.getBirthDate());
            entity.setGameAge(temp.getGameAge());
            entity.setIsHuman(temp.getIsHuman());
            entity.setCpu(cpu);

            entity.setCreatedAt(now);
            entity.setUpdatedAt(now);

            counter++;
            cpuEntities.add(entity);
        }
        return cpuEntities;
    }

}
