package edu.iiitb.alumni.controller;

import edu.iiitb.alumni.dto.*;
import edu.iiitb.alumni.service.AlumniProfileService;
import edu.iiitb.alumni.service.OrganisationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Admin-only operations (secured by /api/admin/** -> ROLE_ADMIN in SecurityConfig). */
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AlumniProfileService alumniService;
    private final OrganisationService organisationService;

    public AdminController(AlumniProfileService alumniService, OrganisationService organisationService) {
        this.alumniService = alumniService;
        this.organisationService = organisationService;
    }

    // ---- alumni ----

    @GetMapping("/alumni")
    public List<AlumniSummaryResponse> listAlumni() {
        return alumniService.listAll();
    }

    @GetMapping("/alumni/{id}")
    public AlumniProfileResponse getAlumni(@PathVariable Long id) {
        return alumniService.getProfileById(id);
    }

    @PostMapping("/alumni")
    @ResponseStatus(HttpStatus.CREATED)
    public AlumniProfileResponse createAlumni(@Valid @RequestBody CreateAlumniRequest request) {
        return alumniService.create(request);
    }

    @DeleteMapping("/alumni/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteAlumni(@PathVariable Long id) {
        alumniService.delete(id);
    }

    // ---- organisations ----

    @PostMapping("/organisations")
    @ResponseStatus(HttpStatus.CREATED)
    public OrganisationResponse createOrganisation(@Valid @RequestBody OrganisationRequest request) {
        return organisationService.create(request);
    }

    @PutMapping("/organisations/{id}")
    public OrganisationResponse updateOrganisation(@PathVariable Long id,
                                                   @Valid @RequestBody OrganisationRequest request) {
        return organisationService.update(id, request);
    }

    @DeleteMapping("/organisations/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteOrganisation(@PathVariable Long id) {
        organisationService.delete(id);
    }
}
