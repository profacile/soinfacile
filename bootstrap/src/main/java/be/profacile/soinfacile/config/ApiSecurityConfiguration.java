package be.profacile.soinfacile.config;

import jakarta.servlet.DispatcherType;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

/**
 * JWT signé par un émetteur externe ; le subject est l’email du compte vérifié par les services.
 */
@Configuration
public class ApiSecurityConfiguration {
    @Bean
    SecurityFilterChain apiSecurity(HttpSecurity http, Environment environment) throws Exception {
        return http.csrf(csrf -> csrf.disable())
                .sessionManagement(
                        session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(
                        auth -> {
                            auth.dispatcherTypeMatchers(DispatcherType.ERROR).permitAll();
                            if (environment.acceptsProfiles(Profiles.of("local")))
                                auth.requestMatchers(HttpMethod.POST, "/api/auth/login")
                                        .permitAll();
                            auth.requestMatchers(
                                            HttpMethod.GET,
                                            "/api/professions",
                                            "/api/types-soins",
                                            "/api/prestataires")
                                    .permitAll()
                                    .requestMatchers("/api/**")
                                    .authenticated()
                                    .anyRequest()
                                    .authenticated();
                        })
                .oauth2ResourceServer(resource -> resource.jwt(jwt -> {}))
                .build();
    }
}
