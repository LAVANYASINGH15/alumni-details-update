package edu.iiitb.alumni.controller;

import edu.iiitb.alumni.dto.*;
import edu.iiitb.alumni.service.AlumniProfileService;
import edu.iiitb.alumni.service.EducationService;
import edu.iiitb.alumni.service.WorkHistoryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Everything an alumnus can do to THEIR OWN record. The record is always derived from the
 * signed-in email, never from an id in the URL, so one alumnus cannot touch another's data.
 */
@RestController
@RequestMapping("/api/alumni/me")
public class AlumniSelfController {

    private final AlumniProfileService profileService;
    private final EducationService educationService;
    private final WorkHistoryService workHistoryService;

    public AlumniSelfController(AlumniProfileService profileService,
                                EducationService educationService,
                                WorkHistoryService workHistoryService) {
        this.profileService = profileService;
        this.educationService = educationService;
        this.workHistoryService = workHistoryService;
    }

    @GetMapping
    public AlumniProfileResponse profile(@AuthenticationPrincipal OidcUser user) {
        return profileService.getMyProfile(user.getEmail());
    }

    @PutMapping("/contact")
    public AlumniProfileResponse updateContact(@AuthenticationPrincipal OidcUser user,
                                               @Valid @RequestBody ContactUpdateRequest request) {
        return profileService.updateContact(user.getEmail(), request);
    }

    // ---- education ----

    @GetMapping("/education")
    public List<EducationResponse> listEducation(@AuthenticationPrincipal OidcUser user) {
        return educationService.list(user.getEmail());
    }

    @PostMapping("/education")
    @ResponseStatus(HttpStatus.CREATED)
    public EducationResponse addEducation(@AuthenticationPrincipal OidcUser user,
                                          @Valid @RequestBody EducationRequest request) {
        return educationService.add(user.getEmail(), request);
    }

    @PutMapping("/education/{id}")
    public EducationResponse updateEducation(@AuthenticationPrincipal OidcUser user,
                                             @PathVariable Long id,
                                             @Valid @RequestBody EducationRequest request) {
        return educationService.update(user.getEmail(), id, request);
    }

    @DeleteMapping("/education/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteEducation(@AuthenticationPrincipal OidcUser user, @PathVariable Long id) {
        educationService.delete(user.getEmail(), id);
    }

    // ---- organisations worked / working for ----

    @GetMapping("/organisations")
    public List<AlumniOrganisationResponse> listWork(@AuthenticationPrincipal OidcUser user) {
        return workHistoryService.list(user.getEmail());
    }

    @PostMapping("/organisations")
    @ResponseStatus(HttpStatus.CREATED)
    public AlumniOrganisationResponse addWork(@AuthenticationPrincipal OidcUser user,
                                              @Valid @RequestBody AlumniOrganisationRequest request) {
        return workHistoryService.add(user.getEmail(), request);
    }

    @PutMapping("/organisations/{id}")
    public AlumniOrganisationResponse updateWork(@AuthenticationPrincipal OidcUser user,
                                                 @PathVariable Long id,
                                                 @Valid @RequestBody AlumniOrganisationRequest request) {
        return workHistoryService.update(user.getEmail(), id, request);
    }

    @DeleteMapping("/organisations/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteWork(@AuthenticationPrincipal OidcUser user, @PathVariable Long id) {
        workHistoryService.delete(user.getEmail(), id);
    }
}
