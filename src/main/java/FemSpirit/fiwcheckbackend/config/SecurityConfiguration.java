package FemSpirit.fiwcheckbackend.config;

import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import FemSpirit.fiwcheckbackend.auth.filter.JwtAuthenticationFilter;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatcher;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
public class SecurityConfiguration {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfiguration(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    public FilterRegistrationBean<JwtAuthenticationFilter> jwtFilterRegistration() {
        FilterRegistrationBean<JwtAuthenticationFilter> registration =
                new FilterRegistrationBean<>(jwtAuthenticationFilter);

        registration.setEnabled(false);

        return registration;
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(List.of("http://localhost:4200"));
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        RequestMatcher adminEndpoints =
                PathPatternRequestMatcher.withDefaults().matcher("/admin/**");
        http
                .csrf(csrf -> csrf.disable())
                .cors(Customizer.withDefaults())
                .authorizeHttpRequests(auth -> auth
                        // Actuator Healthcheck öffentlich erreichbar
                        .requestMatchers("/actuator/health", "/actuator/health/**").permitAll()

                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                        // Fehlerseite von Spring erlauben, damit echte Statuscodes ankommen
                        .requestMatchers("/error").permitAll()

                        // Registrierung und Login erlauben
                        .requestMatchers(HttpMethod.POST, "/api/user/register").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/login").permitAll()

                        // Separate Admin Login erlauben
                        .requestMatchers(HttpMethod.POST, "/auth/admin/login").permitAll()

                        // Zugriff auf Admin Bereich für Administratore
                        .requestMatchers(adminEndpoints).hasRole("ADMIN")

                        // Benutzer bearbeiten: Anmeldung erforderlich
                        .requestMatchers(HttpMethod.PATCH, "/api/user/**").authenticated()
                        .requestMatchers(HttpMethod.DELETE, "/api/user/**").authenticated()
                        .requestMatchers(HttpMethod.PUT, "/api/user/**").authenticated()

                        .requestMatchers("/api/user/**", "/api/auth/**", "/api/role/**").permitAll()
                        .requestMatchers("/api/error").permitAll()

                        .requestMatchers(HttpMethod.GET, "/api/studentprofil").permitAll()
                        .requestMatchers(HttpMethod.PUT, "/api/studentprofil/studieninformationen").permitAll()

                        // Module: öffentlich lesbar (ohne Login)
                        .requestMatchers(HttpMethod.GET, "/api/module", "/api/module/**").permitAll()

                        // Semesterplan: Nur Studenten
                        .requestMatchers("/api/semesterplan", "/api/semesterplan/**").hasRole("STUDENT")

                        // Belegung: Nur Studenten
                        .requestMatchers("/api/belegung", "/api/belegung/**").hasRole("STUDENT")

                        // Termine: Nur Studenten
                        .requestMatchers("/api/termine", "/api/termine/**").hasRole("STUDENT")

                        // Kohortenübersicht: Nur Lehrende
                        .requestMatchers(HttpMethod.GET, "/api/kohorte", "/api/kohorte/**"
                        ).hasRole("LECTURER")

                        // Alle übrigen Endpunkte benoetigen eine Anmeldung
                        .anyRequest().authenticated()
                )

                // Keine HTTP-Sessions verwenden
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                .httpBasic(httpBasic -> httpBasic.disable())
                .formLogin(form -> form.disable())

                // Nicht angemeldet oder ungültiges JWT: 401 und bei Admin bereich 403
                .exceptionHandling(exception -> exception
                        .authenticationEntryPoint((request, response, authException) -> {
                            if (adminEndpoints.matches(request)) {
                                response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Admin Login erforderlich");

                            } else {
                                response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Bitte loggen Sie sich ein");
                            }
                        })

                        // Angemeldet, aber keine Berechtigung: 403
                        .accessDeniedHandler((request, response, accessDeniedException) ->
                                response.setStatus(HttpServletResponse.SC_FORBIDDEN))
                )

                // JWT-Filter vor UsernamePasswordAuthenticationFilter
                .addFilterBefore(jwtAuthenticationFilter,
                        UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}