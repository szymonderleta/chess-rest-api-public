package pl.derleta.chess.service.game.save;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.data.domain.Sort;
import pl.derleta.chess.domain.entity.game.save.GameSavePlayerEntity;
import pl.derleta.chess.domain.entity.reference.GenderEntity;
import pl.derleta.chess.domain.entity.reference.nationality.NationalityEntity;
import pl.derleta.chess.domain.entity.reference.player.PlayerCpuEntity;
import pl.derleta.chess.domain.entity.temp.TempPlayerEntity;
import pl.derleta.chess.domain.request.game.save.UserDataRequest;
import pl.derleta.chess.factory.NationalityTestFactory;
import pl.derleta.chess.factory.PlayerTestFactory;
import pl.derleta.chess.mapper.game.save.GameSavePlayerMapper;
import pl.derleta.chess.mapper.reference.GenderMapper;
import pl.derleta.chess.mapper.reference.nationality.NationalityMapper;
import pl.derleta.chess.repository.game.save.GameSavePlayerRepository;
import pl.derleta.chess.repository.reference.PlayerCpuRepository;
import pl.derleta.chess.repository.temp.TempPlayerRepository;
import pl.derleta.chess.util.AgeUtils;

import java.sql.Date;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;


class GameSavePlayerUpdaterImplTest {

    @Mock
    private GameSavePlayerRepository repository;
    @Mock
    private PlayerCpuRepository playerCpuRepository;
    @Mock
    private TempPlayerRepository tempPlayerRepository;
    @Mock
    private GenderMapper genderMapper;
    @Mock
    private NationalityMapper nationalityMapper;
    @Mock
    @SuppressWarnings("unused")
    private GameSavePlayerMapper mapper;

    @InjectMocks
    private GameSavePlayerUpdaterImpl updater;

    private UUID gameSaveId;
    private UUID gameSavePlayerId;
    private UserDataRequest userDataRequest;
    private GenderEntity genderEntity;
    private NationalityEntity nationalityEntity;
    private MockedStatic<AgeUtils> ageUtilsMock;


    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        gameSaveId = UUID.randomUUID();
        gameSavePlayerId = UUID.randomUUID();
        genderEntity = new GenderEntity();
        nationalityEntity = new NationalityEntity();

        userDataRequest = mock(UserDataRequest.class);
        when(userDataRequest.getId()).thenReturn(123L);
        when(userDataRequest.getFirstName()).thenReturn("Jan");
        when(userDataRequest.getLastName()).thenReturn("Kowalski");
        when(userDataRequest.getLogin()).thenReturn("jank");
        when(userDataRequest.getGender()).thenReturn(PlayerTestFactory.createGender());
        when(userDataRequest.getNationality()).thenReturn(NationalityTestFactory.createNationality());
        when(userDataRequest.getBirthDate()).thenReturn(Date.valueOf(LocalDate.of(2000, 1, 1)));

