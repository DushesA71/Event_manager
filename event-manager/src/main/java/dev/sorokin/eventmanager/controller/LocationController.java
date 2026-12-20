package dev.sorokin.eventmanager.controller;

import dev.sorokin.eventmanager.Mapper.LocationDTOModelMapper;
import dev.sorokin.eventmanager.Service.LocationService;
import dev.sorokin.eventmanager.dto.CreateLocationRequestDTO;
import dev.sorokin.eventmanager.dto.LocationResponseDTO;
import dev.sorokin.eventmanager.dto.UpdateLocationRequestDTO;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/locations")
public class LocationController {
    private final LocationService locationService;
    private final LocationDTOModelMapper mapper;
    
    LocationController(LocationService locationService, LocationDTOModelMapper mapper) {
        this.locationService = locationService;
        this.mapper = mapper;
    }

    @GetMapping("")
    public ResponseEntity<List<LocationResponseDTO>> getLocations() {
        return ResponseEntity.ok(mapper.toDtos(locationService.getLocations()));
    }

    @PostMapping
    public ResponseEntity<LocationResponseDTO> createLocation(@Valid @RequestBody CreateLocationRequestDTO request){
        LocationResponseDTO created = mapper.toDto(locationService.createLocation(mapper.toModel(request)));
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
    @GetMapping("/{id}")
    public ResponseEntity<LocationResponseDTO> getById(@PathVariable int id) {
        return ResponseEntity.ok(mapper.toDto(locationService.getById(id)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<LocationResponseDTO> updateLocation(@PathVariable @Valid int id, @RequestBody UpdateLocationRequestDTO request){
        LocationResponseDTO updatedUser = mapper.toDto(locationService.updateLocation(id, mapper.toModel(request)));
        return ResponseEntity.status(HttpStatus.OK).body(updatedUser);
    }

   @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteLocation(@PathVariable int id){
        locationService.deleteLocation(id);
        return ResponseEntity.noContent().build();
    }
//    @PostMapping("/update/{id}")
//    public ResponseEntity<LocationResponse> updateUser(@Valid @RequestBody UserRequest request, @PathVariable Long id){
//        LocationResponse created = UserMapper.toResponse(locationService.updateUser(id, UserMapper.toModel(request)));
//        return ResponseEntity.status(HttpStatus.CREATED).body(created);
//    }
//
//
//
//    @DeleteMapping("pets/{petId}")
//    public ResponseEntity<Void> deletePet(@PathVariable Long petId){
//        petService.deletePet(petId);
//        return ResponseEntity.noContent().build();
//    }
//
//    @DeleteMapping("pets/status/{status}")
//    public ResponseEntity<Void> deletePet(@PathVariable String status){
//        petService.deletePetByStatus(status);
//        return ResponseEntity.noContent().build();
//    }
//
//
//    @PostMapping("/{id}/pets/{petId}/update")
//    public ResponseEntity<PetResponse> updatePet(@PathVariable Long id, @PathVariable Long petId, @Valid @RequestBody PetRequest request) throws PetDasntBelongToUserException {
//        PetResponse updatedPet = PetMapper.toResponse(petService.updatePet(id, petId, PetMapper.toModel(request)));
//        return ResponseEntity.status(HttpStatus.OK).body(updatedPet);
//    }
//

}
