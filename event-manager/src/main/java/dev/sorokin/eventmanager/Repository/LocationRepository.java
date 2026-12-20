package dev.sorokin.eventmanager.Repository;

import dev.sorokin.eventmanager.Entity.LocationEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.lang.NonNull;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface LocationRepository extends JpaRepository<LocationEntity, Integer> {
    List<LocationEntity> findByAddress(String address);

    @Transactional
    @Modifying
    @Query("update LocationEntity l set l.name = ?1, l.address = ?2, l.capacity = ?3, l.description = ?4 where l.id = ?5")
    int updateNameAndAddressAndCapacityAndDescriptionById(@NonNull String name, @NonNull String address, @NonNull int capacity, @NonNull String description, @NonNull int id);
}
