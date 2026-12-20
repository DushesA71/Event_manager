package dev.sorokin.eventmanager.Service;

import dev.sorokin.eventmanager.Entity.LocationEntity;
import dev.sorokin.eventmanager.Error.LocationNotFoundException;
import dev.sorokin.eventmanager.Repository.LocationRepository;
import dev.sorokin.eventmanager.model.Location;
import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Testcontainers
class LocationServiceIntegrationTest {

    @Container
    static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer("postgres:16")
            .withDatabaseName("event_manager")
            .withUsername("test")
            .withPassword("test");

    @DynamicPropertySource
    static void registerProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
    }

    @Autowired
    private LocationService locationService;

    @Autowired
    private LocationRepository locationRepository;

    @BeforeEach
    void cleanDatabase() {
        locationRepository.deleteAll();
    }

    @Test
    @DisplayName("createLocation: сохраняет локацию в PostgreSQL и возвращает сгенерированный id")
    void createLocation_shouldPersistAndReturnGeneratedId() {
        Location request = Location.builder()
                .name("Зал А")
                .address("ул. Ленина, 1")
                .capacity(100)
                .description("Главный зал")
                .build();

        Location created = locationService.createLocation(request);

        assertThat(created.getId()).isPositive();
        assertThat(created.getName()).isEqualTo("Зал А");
        assertThat(created.getAddress()).isEqualTo("ул. Ленина, 1");
        assertThat(created.getCapacity()).isEqualTo(100);
        assertThat(created.getDescription()).isEqualTo("Главный зал");

        LocationEntity stored = locationRepository.findById(created.getId()).orElseThrow();
        assertThat(stored.getName()).isEqualTo("Зал А");
        assertThat(stored.getAddress()).isEqualTo("ул. Ленина, 1");
        assertThat(stored.getCapacity()).isEqualTo(100);
        assertThat(stored.getDescription()).isEqualTo("Главный зал");
    }

    @Test
    @DisplayName("getLocations: возвращает все сохранённые локации в виде моделей")
    void getLocations_shouldReturnAllSavedLocations() {
        Location first = locationService.createLocation(Location.builder()
                .name("Зал А")
                .address("ул. Ленина, 1")
                .capacity(100)
                .description("Первый зал")
                .build());
        Location second = locationService.createLocation(Location.builder()
                .name("Зал Б")
                .address("ул. Ленина, 2")
                .capacity(200)
                .description("Второй зал")
                .build());

        List<Location> result = locationService.getLocations();

        assertThat(result)
                .extracting(Location::getId, Location::getName, Location::getAddress,
                        Location::getCapacity, Location::getDescription)
                .containsExactlyInAnyOrder(
                        org.assertj.core.groups.Tuple.tuple(first.getId(), "Зал А", "ул. Ленина, 1", 100, "Первый зал"),
                        org.assertj.core.groups.Tuple.tuple(second.getId(), "Зал Б", "ул. Ленина, 2", 200, "Второй зал")
                );
    }

    @Test
    @DisplayName("createLocation: невалидная локация не сохраняется, бросается ConstraintViolationException")
    void createLocation_withInvalidData_shouldThrowConstraintViolationException() {
        Location invalid = Location.builder()
                .name("")
                .address("ул. Ленина, 1")
                .capacity(100)
                .description("Первый зал")
                .build();
        assertThatThrownBy(() -> locationService.createLocation(invalid))
                .isInstanceOf(ConstraintViolationException.class);

        assertThat(locationRepository.count()).isZero();
    }

    @Test
    @DisplayName("createLocation: невалидная локация не сохраняется, бросается DataIntegrityViolationException")
    void createLocation_withExistingData_shouldThrowDataIntegrityViolationException() {
        Location request = Location.builder()
                .name("А")
                .address("ул. Ленина, 1")
                .capacity(100)
                .description("Первый")
                .build();
        Location created = locationService.createLocation(request);
        assertThatThrownBy(() -> locationService.createLocation(request))
                .isInstanceOf(DataIntegrityViolationException.class)
                .hasMessageContaining("name")
                .hasMessageContaining("address")
                .hasMessageContaining("description");

        assertThat(locationRepository.count()).isEqualTo(1l);
    }

    @Test
    @DisplayName("deleteLocation: при удалении несуществующей сущности бросается LocationNotFoundException")
    void deleteLocation_withNotExistingId_shouldThrowLocationNotFoundException() {
        Location saved = locationService.createLocation(Location.builder()
                .name("Зал А")
                .address("ул. Ленина, 1")
                .capacity(100)
                .description("Первый зал")
                .build());

        assertThatThrownBy(() -> locationService.deleteLocation(999))
                .isInstanceOf(LocationNotFoundException.class)
                .hasMessageContaining("999");

        assertThat(locationRepository.count()).isEqualTo(1);
        assertThat(locationRepository.existsById(saved.getId())).isTrue();
    }

    @Test
    @DisplayName("updateLocation: при изменении существующей сущности обновляет поля и возвращает обновлённую локацию")
    void updateLocation_shouldReturnUpdatedLocation() {
        Location saved = locationService.createLocation(Location.builder()
                .name("Зал А")
                .address("ул. Ленина, 1")
                .capacity(100)
                .description("Первый зал")
                .build());

        Location updateRequest = Location.builder()
                .name("Зал Б")
                .address("ул. Пушкина, 10")
                .capacity(250)
                .description("Обновлённый зал")
                .build();

        Location updated = locationService.updateLocation(saved.getId(), updateRequest);

        assertThat(updated.getId()).isEqualTo(saved.getId());
        assertThat(updated.getName()).isEqualTo("Зал Б");
        assertThat(updated.getAddress()).isEqualTo("ул. Пушкина, 10");
        assertThat(updated.getCapacity()).isEqualTo(250);
        assertThat(updated.getDescription()).isEqualTo("Обновлённый зал");

        assertThat(locationRepository.count()).isEqualTo(1);
        LocationEntity fromDb = locationRepository.findById(saved.getId()).orElseThrow();
        assertThat(fromDb.getName()).isEqualTo("Зал Б");
        assertThat(fromDb.getAddress()).isEqualTo("ул. Пушкина, 10");
        assertThat(fromDb.getCapacity()).isEqualTo(250);
        assertThat(fromDb.getDescription()).isEqualTo("Обновлённый зал");
    }

    @Test
    @DisplayName("updateLocation: при изменении существующей сущности обновляет поля и возвращает обновлённую локацию")
    void updateLocation_withInvalidArgs_shouldConstraintViolationException() {
        Location saved = locationService.createLocation(Location.builder()
                .name("Зал А")
                .address("ул. Ленина, 1")
                .capacity(100)
                .description("Первый зал")
                .build());

        Location updateRequest = Location.builder()
                .name("")
                .address("ул. Пушкина, 10")
                .capacity(250)
                .description("Обновлённый зал")
                .build();

        assertThatThrownBy(() -> locationService.updateLocation(saved.getId(), updateRequest))
                .isInstanceOf(ConstraintViolationException.class)
                .hasMessageContaining("name");

        LocationEntity fromDb = locationRepository.findById(saved.getId()).orElseThrow();
        assertThat(fromDb.getName()).isEqualTo("Зал А");
        assertThat(fromDb.getAddress()).isEqualTo("ул. Ленина, 1");
    }

}
