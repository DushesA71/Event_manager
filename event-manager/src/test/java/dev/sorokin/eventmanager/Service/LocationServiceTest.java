package dev.sorokin.eventmanager.Service;

import dev.sorokin.eventmanager.Entity.LocationEntity;
import dev.sorokin.eventmanager.Mapper.LocationEntityModelMapper;
import dev.sorokin.eventmanager.Repository.LocationRepository;
import dev.sorokin.eventmanager.model.Location;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LocationServiceTest {

    @Mock
    private LocationRepository locationRepository;

    @Mock
    private LocationEntityModelMapper mapper;

    private LocationService locationService;

    @BeforeEach
    void setUp() {
        locationService = new LocationService(locationRepository, mapper);
    }

    @Test
    @DisplayName("getLocations: возвращает модели, смапленные из всех сущностей репозитория")
    void getLocations_shouldReturnMappedModels() {
        LocationEntity firstEntity = entity(1, "Зал А", "ул. Ленина, 1", 100, "Первый зал");
        LocationEntity secondEntity = entity(2, "Зал Б", "ул. Ленина, 2", 200, "Второй зал");
        List<LocationEntity> entities = List.of(firstEntity, secondEntity);

        Location firstModel = model(1, "Зал А", "ул. Ленина, 1", 100, "Первый зал");
        Location secondModel = model(2, "Зал Б", "ул. Ленина, 2", 200, "Второй зал");
        List<Location> expectedModels = List.of(firstModel, secondModel);

        when(locationRepository.findAll()).thenReturn(entities);
        when(mapper.toModels(entities)).thenReturn(expectedModels);

        List<Location> result = locationService.getLocations();

        assertThat(result).containsExactly(firstModel, secondModel);
        verifyNoMoreInteractions(locationRepository, mapper);
    }

    @Test
    @DisplayName("getLocations: пустой репозиторий — пустой список")
    void getLocations_shouldReturnEmptyList_whenRepositoryIsEmpty() {
        List<LocationEntity> noEntities = List.of();
        when(locationRepository.findAll()).thenReturn(noEntities);
        when(mapper.toModels(noEntities)).thenReturn(List.of());

        List<Location> result = locationService.getLocations();

        assertThat(result).isEmpty();
        verifyNoMoreInteractions(locationRepository, mapper);
    }

    @Test
    @DisplayName("createLocation: маппит модель в сущность, сохраняет и возвращает модель сохранённой сущности")
    void createLocation_shouldMapSaveAndReturnModelOfSavedEntity() {
        Location request = model(0, "Новый зал", "ул. Мира, 10", 150, "Описание зала");
        LocationEntity mappedEntity = entity(0, "Новый зал", "ул. Мира, 10", 150, "Описание зала");
        Location savedModel = model(42, "Новый зал", "ул. Мира, 10", 150, "Описание зала");

        when(mapper.toEntity(request)).thenReturn(mappedEntity);
        when(locationRepository.saveAndFlush(mappedEntity)).thenAnswer(invocation -> {
            LocationEntity argument = invocation.getArgument(0);
            argument.setId(42);
            return argument;
        });
        when(mapper.toModel(mappedEntity)).thenReturn(savedModel);

        Location result = locationService.createLocation(request);

        assertThat(result).isSameAs(savedModel);

        InOrder inOrder = inOrder(mapper, locationRepository);
        inOrder.verify(mapper).toEntity(request);
        inOrder.verify(locationRepository).saveAndFlush(mappedEntity);
        inOrder.verify(mapper).toModel(mappedEntity);
        verifyNoMoreInteractions(locationRepository, mapper);
    }

    @Test
    @DisplayName("createLocation: с настоящим маппером MapStruct сущность заполняется всеми полями модели")
    void createLocation_withRealMapper_shouldFillEntityFields() {
        LocationEntityModelMapper realMapper = Mappers.getMapper(LocationEntityModelMapper.class);
        LocationService serviceWithRealMapper = new LocationService(locationRepository, realMapper);

        Location request = model(0, "Зал В", "ул. Гагарина, 5", 75, "Малый зал");

        when(locationRepository.saveAndFlush(any(LocationEntity.class))).thenAnswer(invocation -> {
            LocationEntity argument = invocation.getArgument(0);
            argument.setId(42);
            return argument;
        });

        Location result = serviceWithRealMapper.createLocation(request);

        ArgumentCaptor<LocationEntity> captor = ArgumentCaptor.forClass(LocationEntity.class);
        verify(locationRepository).saveAndFlush(captor.capture());

        LocationEntity savedEntity = captor.getValue();
        assertThat(savedEntity.getName()).isEqualTo("Зал В");
        assertThat(savedEntity.getAddress()).isEqualTo("ул. Гагарина, 5");
        assertThat(savedEntity.getCapacity()).isEqualTo(75);
        assertThat(savedEntity.getDescription()).isEqualTo("Малый зал");

        assertThat(result.getId()).isEqualTo(42);
        assertThat(result.getName()).isEqualTo("Зал В");
        assertThat(result.getAddress()).isEqualTo("ул. Гагарина, 5");
        assertThat(result.getCapacity()).isEqualTo(75);
        assertThat(result.getDescription()).isEqualTo("Малый зал");
    }

    private static Location model(int id, String name, String address, int capacity, String description) {
        return Location.builder()
                .id(id)
                .name(name)
                .address(address)
                .capacity(capacity)
                .description(description)
                .build();
    }

    private static LocationEntity entity(int id, String name, String address, int capacity, String description) {
        LocationEntity entity = new LocationEntity();
        entity.setId(id);
        entity.setName(name);
        entity.setAddress(address);
        entity.setCapacity(capacity);
        entity.setDescription(description);
        return entity;
    }
}
