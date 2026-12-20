package dev.sorokin.eventmanager.Mapper;

import dev.sorokin.eventmanager.Entity.LocationEntity;
import dev.sorokin.eventmanager.model.Location;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring")
public interface LocationEntityModelMapper {
    Location toModel(LocationEntity entity);

    List<Location> toModels(List<LocationEntity> entities);

    LocationEntity toEntity(Location order);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    void toUpdatedEntity(Location dto, @MappingTarget LocationEntity entity);
}
