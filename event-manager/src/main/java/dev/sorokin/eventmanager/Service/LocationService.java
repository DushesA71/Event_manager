package dev.sorokin.eventmanager.Service;

import dev.sorokin.eventmanager.Entity.LocationEntity;
import dev.sorokin.eventmanager.Error.LocationNotFoundException;
import dev.sorokin.eventmanager.Mapper.LocationEntityModelMapper;
import dev.sorokin.eventmanager.Repository.LocationRepository;
import dev.sorokin.eventmanager.model.Location;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class LocationService {

    private final LocationRepository locationRepository;
    private final LocationEntityModelMapper mapper;

    LocationService(LocationRepository locationRepository, LocationEntityModelMapper mapper){
        this.locationRepository = locationRepository;
        this.mapper = mapper;
    }

    public List<Location> getLocations(){
        return mapper.toModels(locationRepository.findAll());
    }

    @Transactional
    public Location createLocation(Location location){
        LocationEntity newLocation = mapper.toEntity(location);
        locationRepository.saveAndFlush(newLocation);
        return mapper.toModel(newLocation);
    }

    public Location getById(int id){
        return mapper.toModel(locationRepository.findById(id).orElseThrow(() -> new LocationNotFoundException("Нет локации с id = " + id)));
    }

    @Transactional
    public void deleteLocation(int id){
        if (!locationRepository.existsById(id)) {
            throw new LocationNotFoundException("Локация не найдена " + id);
        }
        locationRepository.deleteById(id);
    }

    @Transactional
    public Location updateLocation(int id, Location location){
        LocationEntity updatedLocation = locationRepository.findById(id).orElseThrow(() -> new LocationNotFoundException("Локация не найдена " + id));
        mapper.toUpdatedEntity(location, updatedLocation);
        return mapper.toModel(updatedLocation);
    }
}
