package edu.iiitb.alumni.security;

import edu.iiitb.alumni.model.AppUser;
import edu.iiitb.alumni.repository.AppUserRepository;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;

import java.util.Set;

/**
 * Runs after Google has authenticated the person. Google only proves WHO they are (the email);
 * this class decides WHAT they may do by looking the email up in app_user (RBAC).
 */
@Service
public class CustomOidcUserService extends OidcUserService {

    public static final String ERR_UNREGISTERED = "unregistered_user";
    public static final String ERR_EMAIL_NOT_VERIFIED = "email_not_verified";

    private final AppUserRepository appUserRepository;

    public CustomOidcUserService(AppUserRepository appUserRepository) {
        this.appUserRepository = appUserRepository;
    }

    @Override
    public OidcUser loadUser(OidcUserRequest userRequest) throws OAuth2AuthenticationException {
        OidcUser googleUser = super.loadUser(userRequest);

        String email = googleUser.getEmail();
        if (email == null || !Boolean.TRUE.equals(googleUser.getEmailVerified())) {
            throw new OAuth2AuthenticationException(new OAuth2Error(ERR_EMAIL_NOT_VERIFIED));
        }

        AppUser appUser = appUserRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new OAuth2AuthenticationException(new OAuth2Error(ERR_UNREGISTERED)));

        Set<GrantedAuthority> authorities =
                Set.of(new SimpleGrantedAuthority("ROLE_" + appUser.getRole().name()));
        return new DefaultOidcUser(authorities, googleUser.getIdToken(), googleUser.getUserInfo());
    }
}
