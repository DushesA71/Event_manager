package dev.sorokin.eventmanager.Mapper;

import dev.sorokin.eventmanager.dto.CreateLocationRequestDTO;
import dev.sorokin.eventmanager.dto.UpdateLocationRequestDTO;
import dev.sorokin.eventmanager.model.Location;
import dev.sorokin.eventmanager.dto.LocationResponseDTO;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

import java.util.List;

@Mapper(componentModel = "spring")
public interface LocationDTOModelMapper {

    LocationResponseDTO toDto(Location location);

    List<LocationResponseDTO> toDtos(List<Location> locations);

    List<Location> toModels(List<LocationResponseDTO> locations);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    Location partialUpdate(LocationResponseDTO locationResponseDto, @MappingTarget Location location);

    Location toModel(CreateLocationRequestDTO locations);

    Location toModel(UpdateLocationRequestDTO locations);
}
