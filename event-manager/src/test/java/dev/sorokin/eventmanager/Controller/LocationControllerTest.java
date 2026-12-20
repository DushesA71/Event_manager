package dev.sorokin.eventmanager.Controller;

import dev.sorokin.eventmanager.Error.LocationNotFoundException;
import dev.sorokin.eventmanager.Service.LocationService;
import dev.sorokin.eventmanager.model.Location;
import org.apache.kafka.common.security.oauthbearer.internals.secured.ValidateException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.shaded.com.fasterxml.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class LocationControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    @Autowired
    private LocationService locationService;


    @Test
    void shouldReturnExistingLocation() throws Exception {
        Location location = new Location();
        location.setId(1);
        location.setName("Spring");
        location.setAddress("ул дом");
        location.setCapacity(97);
        location.setDescription("Test");

        when(locationService.getById(1)).thenReturn(location);
        when(locationService.getById(0)).thenThrow(new LocationNotFoundException("нет такого"));
        mockMvc.perform(get("/api/locations/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Spring"))
                .andExpect(jsonPath("$.capacity").value(97));
        mockMvc.perform(get("/api/locations/0"))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldReturnLocationInternalError() throws Exception {
        when(locationService.getById(1)).thenThrow(new IllegalArgumentException());
        mockMvc.perform(get("/api/locations/1"))
                .andExpect(status().isInternalServerError());
    }

    @Test
    void shouldReturnBadRequestWhenNameIsBlank() throws Exception {
        Location invalidLocation = new Location();
        invalidLocation.setName("");
        invalidLocation.setAddress("ул дом");
        invalidLocation.setCapacity(97);

        String requestBody = """
            {
                "id": 1,
                "name": "",
                "address": "ул дом",
                "capacity": 97,
                "description": "Test"
            }
            """;

        when(locationService.createLocation(any(Location.class))).thenReturn(invalidLocation);

        mockMvc.perform(post("/api/locations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody)).andExpect(status().isBadRequest());

        verifyNoInteractions(locationService);
    }

    @Test
    void shouldReturnBadRequestWhenNameIsExsist() throws Exception {
        Location invalidLocation = new Location();
        invalidLocation.setName("Spring");
        invalidLocation.setAddress("ул дом");
        invalidLocation.setCapacity(97);

        String requestBody = """
            {
                "id": 1,
                "name": "Spring",
                "address": "ул дом",
                "capacity": 97,
                "description": "Test"
            }
            """;

        when(locationService.createLocation(any(Location.class))).thenThrow(new DataIntegrityViolationException("Занято имя"));

        mockMvc.perform(post("/api/locations")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody)).andExpect(status().isBadRequest());

    }


    @Test
    void shouldReturnInternalErrorWhileCreating() throws Exception {
        Location invalidLocation = new Location();
        invalidLocation.setName("Spring");
        invalidLocation.setAddress("ул дом");
        invalidLocation.setCapacity(97);

        String requestBody = """
            {
                "id": 1,
                "name": "Spring",
                "address": "ул дом",
                "capacity": 97,
                "description": "Test"
            }
            """;

        when(locationService.createLocation(any(Location.class))).thenThrow(new IllegalArgumentException());

        mockMvc.perform(post("/api/locations")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody)).andExpect(status().isInternalServerError());

    }

    @Test
    void shouldReturnExistingLocationById() throws Exception {
        Location location = new Location();
        location.setId(1);
        location.setName("Spring");
        location.setAddress("ул дом");
        location.setCapacity(97);
        location.setDescription("Test");

        when(locationService.getById(1)).thenReturn(location);
        when(locationService.getById(0)).thenThrow(new LocationNotFoundException("нет такого"));
        mockMvc.perform(get("/api/locations/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Spring"))
                .andExpect(jsonPath("$.capacity").value(97));
        mockMvc.perform(get("/api/locations/0"))
                .andExpect(status().isNotFound());
    }

//
//    @Test
//    void shouldReturnPetValidationFail() throws Exception {
//        mockMvc.perform(put("/api/locations/1/pets")
//                        .contentType(MediaType.APPLICATION_JSON)
//                        .content("""
//                                    {"name": ""}
//                                  """))
//                .andExpect(status().isBadRequest());
//    }
//
//    @Test
//    void shouldReturnSuccessDeleteLocation() throws Exception {
//        mockMvc.perform(delete("/api/locations/1"))
//                .andExpect(status().isNoContent());
//    }
//
//    @Test
//    void shouldReturnSuccessDeletePet() throws Exception {
//        Location locationWithPet = new Location();
//        locationWithPet.setId(1L);
//        locationWithPet.setLogin("Spring");
//        Pet pet = new Pet();
//        pet.setId(1L);
//        pet.setName("Pes");
//        pet.setOwner(locationWithPet);
//        locationWithPet.setPets(new ArrayList<>(List.of(pet)));
//
//        when(locationService.givePetToLocation(eq(1L), any(Pet.class))).thenReturn(locationWithPet);
//
//        mockMvc.perform(put("/api/locations/1/pets")
//                        .contentType(MediaType.APPLICATION_JSON)
//                        .content("""
//                                    {"name": "Pes"}
//                                  """))
//                .andExpect(status().isOk())
//                .andExpect(jsonPath("$.pets[0].name").value("Pes"));
//
//        mockMvc.perform(delete("/api/locations/pets/1"))
//                .andExpect(status().isNoContent());
//        verify(petService).deletePet(1L);
//
//        Location locationWithoutPets = new Location();
//        locationWithoutPets.setId(1L);
//        locationWithoutPets.setLogin("Spring");
//        locationWithoutPets.setPets(new ArrayList<>());
//        when(locationService.getLocationById(1L)).thenReturn(locationWithoutPets);
//
//        mockMvc.perform(get("/api/locations/1"))
//                .andExpect(status().isOk())
//                .andExpect(jsonPath("$.pets").isEmpty());
//    }
}
