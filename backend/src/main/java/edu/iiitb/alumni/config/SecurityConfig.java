package edu.iiitb.alumni.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import edu.iiitb.alumni.exception.ApiError;
import edu.iiitb.alumni.security.CustomOidcUserService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Collections;

/**
 * Security rules:
 *  - Google OAuth2 / OIDC login (server-side authorization-code flow, session cookie).
 *  - RBAC: /api/admin/** needs ROLE_ADMIN, /api/alumni/** needs ROLE_ALUMNI.
 *  - API errors are JSON (401 / 403), never an HTML login redirect.
 *  - CSRF protection with the XSRF-TOKEN cookie pattern that React/axios understands.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http,
                                            CustomOidcUserService oidcUserService,
                                            ObjectMapper objectMapper) throws Exception {
        http
                .csrf(csrf -> csrf
                        .csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse())
                        .csrfTokenRequestHandler(new CsrfTokenRequestAttributeHandler()))
                .addFilterAfter(new CsrfCookieFilter(), BasicAuthenticationFilter.class)
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")
                        .requestMatchers("/api/alumni/**").hasRole("ALUMNI")
                        .requestMatchers("/api/**").authenticated()
                        .anyRequest().permitAll())
                .oauth2Login(oauth -> oauth
                        .userInfoEndpoint(u -> u.oidcUserService(oidcUserService))
                        .defaultSuccessUrl("/", true)
                        .failureHandler((request, response, exception) -> {
                            String code = "login_failed";
                            if (exception instanceof OAuth2AuthenticationException oae) {
                                code = oae.getError().getErrorCode();
                            }
                            response.sendRedirect("/signin?error="
                                    + URLEncoder.encode(code, StandardCharsets.UTF_8));
                        }))
                .logout(logout -> logout
                        .logoutUrl("/api/auth/logout")
                        .logoutSuccessHandler((request, response, authentication) ->
                                response.setStatus(HttpStatus.NO_CONTENT.value()))
                        .deleteCookies("JSESSIONID"))
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint((request, response, e) ->
                                writeJson(objectMapper, request, response, HttpStatus.UNAUTHORIZED,
                                        "Please sign in to continue."))
                        .accessDeniedHandler((request, response, e) ->
                                writeJson(objectMapper, request, response, HttpStatus.FORBIDDEN,
                                        "You do not have permission to do that.")));
        return http.build();
    }

    private static void writeJson(ObjectMapper mapper, HttpServletRequest request,
                                  HttpServletResponse response, HttpStatus status, String message)
            throws IOException {
        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        ApiError body = new ApiError(Instant.now(), status.value(), status.getReasonPhrase(), message,
                Collections.emptyMap(), request.getRequestURI());
        mapper.writeValue(response.getWriter(), body);
    }

    /** Spring Security 6 creates the CSRF token lazily; touching it forces the cookie to be sent. */
    static final class CsrfCookieFilter extends OncePerRequestFilter {
        @Override
        protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                        FilterChain filterChain) throws ServletException, IOException {
            CsrfToken token = (CsrfToken) request.getAttribute(CsrfToken.class.getName());
            if (token != null) {
                token.getToken();
            }
            filterChain.doFilter(request, response);
        }
    }
}
