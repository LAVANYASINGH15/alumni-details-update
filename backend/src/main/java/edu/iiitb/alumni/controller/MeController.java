package edu.iiitb.alumni.controller;

import edu.iiitb.alumni.dto.MeResponse;
import edu.iiitb.alumni.model.Alumni;
import edu.iiitb.alumni.model.AppUser;
import edu.iiitb.alumni.repository.AlumniRepository;
import edu.iiitb.alumni.repository.AppUserRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/** Tells the React app who is signed in and with which role. */
@RestController
public class MeController {

    private final AppUserRepository appUserRepository;
    private final AlumniRepository alumniRepository;

    public MeController(AppUserRepository appUserRepository, AlumniRepository alumniRepository) {
        this.appUserRepository = appUserRepository;
        this.alumniRepository = alumniRepository;
    }

    @GetMapping("/api/me")
    public MeResponse me(@AuthenticationPrincipal OidcUser principal) {
        String email = principal.getEmail();
        AppUser user = appUserRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new AccessDeniedException("Account is no longer active"));
        Long alumniId = alumniRepository.findByEmailIgnoreCase(email).map(Alumni::getId).orElse(null);
        return new MeResponse(email, principal.getFullName(), principal.getPicture(),
                user.getRole().name(), alumniId);
    }
}