        when(genderMapper.toEntity(any())).thenReturn(genderEntity);
        when(nationalityMapper.toEntity(any())).thenReturn(nationalityEntity);
        ageUtilsMock = mockStatic(AgeUtils.class);
        ageUtilsMock.when(() -> AgeUtils.calculateAge(any())).thenReturn(24);
    }

    @AfterEach
    void tearDown() {
        if (ageUtilsMock != null) {
            ageUtilsMock.close();
        }
    }

    @Test
    void create_shouldReturnEmptyList_whenPlayersCpuEmpty() {
        // Arrange
        when(playerCpuRepository.findAll(any(Sort.class))).thenReturn(Collections.emptyList());
        when(tempPlayerRepository.findAll(any(Sort.class))).thenReturn(List.of(mock(TempPlayerEntity.class)));

        // Act
        var result = updater.create(gameSaveId, userDataRequest, gameSavePlayerId);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    void create_shouldReturnEmptyList_whenTempPlayersEmpty() {
        // Arrange
        when(playerCpuRepository.findAll(any(Sort.class))).thenReturn(List.of(mock(PlayerCpuEntity.class)));
        when(tempPlayerRepository.findAll(any(Sort.class))).thenReturn(Collections.emptyList());

        // Act
        var result = updater.create(gameSaveId, userDataRequest, gameSavePlayerId);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    void create_shouldReturnEmptyList_whenHumanPlayerNotCreated() {
        // Arrange
        when(playerCpuRepository.findAll(any(Sort.class))).thenReturn(List.of(mock(PlayerCpuEntity.class)));
        when(tempPlayerRepository.findAll(any(Sort.class))).thenReturn(List.of(mock(TempPlayerEntity.class)));
        when(repository.save(any())).thenReturn(new GameSavePlayerEntity()); // brak id

        // Act
        var result = updater.create(gameSaveId, userDataRequest, gameSavePlayerId);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    void create_shouldReturnEmptyList_whenCpuNotFoundForTempPlayer() {
        // Arrange
        TempPlayerEntity temp = new TempPlayerEntity();
        temp.setId(99L);
        when(playerCpuRepository.findAll(any(Sort.class))).thenReturn(List.of());
        when(tempPlayerRepository.findAll(any(Sort.class))).thenReturn(List.of(temp));
        GameSavePlayerEntity saved = new GameSavePlayerEntity();
        saved.setId(UUID.randomUUID());
        when(repository.save(any())).thenReturn(saved);

        // Act
        var result = updater.create(gameSaveId, userDataRequest, gameSavePlayerId);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    void create_shouldReturnTrue_andMapFieldsCorrectly_whenAllCorrect() {
        // Arrange
        PlayerCpuEntity cpu = new PlayerCpuEntity();
        cpu.setId(1L);
        TempPlayerEntity temp = new TempPlayerEntity();
        temp.setId(1L);
        temp.setFirstName("CPU");
        temp.setLastName("Bot");
        temp.setNickName("cpu1");
        temp.setGender(genderEntity);
        temp.setNationality(nationalityEntity);
        temp.setBirthDate(Date.valueOf(LocalDate.of(1990, 1, 1)));
        temp.setGameAge(10);
        temp.setIsHuman(false);

        when(playerCpuRepository.findAll(any(Sort.class))).thenReturn(List.of(cpu));
        when(tempPlayerRepository.findAll(any(Sort.class))).thenReturn(List.of(temp));
        GameSavePlayerEntity saved = new GameSavePlayerEntity();
        saved.setId(UUID.randomUUID());
        when(repository.save(any())).thenReturn(saved);
        when(repository.saveAll(any())).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        var result = updater.create(gameSaveId, userDataRequest, gameSavePlayerId);

        // Assert
        assertThat(result).size().isGreaterThan(0);
        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<GameSavePlayerEntity>> captor = ArgumentCaptor.forClass(List.class);
        verify(repository).save(any(GameSavePlayerEntity.class));
        verify(repository).saveAll(captor.capture());
        List<GameSavePlayerEntity> savedEntities = captor.getValue();
        assertThat(savedEntities).hasSize(1);
        GameSavePlayerEntity entity = savedEntities.getFirst();
        assertThat(entity.getPlayerId()).isEqualTo(1L);
        assertThat(entity.getFirstName()).isEqualTo("CPU");
        assertThat(entity.getLastName()).isEqualTo("Bot");
        assertThat(entity.getNickName()).isEqualTo("cpu1");
        assertThat(entity.getGender()).isEqualTo(genderEntity);
        assertThat(entity.getNationality()).isEqualTo(nationalityEntity);
        assertThat(entity.getBirthDate()).isEqualTo(Date.valueOf(LocalDate.of(1990, 1, 1)));
        assertThat(entity.getGameAge()).isEqualTo(10);
        assertThat(entity.getIsHuman()).isFalse();
        assertThat(entity.getCreatedAt()).isNotNull();
        assertThat(entity.getUpdatedAt()).isNotNull();
    }

}
